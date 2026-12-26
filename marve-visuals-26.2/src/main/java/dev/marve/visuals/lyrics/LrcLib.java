package dev.marve.visuals.lyrics;

import dev.marve.visuals.util.Json;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Map;

public final class LrcLib {
   private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8L)).build();

   private LrcLib() {
   }

   public static List<Lrc.Line> fetch(String title, String artist, long durationMs) {
      try {
         Object r = get("https://lrclib.net/api/get?track_name=" + enc(title) + "&artist_name=" + enc(artist) + "&duration=" + durationMs / 1000L);
         String synced = synced(Json.obj(r));
         if (synced == null) {
            Object s = get("https://lrclib.net/api/search?q=" + enc(artist + " " + title));
            if (s instanceof List) {
               for (Object e : (List)s) {
                  synced = synced(Json.obj(e));
                  if (synced != null) {
                     break;
                  }
               }
            }
         }

         return synced == null ? List.of() : Lrc.parse(synced);
      } catch (Exception var10) {
         return List.of();
      }
   }

   private static String synced(Map<String, Object> o) {
      return o != null && o.get("syncedLyrics") instanceof String s && !s.isBlank() ? s : null;
   }

   private static String enc(String s) {
      return URLEncoder.encode(s, StandardCharsets.UTF_8);
   }

   private static Object get(String url) throws Exception {
      HttpResponse<String> r = HTTP.send(
         HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(10L)).header("User-Agent", "MarveVisuals/0.1").GET().build(),
         BodyHandlers.ofString()
      );
      return r.statusCode() == 200 ? Json.parse(r.body()) : null;
   }
}
