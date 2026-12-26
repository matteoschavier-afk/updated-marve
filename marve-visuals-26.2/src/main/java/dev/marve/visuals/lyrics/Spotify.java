package dev.marve.visuals.lyrics;

import dev.marve.visuals.api.Platform;
import dev.marve.visuals.util.Clock;
import dev.marve.visuals.util.Json;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URI;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

public final class Spotify {
   private static final String REDIRECT = "http://127.0.0.1:8888/callback";
   private static final String SCOPE = "user-read-currently-playing user-read-playback-state";
   private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8L)).build();
   private final Platform pf;
   private final Path file;
   private String clientId = "";
   private String refresh = "";
   private String access = "";
   private long expiresAt;
   private volatile Spotify.Track track;
   private volatile boolean playing;
   private volatile long basePos;
   private volatile long baseNs;
   private volatile String status = "Nicht verbunden";
   private volatile boolean running;
   private Thread thread;

   public Spotify(Platform pf) {
      this.pf = pf;
      this.file = pf.configDir().resolve("marve-visuals").resolve("spotify.json");

      try {
         if (Files.exists(this.file)) {
            Map<String, Object> o = Json.obj(Json.parse(Files.readString(this.file)));
            if (o != null) {
               this.clientId = Json.str(o.get("clientId"), "");
               this.refresh = Json.str(o.get("refresh"), "");
            }
         }
      } catch (Exception var3) {
         pf.log("spotify.json: " + var3);
      }
   }

   public Spotify.Track track() {
      return this.track;
   }

   public boolean isPlaying() {
      return this.playing;
   }

   public String status() {
      return this.status;
   }

   public long positionMs() {
      return this.playing ? this.basePos + (Clock.nanos() - this.baseNs) / 1000000L : this.basePos;
   }

   public void inject(Spotify.Track t, boolean isPlaying, long posMs) {
      this.track = t;
      this.playing = isPlaying;
      this.basePos = posMs;
      this.baseNs = Clock.nanos();
   }

   public synchronized void setClientId(String id) {
      this.clientId = id.trim();
      this.save();
   }

   private synchronized void save() {
      try {
         Files.createDirectories(this.file.getParent());
         Map<String, Object> o = new LinkedHashMap<>();
         o.put("clientId", this.clientId);
         o.put("refresh", this.refresh);
         Files.writeString(this.file, Json.write(o));
      } catch (IOException var2) {
         this.pf.log("spotify.json speichern: " + var2);
      }
   }

   public synchronized void start() {
      if (!this.running) {
         this.running = true;
         this.thread = new Thread(this::loop, "Marve-Spotify");
         this.thread.setDaemon(true);
         this.thread.start();
      }
   }

   public void stop() {
      this.running = false;
      if (this.thread != null) {
         this.thread.interrupt();
      }
   }

   private void loop() {
      while (this.running) {
         long sleep = 2500L;

         try {
            if (this.refresh.isEmpty()) {
               this.status = this.clientId.isEmpty() ? "Client-ID fehlt (/marve spotify id <ID>)" : "Login nötig (/marve spotify login)";
               sleep = 1500L;
            } else {
               this.ensureToken();
               sleep = this.poll();
            }
         } catch (InterruptedException var5) {
            return;
         } catch (Exception var6) {
            this.status = "Fehler: " + var6.getMessage();
            sleep = 5000L;
         }

         try {
            Thread.sleep(sleep);
         } catch (InterruptedException var4) {
            return;
         }
      }
   }

   private long poll() throws Exception {
      long t0 = Clock.nanos();
      HttpResponse<String> r = HTTP.send(
         HttpRequest.newBuilder(URI.create("https://api.spotify.com/v1/me/player/currently-playing"))
            .timeout(Duration.ofSeconds(8L))
            .header("Authorization", "Bearer " + this.access)
            .GET()
            .build(),
         BodyHandlers.ofString()
      );
      long mid = (t0 + Clock.nanos()) / 2L;
      switch (r.statusCode()) {
         case 200:
            Spotify.Playback pb = parsePlayback(r.body());
            if (pb == null) {
               this.playing = false;
               this.status = "Kein Song (Werbung/Podcast)";
               return 3000L;
            }

            boolean changed = this.track == null || !this.track.id().equals(pb.track().id()) || this.playing != pb.playing();
            if (changed || Math.abs(this.positionMs() - pb.progressMs()) > 350L) {
               this.basePos = pb.progressMs();
               this.baseNs = mid;
            }

            this.track = pb.track();
            this.playing = pb.playing();
            this.status = this.playing ? "Verbunden" : "Pausiert";
            return 2000L;
         case 204:
            this.playing = false;
            this.status = "Nichts läuft";
            return 3000L;
         case 401:
            this.expiresAt = 0L;
            return 300L;
         case 429:
            return r.headers().firstValue("Retry-After").map(x -> Long.parseLong(x.trim()) * 1000L).orElse(5000L);
         default:
            this.status = "HTTP " + r.statusCode();
            return 5000L;
      }
   }

   public static Spotify.Playback parsePlayback(String body) {
      Map<String, Object> o = Json.obj(Json.parse(body));
      if (o != null && "track".equals(o.get("currently_playing_type"))) {
         Map<String, Object> it = Json.obj(o.get("item"));
         if (it != null && it.get("id") instanceof String id) {
            String var7 = "";
            if (it.get("artists") instanceof List<?> l && !l.isEmpty() && Json.obj(l.get(0)) != null) {
               var7 = Json.str(Json.obj(l.get(0)).get("name"), "");
            }

            Spotify.Track t = new Spotify.Track(id, Json.str(it.get("name"), ""), var7, (long)Json.num(it.get("duration_ms"), 0.0));
            return new Spotify.Playback(t, Boolean.TRUE.equals(o.get("is_playing")), (long)Json.num(o.get("progress_ms"), 0.0));
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   private void ensureToken() throws Exception {
      if (this.access.isEmpty() || System.currentTimeMillis() > this.expiresAt - 30000L) {
         this.token(Map.of("grant_type", "refresh_token", "refresh_token", this.refresh, "client_id", this.clientId));
      }
   }

   private void token(Map<String, String> form) throws Exception {
      HttpResponse<String> r = HTTP.send(
         HttpRequest.newBuilder(URI.create("https://accounts.spotify.com/api/token"))
            .timeout(Duration.ofSeconds(10L))
            .header("Content-Type", "application/x-www-form-urlencoded")
            .POST(BodyPublishers.ofString(encode(form)))
            .build(),
         BodyHandlers.ofString()
      );
      Map<String, Object> o = Json.obj(Json.parse(r.body()));
      Object at = o == null ? null : o.get("access_token");
      if (r.statusCode() == 200 && at instanceof String) {
         this.access = (String)at;
         this.expiresAt = System.currentTimeMillis() + (long)Json.num(o.get("expires_in"), 3600.0) * 1000L;
         if (o.get("refresh_token") instanceof String rt && !rt.isEmpty()) {
            this.refresh = rt;
            this.save();
         }
      } else {
         throw new IOException("Token-Anfrage: HTTP " + r.statusCode());
      }
   }

   public void login() {
      if (this.clientId.isEmpty()) {
         this.pf.chat("Erst /marve spotify id <Client-ID> setzen.");
      } else {
         try {
            SecureRandom rnd = new SecureRandom();
            byte[] vb = new byte[64];
            rnd.nextBytes(vb);
            byte[] sb = new byte[12];
            rnd.nextBytes(sb);
            String verifier = b64(vb);
            String state = b64(sb);
            String challenge = b64(MessageDigest.getInstance("SHA-256").digest(verifier.getBytes(StandardCharsets.US_ASCII)));
            ServerSocket ss = new ServerSocket(8888, 4, InetAddress.getByName("127.0.0.1"));
            ss.setSoTimeout(180000);
            Thread t = new Thread(() -> this.awaitCallback(ss, verifier, state), "Marve-SpotifyAuth");
            t.setDaemon(true);
            t.start();
            Map<String, String> q = new LinkedHashMap<>();
            q.put("client_id", this.clientId);
            q.put("response_type", "code");
            q.put("redirect_uri", "http://127.0.0.1:8888/callback");
            q.put("code_challenge_method", "S256");
            q.put("code_challenge", challenge);
            q.put("scope", "user-read-currently-playing user-read-playback-state");
            q.put("state", state);
            this.pf.chat("Browser öffnet sich für den Spotify-Login …");
            this.pf.openUrl("https://accounts.spotify.com/authorize?" + encode(q));
         } catch (Exception var10) {
            this.pf.chat("Spotify-Login konnte nicht gestartet werden: " + var10.getMessage());
         }
      }
   }

   private void awaitCallback(ServerSocket ss, String verifier, String state) {
      try {
         ServerSocket e = ss;

         try {
            String code = null;

            for (int i = 0; i < 6 && code == null; i++) {
               try (Socket s = ss.accept()) {
                  String req = new BufferedReader(new InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8)).readLine();
                  if (req != null && (req.contains("code=") || req.contains("error="))) {
                     String html = "<html><body style='background:#0b0b10;color:#e8e6f0;font-family:sans-serif;text-align:center;padding-top:20vh'><h2>Marve Visuals verbunden</h2><p>Du kannst dieses Fenster schließen.</p></body></html>";
                     byte[] body = html.getBytes(StandardCharsets.UTF_8);
                     OutputStream os = s.getOutputStream();
                     os.write(
                        ("HTTP/1.1 200 OK\r\nContent-Type: text/html; charset=utf-8\r\nContent-Length: " + body.length + "\r\nConnection: close\r\n\r\n")
                           .getBytes(StandardCharsets.UTF_8)
                     );
                     os.write(body);
                     os.flush();
                     if (state.equals(param(req, "state"))) {
                        code = param(req, "code");
                     }

                     if (code == null) {
                        throw new IOException("Login abgebrochen");
                     }
                  }
               }
            }

            if (code == null) {
               throw new IOException("Zeitüberschreitung");
            }

            this.token(
               Map.of(
                  "client_id",
                  this.clientId,
                  "grant_type",
                  "authorization_code",
                  "code",
                  code,
                  "redirect_uri",
                  "http://127.0.0.1:8888/callback",
                  "code_verifier",
                  verifier
               )
            );
            this.save();
            this.status = "Verbunden";
            this.pf.chat("Spotify verbunden.");
         } catch (Throwable var15) {
            if (ss != null) {
               try {
                  e.close();
               } catch (Throwable var12) {
                  var15.addSuppressed(var12);
               }
            }

            throw var15;
         }

         if (ss != null) {
            ss.close();
         }
      } catch (Exception var16) {
         this.pf.chat("Spotify-Login fehlgeschlagen: " + var16.getMessage());
      }
   }

   static String param(String reqLine, String key) {
      int q = reqLine.indexOf(63);
      int sp = reqLine.indexOf(32, q + 1);
      if (q >= 0 && sp >= 0) {
         for (String kv : reqLine.substring(q + 1, sp).split("&")) {
            String[] p = kv.split("=", 2);
            if (p[0].equals(key) && p.length == 2) {
               return URLDecoder.decode(p[1], StandardCharsets.UTF_8);
            }
         }

         return null;
      } else {
         return null;
      }
   }

   private static String b64(byte[] b) {
      return Base64.getUrlEncoder().withoutPadding().encodeToString(b);
   }

   private static String encode(Map<String, String> m) {
      StringBuilder b = new StringBuilder();

      for (Entry<String, String> e : m.entrySet()) {
         if (b.length() > 0) {
            b.append('&');
         }

         b.append(URLEncoder.encode(e.getKey(), StandardCharsets.UTF_8)).append('=').append(URLEncoder.encode(e.getValue(), StandardCharsets.UTF_8));
      }

      return b.toString();
   }

   public record Playback(Spotify.Track track, boolean playing, long progressMs) {
   }

   public record Track(String id, String title, String artist, long durationMs) {
   }
}
