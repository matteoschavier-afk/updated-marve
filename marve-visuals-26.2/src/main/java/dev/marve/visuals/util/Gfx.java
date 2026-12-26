package dev.marve.visuals.util;

import dev.marve.visuals.api.Canvas;
import java.util.function.IntUnaryOperator;

public final class Gfx {
   private Gfx() {
   }

   public static void text(Canvas c, String s, int x, int y, int argb) {
      if (argb >>> 24 >= 8) {
         c.text(s, x, y, argb);
      }
   }

   public static void centered(Canvas c, String s, int cx, int y, int argb) {
      text(c, s, cx - c.textWidth(s) / 2, y, argb);
   }

   public static void roundRect(Canvas c, int x, int y, int w, int h, int r, int argb) {
      r = Math.max(0, Math.min(r, Math.min(w, h) / 2));
      if (r == 0) {
         c.fill(x, y, x + w, y + h, argb);
      } else {
         c.fill(x, y + r, x + w, y + h - r, argb);

         for (int i = 0; i < r; i++) {
            double dy = r - i - 0.5;
            int inset = r - (int)Math.round(Math.sqrt(r * r - dy * dy));
            c.fill(x + inset, y + i, x + w - inset, y + i + 1, argb);
            c.fill(x + inset, y + h - i - 1, x + w - inset, y + h - i, argb);
         }
      }
   }

   public static void outline(Canvas c, int x, int y, int w, int h, int argb) {
      c.fill(x, y, x + w, y + 1, argb);
      c.fill(x, y + h - 1, x + w, y + h, argb);
      c.fill(x, y + 1, x + 1, y + h - 1, argb);
      c.fill(x + w - 1, y + 1, x + w, y + h - 1, argb);
   }

   public static void hBar(Canvas c, int x, int y, int w, int h, IntUnaryOperator rgbAt, float alpha) {
      for (int i = 0; i < w; i += 2) {
         c.fill(x + i, y, Math.min(x + i + 2, x + w), y + h, Colors.a(rgbAt.applyAsInt(i), alpha));
      }
   }
}
