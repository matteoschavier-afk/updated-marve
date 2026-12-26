package dev.marve.visuals.gui;

import dev.marve.visuals.api.Canvas;
import dev.marve.visuals.core.Category;
import dev.marve.visuals.core.Marve;
import dev.marve.visuals.core.Module;
import dev.marve.visuals.core.Setting;
import dev.marve.visuals.util.Anim;
import dev.marve.visuals.util.Clock;
import dev.marve.visuals.util.Colors;
import dev.marve.visuals.util.Gfx;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class ClickGui {
   public static final int KEY_ESCAPE = 256;
   public static final int KEY_BACKSPACE = 259;
   private static final int HEAD = 40;
   private static final int CARD = 30;
   private static final int STEP = 34;
   private static final Map<String, String> SUB = new HashMap<>();
   private final Marve ctx;
   private final List<ClickGui.Hit> hits = new ArrayList<>();
   private final Anim.Smooth open = new Anim.Smooth();
   private final Anim.Smooth page = new Anim.Smooth();
   private final Anim.Smooth glide = new Anim.Smooth();
   private final Map<Object, Anim.Smooth> hovers = new HashMap<>();
   private Category category;
   private Module detail;
   private String query = "";
   private boolean closing;
   private int scroll;
   private int maxScroll;
   private int rx;
   private int ry;
   private long rippleAt;
   private Object rippleKey;
   private ClickGui.Click drag;

   public ClickGui(Marve ctx) {
      this.ctx = ctx;
   }

   public void open() {
      this.closing = false;
      this.query = "";
      this.drag = null;
      this.open.snap(0.0F);
      this.page.snap(0.0F);
   }

   public void close() {
      this.closing = true;
      this.drag = null;
      this.ctx.config.saveCurrent();
   }

   public boolean isClosed() {
      return this.closing && this.open.get() <= 0.02F;
   }

   public String query() {
      return this.query;
   }

   private void go(Category c, Module m) {
      this.category = c;
      this.detail = m;
      this.query = "";
      this.scroll = 0;
      this.glide.snap(0.0F);
      this.page.snap(0.0F);
   }

   private void back() {
      if (!this.query.isEmpty()) {
         this.query = "";
         this.scroll = 0;
      } else if (this.detail != null) {
         this.go(this.category, null);
      } else {
         this.go(null, null);
      }
   }

   private static String fit(Canvas c, String s, int w) {
      if (c.textWidth(s) <= w) {
         return s;
      } else {
         while (!s.isEmpty() && c.textWidth(s + "..") > w) {
            s = s.substring(0, s.length() - 1);
         }

         return s + "..";
      }
   }

   private static void round(Canvas c, int x, int y, int w, int h, int r, int argb) {
      r = Math.max(0, Math.min(r, Math.min(w, h) / 2));
      c.fill(x, y + r, x + w, y + h - r, argb);

      for (int i = 0; i < r; i++) {
         double dy = r - i - 0.5;
         double in = r - Math.sqrt(r * r - dy * dy);
         int n = (int)Math.ceil(in);
         int soft = Colors.a(argb, (argb >>> 24) / 255.0F * (float)(n - in));

         for (int row : new int[]{y + i, y + h - 1 - i}) {
            c.fill(x + n, row, x + w - n, row + 1, argb);
            if (n > 0) {
               c.fill(x + n - 1, row, x + n, row + 1, soft);
               c.fill(x + w - n, row, x + w - n + 1, row + 1, soft);
            }
         }
      }
   }

   private float hover(Object key, boolean on) {
      return this.hovers.computeIfAbsent(key, k -> new Anim.Smooth()).to(on ? 1.0F : 0.0F, 18.0F);
   }

   private void card(Canvas c, Object key, int x, int y, int w, int h, boolean hot, float on, float o) {
      float hv = this.hover(key, hot);
      float age = key.equals(this.rippleKey) ? (float)(Clock.nanos() - this.rippleAt) / 4.5E8F : 1.0F;
      int s = age < 0.3F ? 1 : 0;
      int accent = this.ctx.theme.accent();
      if (on > 0.02F || hv > 0.02F) {
         round(c, x + s - 1, y + s - 1, w - 2 * s + 2, h - 2 * s + 2, 7, Colors.a(accent, Math.max(on * 0.4F, hv * 0.55F) * o));
      }

      round(c, x + s, y + s, w - 2 * s, h - 2 * s, 6, Colors.a(Colors.lerp(Colors.lerp(2236966, 2894898, hv), accent, on * 0.08F), o));
      if (age < 1.0F) {
         c.clip(x + 1, y + 1, x + w - 1, y + h - 1);
         int r = Math.round(Anim.outCubic(age) * w);
         round(c, this.rx - r, this.ry - r, 2 * r, 2 * r, r, Colors.a(16777215, 0.14F * (1.0F - age) * o));
         c.unclip();
      }
   }

   public void render(Canvas c, int mx, int my) {
      this.hits.clear();
      float o = this.open.to(this.closing ? 0.0F : 1.0F, 14.0F);
      if (!(o <= 0.02F)) {
         float in = Anim.outBack(o);
         float turn = Anim.outCubic(this.page.to(1.0F, 6.0F));
         int W = Math.min(400, c.width() - 16);
         int H = Math.min(300, c.height() - 16);
         int w = Math.round(W * (0.9F + 0.1F * in));
         int h = Math.round(H * (0.9F + 0.1F * in));
         int x = (c.width() - w) / 2;
         int y = (c.height() - h) / 2 + Math.round((1.0F - o) * 14.0F);
         int accent = this.ctx.theme.accent();
         c.fill(0, 0, c.width(), c.height(), Colors.a(0x05030F, 0.55F * o));
         this.stars(c, o);

         for (int i = 4; i > 0; i--) {
            round(c, x - i, y - i + 2, w + 2 * i, h + 2 * i, 10 + i, Colors.a(0, 0.09F * o));
         }

         this.border(c, x, y, w, h, o);
         round(c, x, y, w, h, 10, Colors.a(0x100E1A, 0.97F * o));
         c.clip(x, y, x + w, y + h);
         boolean home = this.category == null && this.query.isEmpty();
         boolean canBack = this.category != null || !this.query.isEmpty();
         int tx = x + 10;
         if (canBack) {
            float hv = this.hover("back", inside(mx, my, x + 9, y + 9, 22, 22));
            round(c, x + 9, y + 9, 22, 22, 6, Colors.a(Colors.lerp(2697518, accent, hv * 0.6F), o));
            c.bold("<", x + 17 - Math.round(hv * 2.0F), y + 16, Colors.a(16777215, o));
            this.add(x + 9, y + 9, 22, 22, (px, b) -> this.back(), false);
            tx = x + 39;
         }

         String title = !this.query.isEmpty() ? "Search" : (this.detail != null ? this.detail.name : (this.category != null ? this.category.label : "Marve"));
         String subtitle = !this.query.isEmpty()
            ? "All modules"
            : (
               this.detail != null
                  ? SUB.getOrDefault(this.detail.name, "Settings")
                  : (
                     this.category == null
                        ? "Visual client"
                        : this.category.hint
                  )
            );
         if (!home) {
            c.bold(title, tx, y + 11, Colors.a(16777215, o));
            c.small(subtitle, tx, y + 23, Colors.a(10132130, o));
         }
         int sw = Math.min(118, w / 2 - 16);
         int sx = home ? x + (w - sw) / 2 : x + w - sw - 9;
         int searchY = home ? y + h - 28 : y + 10;
         round(c, sx, searchY, sw, 20, 10, Colors.a(this.query.isEmpty() ? 2697518 : 3421244, o));
         c.text(
            this.query.isEmpty() ? "Search modules..." : fit(c, this.query, sw - 20) + ((Clock.nanos() / 500000000L & 1L) == 0L ? "|" : ""),
            sx + 9,
            searchY + 6,
            Colors.a(this.query.isEmpty() ? 8750477 : 16777215, o)
         );
         int top = home ? y + 6 : y + 40;
         int bottom = home ? y + h - 32 : y + h - 8;
         int left = x + 9;
         int cw = w - 22;
         float sc = this.glide.to(this.scroll, 18.0F);
         int cy = top + Math.round((1.0F - turn) * 16.0F) - Math.round(sc);
         float a = o * turn;
         boolean live = my >= top && my < bottom;
         c.clip(x, top, x + w, bottom);
         int first = this.hits.size();
         int content;
         if (this.detail != null && this.query.isEmpty()) {
            int py = cy;

            for (Setting<?> s : this.detail.settings) {
               if (s.visible()) {
                  int sh = height(s);
                  this.setting(c, s, left, py, cw, a);
                  py += sh + 4;
               }
            }

            if (this.detail.settings.isEmpty()) {
               c.text("No settings", left + 4, cy + 4, Colors.a(10132130, a));
            }

            content = py - cy;
         } else if (home) {
            content = this.home(c, left, cy, cw, bottom - top, mx, my, live, a);
         } else {
            String q = this.query.toLowerCase(Locale.ROOT);
            List<Module> mods = new ArrayList<>();

            for (Module m : this.query.isEmpty() ? this.ctx.modules.in(this.category) : this.ctx.modules.all) {
               if (q.isEmpty() || (m.name + " " + SUB.getOrDefault(m.name, "")).toLowerCase(Locale.ROOT).contains(q)) {
                  mods.add(m);
               }
            }

            int half = (cw - 6) / 2;

            for (int i = 0; i < mods.size(); i++) {
               Module mxx = mods.get(i);
               int bx = left + i % 2 * (half + 6);
               int by = cy + i / 2 * 34 + Math.round((1.0F - turn) * (i / 2) * 4.0F);
               float on = mxx.guiOn.to(mxx.isEnabled() ? 1.0F : 0.0F, 12.0F);
               if (by + 30 >= top && by <= bottom) {
                  this.card(c, mxx, bx, by, half, 30, live && inside(mx, my, bx, by, half, 30), on, a);
                  c.bold(fit(c, mxx.name, half - 38), bx + 9, by + 6, Colors.a(mxx.broken ? 16281969 : 16777215, a));
                  c.small(fit(c, SUB.getOrDefault(mxx.name, mxx.sub), half - 36), bx + 9, by + 18, Colors.a(10132130, a));
                  round(c, bx + half - 29, by + 9, 22, 12, 6, Colors.a(Colors.lerp(4539724, accent, on), a));
                  float k = mxx.isEnabled() ? Anim.outBack(on) : 1.0F - Anim.outBack(1.0F - on);
                  round(c, bx + half - 27 + Math.round(10.0F * k), by + 11, 8, 8, 4, Colors.a(16777215, a));
                  this.add(bx, by, half, 30, (px, b) -> {
                     this.ripple(mxx, px);
                     if (b == 1) {
                        this.go(mxx.category, mxx);
                     } else if (b == 0 && !mxx.broken) {
                        mxx.toggle();
                     }
                  }, false);
               }
            }

            content = (mods.size() + 1) / 2 * 34;
            if (mods.isEmpty()) {
               c.text("Nothing found", left + 4, cy + 4, Colors.a(10132130, a));
            }
         }

         c.unclip();

         for (int ix = this.hits.size() - 1; ix >= first; ix--) {
            ClickGui.Hit t = this.hits.get(ix);
            int y1 = Math.max(t.y, top);
            int y2 = Math.min(t.y + t.h, bottom);
            if (y2 <= y1) {
               this.hits.remove(ix);
            } else {
               this.hits.set(ix, new ClickGui.Hit(t.x, y1, t.w, y2 - y1, t.click, t.draggable));
            }
         }

         this.maxScroll = Math.max(0, content - (bottom - top));
         this.scroll = Math.min(this.scroll, this.maxScroll);
         if (this.maxScroll > 0) {
            int track = bottom - top;
            int bar = Math.max(16, track * track / content);
            round(c, x + w - 8, top + Math.round((track - bar) * Math.min(1.0F, sc / this.maxScroll)), 3, bar, 1, Colors.a(7039860, o));
         }

         c.unclip();
         if (this.category != null && this.detail == null && this.query.isEmpty() && y + h + 12 <= c.height()) {
            Gfx.centered(c, "Right-click a card for settings", c.width() / 2, y + h + 3, Colors.a(13684950, o));
         }
      }
   }

   private int home(Canvas c, int left, int cy, int cw, int view, int mx, int my, boolean live, float a) {
      int mid = left + cw / 2;
      Gfx.centered(c, "W E L C O M E   T O", mid, cy + 6, Colors.a(0xC4B5FD, a));
      logo(c, "MARVE VISUALS", mid, cy + 20, cw >= 240 ? 3 : 2, a);
      int cols = cw >= 280 ? 3 : 2;
      int tw = (cw - (cols - 1) * 6) / cols;
      int th = Math.max(54, Math.min(80, (view - 58) / ((Category.values().length + cols - 1) / cols) - 6));
      int i = 0;

      for (Category cat : Category.values()) {
         float k = Anim.outBack(Anim.clamp01(this.page.get() * 2.2F - i * 0.18F));
         int bx = left + i % cols * (tw + 6);
         int by = cy + 52 + i / cols * (th + 6) + Math.round((1.0F - k) * 22.0F);
         boolean hot = live && inside(mx, my, bx, by, tw, th);
         float hv = this.hover(cat, hot);
         int lift = Math.round(hv * 2.0F);
         round(c, bx - 1, by - lift - 1, tw + 2, th + 2, 8, Colors.a(cat.color, (0.25F + 0.75F * hv) * a));
         round(c, bx, by - lift, tw, th, 7, Colors.a(Colors.lerp(0x191627, cat.color, 0.06F + hv * 0.2F), a));
         icon(c, cat, bx + tw / 2 - 7, by - lift + th / 2 - 20, Colors.a(cat.color, a));
         Gfx.centered(c, cat.label, bx + tw / 2, by - lift + th / 2 - 1, Colors.a(0xFFFFFF, a));
         long on = this.ctx.modules.in(cat).stream().filter(Module::isEnabled).count();
         String info = on + "/" + this.ctx.modules.in(cat).size() + " aktiv";
         c.small(info, bx + (tw - c.smallWidth(info)) / 2, by - lift + th / 2 + 13, Colors.a(0x9A9AB8, a));
         this.add(bx, by, tw, th, (px, b) -> this.go(cat, null), false);
         i++;
      }

      int rows = (Category.values().length + cols - 1) / cols;
      return 52 + rows * (th + 6);
   }

   private static void logo(Canvas c, String text, int cx, int y, int px, float a) {
      String chars = "MARVEISUL ";
      int[][] glyphs = {
         {17, 27, 21, 17, 17}, {14, 17, 31, 17, 17}, {30, 17, 30, 18, 17}, {17, 17, 17, 10, 4}, {31, 16, 30, 16, 31},
         {31, 4, 4, 4, 31}, {15, 16, 14, 1, 30}, {17, 17, 17, 17, 14}, {16, 16, 16, 16, 31}, {0, 0, 0, 0, 0}
      };
      int width = text.length() * 6 * px - px;
      int x = cx - width / 2;
      float t = Colors.time();

      for (int n = 0; n < text.length(); n++) {
         int[] g = glyphs[chars.indexOf(text.charAt(n))];
         int bob = Math.round((float) Math.sin(t * 3.0F - n * 0.5F) * 1.2F);
         int rgb = Colors.palette(n / 16.0F - t * 0.25F, 0x8B5CF6, 0x38BDF8, 0xF472B6);

         for (int row = 0; row < 5; row++) {
            for (int col = 0; col < 5; col++) {
               if ((g[row] & 16 >> col) != 0) {
                  int gx = x + n * 6 * px + col * px;
                  int gy = y + row * px + bob;
                  c.fill(gx + 1, gy + 2, gx + px + 1, gy + px + 2, Colors.a(rgb, 0.3F * a));
                  c.fill(gx, gy, gx + px, gy + px, Colors.a(Colors.lerp(rgb, 0xFFFFFF, row < 2 ? 0.3F : 0.0F), a));
               }
            }
         }
      }
   }

   private static void icon(Canvas c, Category cat, int x, int y, int argb) {
      String[] rows = switch (cat) {
         case SKY -> new String[]{"...#...", "...#...", "..###..", "#######", "..###..", "...#...", "...#..."};
         case COMBAT -> new String[]{".....##", "....###", "#..###.", "####...", ".##....", "###....", "#..#..."};
         case COSMETICS -> new String[]{".......", "...#...", "..###..", ".#####.", "#######", ".......", "#.#.#.#"};
         case WORLD -> new String[]{"..###..", ".#.#.#.", "#..#..#", "#######", "#..#..#", ".#.#.#.", "..###.."};
         case HUD -> new String[]{"#######", "#.....#", "#.##..#", "#.....#", "#######", "..###..", ".#####."};
         case CLIENT -> new String[]{"..#.#..", "#######", ".##.##.", "##...##", ".##.##.", "#######", "..#.#.."};
      };

      for (int r = 0; r < 7; r++) {
         for (int k = 0; k < 7; k++) {
            if (rows[r].charAt(k) == '#') {
               c.fill(x + k * 2, y + r * 2, x + k * 2 + 2, y + r * 2 + 2, argb);
            }
         }
      }
   }

   private void stars(Canvas c, float o) {
      float t = Colors.time();

      for (int i = 0; i < 70; i++) {
         int x = Math.floorMod(i * 7919 + (int) (t * (3 + i % 5)), Math.max(1, c.width()));
         int y = Math.floorMod(i * 6151 - (int) (t * (5 + i % 9)), Math.max(1, c.height()));
         int size = i % 11 == 0 ? 2 : 1;
         float twinkle = 0.35F + 0.35F * (float) Math.sin(t * 2.0F + i);
         c.fill(x, y, x + size, y + size, Colors.a(Colors.palette(i / 70.0F, 0x8B5CF6, 0x38BDF8, 0xF472B6), twinkle * o));
      }
   }

   private void border(Canvas c, int x, int y, int w, int h, float o) {
      float t = Colors.time() * 0.2F;

      for (int ring = 3; ring >= 1; ring--) {
         float alpha = (ring == 1 ? 0.95F : 0.18F) * o;

         for (int i = 10; i < w - 10; i += 4) {
            int len = Math.min(4, w - 10 - i);
            c.fill(x + i, y - ring, x + i + len, y - ring + 1, Colors.a(wave((float) i / w - t), alpha));
            c.fill(x + i, y + h + ring - 1, x + i + len, y + h + ring, Colors.a(wave((float) i / w + t), alpha));
         }

         for (int i = 10; i < h - 10; i += 4) {
            int len = Math.min(4, h - 10 - i);
            c.fill(x - ring, y + i, x - ring + 1, y + i + len, Colors.a(wave((float) i / h + t), alpha));
            c.fill(x + w + ring - 1, y + i, x + w + ring, y + i + len, Colors.a(wave((float) i / h - t), alpha));
         }
      }
   }

   private static int wave(float phase) {
      return Colors.palette(phase, 0x8B5CF6, 0x38BDF8, 0xF472B6);
   }

   private void ripple(Object key, int px) {
      this.rippleKey = key;
      this.rippleAt = Clock.nanos();
      this.rx = px;
   }

   private static boolean inside(int mx, int my, int x, int y, int w, int h) {
      return mx >= x && mx < x + w && my >= y && my < y + h;
   }

   private static int height(Setting<?> s) {
      return s instanceof Setting.Num ? 20 : (s instanceof Setting.Color ? 36 : 14);
   }

   private void add(int x, int y, int w, int h, ClickGui.Click click, boolean draggable) {
      this.hits.add(new ClickGui.Hit(x, y, w, h, click, draggable));
   }

   private static float ratio(int mx, int x, int w) {
      return Anim.clamp01((float)(mx - x) / w);
   }

   private void setting(Canvas c, Setting<?> s, int x, int y, int w, float o) {
      int text = Colors.a(13223386, o);
      int accent = Colors.a(this.ctx.theme.accent(), o);
      int bx = x + 7;
      int bw = w - 14;
      c.fill(x, y, x + w, y + height(s), Colors.a(723728, 0.96F * o));
      if (s instanceof Setting.Bool b) {
         Gfx.text(c, fit(c, s.name, w - 28), bx, y + 3, text);
         Gfx.roundRect(c, x + w - 19, y + 3, 12, 8, 4, b.get() ? accent : Colors.a(3486271, o));
         int knob = x + w - (b.get() ? 14 : 18);
         c.fill(knob, y + 4, knob + 6, y + 10, Colors.a(16777215, o));
         this.add(x, y, w, 14, (px, btn) -> b.set(!(Boolean)b.get()), false);
      } else if (s instanceof Setting.Num n) {
         String val = n.display();
         Gfx.text(c, fit(c, s.name, bw - c.textWidth(val) - 4), bx, y + 2, text);
         Gfx.text(c, val, x + w - 7 - c.textWidth(val), y + 2, Colors.a(16777215, o));
         c.fill(bx, y + 14, bx + bw, y + 16, Colors.a(3486271, o));
         c.fill(bx, y + 14, bx + (int)Math.round(bw * ((Double)n.get() - n.min) / (n.max - n.min)), y + 16, accent);
         this.add(x, y, w, 20, (px, btn) -> n.setRaw(n.min + (n.max - n.min) * ratio(px, bx, bw)), true);
      } else if (s instanceof Setting.Mode m) {
         String val = fit(c, (String)m.get(), bw / 2 + 8);
         Gfx.text(c, fit(c, s.name, bw - c.textWidth(val) - 4), bx, y + 3, text);
         Gfx.text(c, val, x + w - 7 - c.textWidth(val), y + 3, accent);
         this.add(x, y, w, 14, (px, btn) -> m.step(btn == 1 ? -1 : 1), false);
      } else if (s instanceof Setting.Color col) {
         Gfx.text(c, fit(c, s.name, w - 28), bx, y + 2, text);
         c.fill(x + w - 19, y + 2, x + w - 7, y + 10, Colors.a((Integer)col.get(), o));
         float[] hsb = col.hsb();

         for (int row = 0; row < 3; row++) {
            int ch = row;
            int ry = y + 13 + row * 7;
            Gfx.hBar(c, bx, ry, bw, 5, i -> {
               float t = (float)i / bw;
               return Colors.hsb(ch == 0 ? t : hsb[0], ch == 1 ? t : (ch == 0 ? 0.85F : hsb[1]), ch == 2 ? t : (ch == 0 ? 1.0F : hsb[2]));
            }, o);
            int mark = bx + Math.round(hsb[row] * (bw - 1));
            c.fill(mark, ry - 1, mark + 1, ry + 6, Colors.a(16777215, o));
            this.add(bx, ry, bw, 6, (px, btn) -> {
               float[] now = col.hsb();
               now[ch] = ratio(px, bx, bw - 1);
               col.setHsb(now[0], now[1], now[2]);
            }, true);
         }
      } else if (s instanceof Setting.Action a) {
         Gfx.roundRect(c, bx, y + 1, bw, 12, 3, Colors.a(2762296, o));
         Gfx.centered(c, fit(c, s.name, bw - 4), x + w / 2, y + 3, text);
         this.add(x, y, w, 14, (px, btn) -> {
            if (btn == 0) {
               a.run.run();
            }
         }, false);
      }
   }

   public void mouseDown(int mx, int my, int button) {
      if (!this.closing) {
         for (int i = this.hits.size() - 1; i >= 0; i--) {
            ClickGui.Hit h = this.hits.get(i);
            if (inside(mx, my, h.x, h.y, h.w, h.h)) {
               if (h.draggable) {
                  if (button != 0) {
                     return;
                  }

                  this.drag = h.click;
               }

               this.ry = my;
               h.click.on(mx, button);
               return;
            }
         }
      }
   }

   public void mouseDrag(int mx) {
      if (this.drag != null) {
         this.drag.on(mx, 0);
      }
   }

   public void mouseUp() {
      this.drag = null;
   }

   public void scroll(double amount) {
      this.scroll = Math.max(0, Math.min(this.maxScroll, this.scroll - (int)Math.round(amount * 24.0)));
   }

   public void charTyped(char ch) {
      if (ch >= ' ' && ch != 127 && this.query.length() < 24) {
         this.query = this.query + ch;
         this.scroll = 0;
      }
   }

   public void keyPressed(int key) {
      if (key == 256) {
         this.close();
      } else if (key == 259 && !this.query.isEmpty()) {
         this.query = this.query.substring(0, this.query.length() - 1);
      }
   }

   static {
      String[] d = "Sky=Sky presets;Lyrics=3D Spotify lyrics;Hit Effects=Hit particles;China Hat=Animated hat;Trails=Glowing trail;FPS Counter=Frame rate;CPS Counter=Clicks per second;Keystrokes=Key display;Crosshair=Custom crosshair;Theme=Colors & style;Presets=Save & load;Jump Circles=Jump rings;Halo=Ring of light;Target Ring=Target marker;Ambience=Floating particles;Shield=Energy bubble;Constellation=Linked stars;Aurora=Sky curtains;Petals=Falling petals;Lanterns=Sky lanterns;Stardust=Twinkling stars;Wings=Glowing wings;Orbit Orbs=Circling lights;Shooting Stars=Night streaks;Watermark=Logo;Clock=Local time;Coordinates=Your position;Combo Counter=Hit streak;Grid=Ground grid;Energy=Rising streaks;Footsteps=Glowing footprints;Kill Effects=Finishers on your kills;Block Overlay=Block highlight"
         .split(";");

      for (String e : d) {
         String[] kv = e.split("=", 2);
         SUB.put(kv[0], kv[1]);
      }
   }

   private interface Click {
      void on(int var1, int var2);
   }

   private record Hit(int x, int y, int w, int h, ClickGui.Click click, boolean draggable) {
   }
}
