package dev.marve.visuals.util;

import java.awt.Color;

public final class Colors {
   private static final long START = Clock.nanos();

   private Colors() {
   }

   public static float time() {
      return (float)(Clock.nanos() - START) / 1.0E9F;
   }

   public static int a(int rgb, float alpha) {
      return Math.round(Anim.clamp01(alpha) * 255.0F) << 24 | rgb & 16777215;
   }

   public static int lerp(int x, int y, float t) {
      t = Anim.clamp01(t);
      int out = 0;

      for (int s = 0; s <= 16; s += 8) {
         int a = x >> s & 0xFF;
         int b = y >> s & 0xFF;
         out |= Math.round(a + (b - a) * t) << s;
      }

      return out;
   }

   public static int scale(int rgb, float f) {
      int out = 0;

      for (int s = 0; s <= 16; s += 8) {
         out |= Math.max(0, Math.min(255, Math.round((rgb >> s & 0xFF) * f))) << s;
      }

      return out;
   }

   public static int hsb(float h, float s, float v) {
      return Color.HSBtoRGB(h, Anim.clamp01(s), Anim.clamp01(v)) & 16777215;
   }

   public static float[] toHsb(int rgb) {
      return Color.RGBtoHSB(rgb >> 16 & 0xFF, rgb >> 8 & 0xFF, rgb & 0xFF, null);
   }

   public static int rainbow(float offset, float speed) {
      return hsb(time() * speed * 0.1F + offset, 0.8F, 1.0F);
   }

   public static int palette(float phase, int... c) {
      float p = (phase - (float)Math.floor(phase)) * c.length;
      int i = (int)p % c.length;
      return lerp(c[i], c[(i + 1) % c.length], p - (int)p);
   }
}
