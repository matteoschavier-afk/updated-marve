package dev.marve.visuals.util;

import dev.marve.visuals.api.Scene3D;
import java.util.Arrays;

public final class Mesh {
   private float[] xyz = new float[2304];
   private int[] col = new int[768];
   private int n;

   private void v(float x, float y, float z, int c) {
      if (this.n == this.col.length) {
         this.col = Arrays.copyOf(this.col, this.n * 2);
         this.xyz = Arrays.copyOf(this.xyz, this.n * 6);
      }

      this.xyz[this.n * 3] = x;
      this.xyz[this.n * 3 + 1] = y;
      this.xyz[this.n * 3 + 2] = z;
      this.col[this.n++] = c;
   }

   public void tri(float ax, float ay, float az, int ac, float bx, float by, float bz, int bc, float cx, float cy, float cz, int cc) {
      this.v(ax, ay, az, ac);
      this.v(bx, by, bz, bc);
      this.v(cx, cy, cz, cc);
   }

   public void quad(
      float ax, float ay, float az, int ac, float bx, float by, float bz, int bc, float cx, float cy, float cz, int cc, float dx, float dy, float dz, int dc
   ) {
      this.tri(ax, ay, az, ac, bx, by, bz, bc, cx, cy, cz, cc);
      this.tri(ax, ay, az, ac, cx, cy, cz, cc, dx, dy, dz, dc);
   }

   public void flush(Scene3D s, boolean additive) {
      if (this.n > 0) {
         s.triangles(this.xyz, this.col, this.n, additive);
      }

      this.n = 0;
   }
}
