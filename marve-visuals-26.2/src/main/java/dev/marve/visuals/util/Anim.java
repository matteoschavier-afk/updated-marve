package dev.marve.visuals.util;

public final class Anim {
   private Anim() {
   }

   public static float clamp01(float v) {
      return v < 0.0F ? 0.0F : (v > 1.0F ? 1.0F : v);
   }

   public static float outCubic(float t) {
      float u = 1.0F - clamp01(t);
      return 1.0F - u * u * u;
   }

   public static float outBack(float t) {
      float u = clamp01(t) - 1.0F;
      return 1.0F + 2.70158F * u * u * u + 1.70158F * u * u;
   }

   public static final class Smooth {
      private float v;
      private long last;

      public float to(float target, float speed) {
         long now = Clock.nanos();
         float dt = this.last == 0L ? 0.0F : Math.min((float)(now - this.last) / 1.0E9F, 0.1F);
         this.last = now;
         this.v = this.v + (target - this.v) * (1.0F - (float)Math.exp(-speed * dt));
         if (Math.abs(target - this.v) < 0.001F) {
            this.v = target;
         }

         return this.v;
      }

      public float get() {
         return this.v;
      }

      public void snap(float x) {
         this.v = x;
         this.last = Clock.nanos();
      }
   }
}
