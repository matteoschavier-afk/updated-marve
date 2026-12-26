package dev.marve.visuals.modules;

import dev.marve.visuals.api.Frame;
import dev.marve.visuals.core.Marve;

public class BlockOverlayModule extends FxModule {
   private static final int[][] FACES = new int[][]{{0, 1, 3, 2}, {4, 5, 7, 6}, {0, 1, 5, 4}, {2, 3, 7, 6}, {0, 2, 6, 4}, {1, 3, 7, 5}};

   public BlockOverlayModule(Marve ctx) {
      super(ctx, "Block Overlay", 9133302);
   }

   @Override
   protected void draw(Frame f, float t) {
      int[] b = this.ctx.platform.targetBlock();
      if (b != null) {
         float[][] v = new float[8][];

         for (int i = 0; i < 8; i++) {
            v[i] = new float[]{
               (float)(b[0] - f.camX()) + ((i & 1) == 0 ? -0.003F : 1.003F),
               (float)(b[1] - f.camY()) + ((i & 2) == 0 ? -0.003F : 1.003F),
               (float)(b[2] - f.camZ()) + ((i & 4) == 0 ? -0.003F : 1.003F)
            };
         }

         float pulse = 0.12F + 0.08F * (float)Math.sin(t * 4.0F);

         for (int[] q : FACES) {
            int c = this.tint(q[0] * 0.05F, pulse);
            this.mesh
               .quad(
                  v[q[0]][0],
                  v[q[0]][1],
                  v[q[0]][2],
                  c,
                  v[q[1]][0],
                  v[q[1]][1],
                  v[q[1]][2],
                  c,
                  v[q[2]][0],
                  v[q[2]][1],
                  v[q[2]][2],
                  c,
                  v[q[3]][0],
                  v[q[3]][1],
                  v[q[3]][2],
                  c
               );
         }

         for (int i = 0; i < 8; i++) {
            for (int bit = 1; bit <= 4; bit <<= 1) {
               if ((i & bit) == 0) {
                  float[] a = v[i];
                  float[] e = v[i | bit];
                  this.line(a[0], a[1], a[2], e[0], e[1], e[2], 0.025F * this.size.f(), this.tint(i * 0.05F, 1.0F), this.tint(i * 0.05F + 0.1F, 1.0F));
               }
            }
         }
      }
   }
}
