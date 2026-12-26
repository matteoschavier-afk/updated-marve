package dev.marve.visuals.modules;

import dev.marve.visuals.api.Frame;
import dev.marve.visuals.core.Marve;

public class StardustModule extends FxModule {
   public StardustModule(Marve ctx) {
      super(ctx, "Stardust", 15324671);
   }

   @Override
   protected void draw(Frame f, float t) {
      for (int i = 0; i < 180; i++) {
         float x = wrap(hash(i, 1) * 28.0F, f.camX(), 28.0);
         float y = wrap(hash(i, 2) * 16.0F, f.camY(), 16.0);
         float z = wrap(hash(i, 3) * 28.0F, f.camZ(), 28.0);
         float tw = (float)Math.pow(0.5 + 0.5 * Math.sin(t * (1.5 + hash(i, 4) * 2.0F) + i), 4.0);
         if (tw > 0.05F) {
            this.glow(x, y, z, 0.07F * this.size.f() * (0.5F + tw), this.tint(i * 0.01F, tw));
         }
      }
   }
}
