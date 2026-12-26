package dev.marve.visuals.util;

public final class Cam {
   private Cam() {
   }

   public static float[] right(float yaw) {
      double y = Math.toRadians(yaw);
      return new float[]{(float)(-Math.cos(y)), 0.0F, (float)(-Math.sin(y))};
   }

   public static float[] up(float yaw, float pitch) {
      double y = Math.toRadians(yaw);
      double p = Math.toRadians(pitch);
      return new float[]{(float)(-Math.sin(y) * Math.sin(p)), (float)Math.cos(p), (float)(Math.cos(y) * Math.sin(p))};
   }
}
