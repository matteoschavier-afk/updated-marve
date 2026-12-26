package dev.marve.visuals.modules;

import dev.marve.visuals.api.Frame;
import dev.marve.visuals.core.Marve;

public class ConstellationModule extends FxModule {
   public ConstellationModule(Marve ctx) {
      super(ctx, "Constellation", 12891645);
   }

   @Override
   protected void draw(Frame f, float t) {
      float[][] p = new float[60][3];

      for (int i = 0; i < p.length; i++) {
         p[i][0] = wrap(hash(i, 1) * 64.0F + Math.sin(t * 0.2 + i), f.camX(), 64.0);
         p[i][1] = 14.0F + hash(i, 2) * 14.0F;
         p[i][2] = wrap(hash(i, 3) * 64.0F + Math.cos(t * 0.2 + i), f.camZ(), 64.0);
         this.glow(p[i][0], p[i][1], p[i][2], 0.22F * this.size.f(), this.tint(i * 0.02F, 1.0F));
      }

      for (int i = 0; i < p.length; i++) {
         for (int j = i + 1; j < p.length; j++) {
            float dx = p[i][0] - p[j][0];
            float dy = p[i][1] - p[j][1];
            float dz = p[i][2] - p[j][2];
            float d = (float)Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (d < 13.0F) {
               this.line(
                  p[i][0],
                  p[i][1],
                  p[i][2],
                  p[j][0],
                  p[j][1],
                  p[j][2],
                  0.05F,
                  this.tint(i * 0.02F, 0.6F * (1.0F - d / 13.0F)),
                  this.tint(j * 0.02F, 0.6F * (1.0F - d / 13.0F))
               );
            }
         }
      }
   }
}
