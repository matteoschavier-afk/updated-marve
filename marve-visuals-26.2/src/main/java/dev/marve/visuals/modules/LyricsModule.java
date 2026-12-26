package dev.marve.visuals.modules;

import dev.marve.visuals.api.Frame;
import dev.marve.visuals.api.Scene3D;
import dev.marve.visuals.api.TextCmd;
import dev.marve.visuals.api.TickCtx;
import dev.marve.visuals.core.Category;
import dev.marve.visuals.core.Marve;
import dev.marve.visuals.core.Module;
import dev.marve.visuals.core.Setting;
import dev.marve.visuals.lyrics.Lrc;
import dev.marve.visuals.lyrics.LrcLib;
import dev.marve.visuals.lyrics.Spotify;
import dev.marve.visuals.util.Anim;
import dev.marve.visuals.util.Clock;
import dev.marve.visuals.util.Colors;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class LyricsModule extends Module {
   private final Setting.Mode font = this.mode("Font", "Default", new String[]{"Default", "Uniform", "Galactic", "Illager"});
   private final Setting.Mode anim = this.mode("Animation", "Rise", new String[]{"Rise", "Pop", "Wave", "Spiral", "Fade"});
   private final Setting.Mode anchorMode = this.mode("Anchor", "Follow", new String[]{"Follow", "Fixed"});
   private final Setting.Color textColor = this.color("Text Color", 15263472);
   private final Setting.Color activeColor = this.color("Active Color", 10980346);
   private final Setting.Bool rainbow = this.bool("Rainbow", false);
   private final Setting.Bool shadow = this.bool("Shadow", true);
   private final Setting.Bool throughBlocks = this.bool("Through Blocks", true);
   private final Setting.Bool preview = this.bool("Next Line", true);
   private final Setting.Num size = this.num("Size", 1.0, 0.4, 3.0, 0.05);
   private final Setting.Num distance = this.num("Distance", 45.0, 20.0, 120.0, 1.0);
   private final Setting.Num elevation = this.num("Height", 28.0, -10.0, 80.0, 1.0);
   private final Setting.Num yaw = this.num("Yaw", 0.0, 0.0, 359.0, 1.0);
   private final Setting.Num syncOffset = this.num("Sync Offset (ms)", 0.0, -3000.0, 3000.0, 25.0);
   private final Spotify spotify;
   private volatile List<Lrc.Line> lines = List.of();
   private volatile boolean loading;
   private String loadedId = "";
   private final Map<Integer, LyricsModule.View> views = new HashMap<>();
   private int viewFont = -1;
   private float anchor;
   private boolean anchorInit;
   private long lastNs = Clock.nanos();
   private final Anim.Smooth vis = new Anim.Smooth();

   public LyricsModule(Marve ctx) {
      super(ctx, "Lyrics", "Synchrone 3D-Lyrics am Himmel (Spotify).", Category.WORLD, "Lyrics");
      this.spotify = new Spotify(ctx.platform);
      this.action("Spotify Login", () -> this.spotify.login());
      this.action("Status im Chat", () -> ctx.platform.chat("Spotify: " + this.spotify.status()));
      this.yaw.vis = () -> this.anchorMode.is("Fixed");
      this.activeColor.vis = () -> !(Boolean)this.rainbow.get();
      this.textColor.vis = () -> !(Boolean)this.rainbow.get();
   }

   public Spotify spotify() {
      return this.spotify;
   }

   @Override
   public void onEnable() {
      this.spotify.start();
   }

   @Override
   public void onDisable() {
      this.spotify.stop();
      this.lines = List.of();
      this.loadedId = "";
      this.views.clear();
   }

   public void inject(Spotify.Track t, List<Lrc.Line> l) {
      this.loadedId = t.id();
      this.lines = l;
      this.views.clear();
   }

   @Override
   public void onTick(TickCtx t) {
      Spotify.Track tr = this.spotify.track();
      if (tr != null && !tr.id().equals(this.loadedId) && !this.loading) {
         this.loadedId = tr.id();
         this.loading = true;
         this.views.clear();
         this.lines = List.of();
         CompletableFuture.<List<Lrc.Line>>supplyAsync(() -> LrcLib.fetch(tr.title(), tr.artist(), tr.durationMs())).whenComplete((l, e) -> {
            this.lines = l == null ? List.of() : l;
            this.loading = false;
         });
      }
   }

   private int fontId() {
      return Math.max(0, this.font.options.indexOf(this.font.get()));
   }

   private static float wrap(float a) {
      return a - 360.0F * (float)Math.floor((a + 180.0F) / 360.0F);
   }

   @Override
   public void onWorld(Scene3D s, Frame f) {
      List<Lrc.Line> ls = this.lines;
      float v = this.vis.to(this.spotify.isPlaying() && !ls.isEmpty() ? 1.0F : 0.0F, 6.0F);
      if (!(v < 0.02F)) {
         long pos = this.spotify.positionMs() + (long)((Double)this.syncOffset.get()).doubleValue();
         int idx = Lrc.indexAt(ls, pos);
         long now = Clock.nanos();
         float dt = Math.min((float)(now - this.lastNs) / 1.0E9F, 0.1F);
         this.lastNs = now;
         boolean fixed = this.anchorMode.is("Fixed");
         if (!fixed && this.anchorInit) {
            this.anchor = this.anchor + wrap(f.yaw() - this.anchor) * (1.0F - (float)Math.exp(-2.5F * dt));
         } else {
            this.anchor = fixed ? this.yaw.f() : f.yaw();
            this.anchorInit = true;
         }

         int fid = this.fontId();
         if (fid != this.viewFont) {
            this.views.clear();
            this.viewFont = fid;
         }

         double yr = Math.toRadians(this.anchor);
         double el = Math.toRadians((Double)this.elevation.get());
         double d = (Double)this.distance.get();
         LyricsModule.Anchor a = new LyricsModule.Anchor(
            (float)(-Math.sin(yr) * Math.cos(el) * d),
            (float)(Math.sin(el) * d),
            (float)(Math.cos(yr) * Math.cos(el) * d),
            this.anchor,
            (float)(-(Double)this.elevation.get()),
            (float)(d * 0.8),
            v
         );
         float base = (float)(0.0042 * d) * this.size.f();
         float lineH = base * 9.0F * 1.8F;
         if (idx >= 0) {
            this.drawLine(s, a, ls, idx, pos, 0, 0.0F, base);
         }

         if (idx >= 1 && pos - ls.get(idx).ms() < 900L) {
            this.drawLine(s, a, ls, idx - 1, pos, 2, 0.0F, base);
         }

         if ((Boolean)this.preview.get() && idx + 1 < ls.size()) {
            this.drawLine(s, a, ls, idx + 1, pos, 1, lineH, base * 0.62F);
         }
      }
   }

   private LyricsModule.View build(String txt) {
      List<LyricsModule.Word> out = new ArrayList<>();
      float total = 0.0F;
      int chars = 0;
      int fid = this.fontId();

      for (String w : txt.trim().split("\\s+")) {
         float wid = this.ctx.platform.textWidth(w, fid);
         out.add(new LyricsModule.Word(w, wid, w.length() + 1));
         total += wid;
         chars += w.length() + 1;
      }

      float gap = this.ctx.platform.textWidth(" ", fid);
      return new LyricsModule.View(out, total + gap * Math.max(0, out.size() - 1), chars, gap);
   }

   private void drawLine(Scene3D s, LyricsModule.Anchor a, List<Lrc.Line> ls, int li, long pos, int role, float dyBlocks, float scale) {
      String txt = ls.get(li).text();
      if (!txt.isBlank()) {
         LyricsModule.View v = this.views.computeIfAbsent(li, k -> this.build(txt));
         if (!v.words.isEmpty()) {
            long ls0 = ls.get(li).ms();
            long le = li + 1 < ls.size() ? ls.get(li + 1).ms() : ls0 + 4000L;
            long dur = Math.max(300L, Math.min(le - ls0, 9000L));
            float sc0 = Math.min(scale, a.maxW / Math.max(1.0F, v.total));
            float t = Colors.time();
            String an = (String)this.anim.get();
            float cum = 0.0F;
            float x0 = -v.total / 2.0F;
            float previewIn = li > 0 ? Anim.clamp01((float)(pos - ls.get(li - 1).ms()) / 350.0F) : 1.0F;
            int chars = 0;
            int fid = this.fontId();

            for (int i = 0; i < v.words.size(); i++) {
               LyricsModule.Word w = v.words.get(i);
               long ws = ls0 + dur * chars / Math.max(1, v.chars);
               long we = ls0 + dur * (chars + w.chars) / Math.max(1, v.chars);
               chars += w.chars;
               float cx = x0 + cum + w.w / 2.0F;
               cum += w.w + v.gap;
               float out = 0.0F;
               float ra = 1.0F;
               float in;
               if (role == 1) {
                  in = previewIn;
                  ra = 0.38F;
               } else if (role == 2) {
                  in = 1.0F;
                  out = Anim.clamp01((float)(pos - le - i * 30L) / 380.0F);
               } else {
                  in = Anim.clamp01((float)(pos - (ls0 - 260L + i * 45L)) / 400.0F);
               }

               float e = Anim.outCubic(in);
               float al = e * (1.0F - out) * ra * a.vis;
               if (!(al < 0.03F)) {
                  float py = 0.0F;
                  float pz = 0.0F;
                  float sc = 1.0F;
                  float ry = 0.0F;
                  switch (an) {
                     case "Rise":
                        py = (1.0F - e) * 14.0F - out * 16.0F;
                        break;
                     case "Pop":
                        sc = (0.15F + 0.85F * Anim.outBack(in)) * (1.0F + out * 0.5F);
                        break;
                     case "Wave":
                        py = (float)Math.sin(t * 3.0 + i * 0.7) * 2.6F + (1.0F - e) * 7.0F - out * 8.0F;
                        break;
                     case "Spiral":
                        ry = (1.0F - e) * 270.0F - out * 200.0F;
                        pz = (1.0F - e) * -14.0F;
                        break;
                     default:
                        pz = (1.0F - e) * -14.0F + out * 14.0F;
                  }

                  if (role == 0 && pos >= ws && pos < we) {
                     sc *= 1.0F + 0.16F * (float)Math.sin(Math.PI * (pos - ws) / Math.max(1L, we - ws));
                  }

                  int base = this.rainbow.get() ? Colors.hsb(t * 0.12F + i * 0.07F, 0.55F, 1.0F) : (Integer)this.textColor.get();
                  int act = this.rainbow.get() ? Colors.hsb(t * 0.12F + i * 0.07F + 0.5F, 0.8F, 1.0F) : (Integer)this.activeColor.get();
                  float sung = role == 0 ? Anim.clamp01((float)(pos - ws) / 140.0F) : (role == 2 ? 1.0F : 0.0F);
                  int col = Colors.a(Colors.lerp(base, act, sung), al);
                  s.text(
                     new TextCmd(
                        w.text,
                        fid,
                        a.x,
                        a.y,
                        a.z,
                        a.yaw,
                        a.pitch,
                        sc0,
                        cx,
                        py + dyBlocks / sc0,
                        pz,
                        ry,
                        sc,
                        col,
                        (Boolean)this.shadow.get(),
                        (Boolean)this.throughBlocks.get()
                     )
                  );
               }
            }
         }
      }
   }

   private record Anchor(float x, float y, float z, float yaw, float pitch, float maxW, float vis) {
   }

   private record View(List<LyricsModule.Word> words, float total, int chars, float gap) {
   }

   private record Word(String text, float w, int chars) {
   }
}
