package dev.marve.visuals.modules;

import dev.marve.visuals.api.Frame;
import dev.marve.visuals.core.Marve;

public class PetalsModule extends FxModule {
   public PetalsModule(Marve ctx) {
      super(ctx, "Petals", 16361684);
   }

   @Override
   protected void draw(Frame f, float t) {
      for (int i = 0; i < 90; i++) {
         float x = wrap(hash(i, 1) * 24.0F + Math.sin(t * 0.8 + i) * 0.8, f.camX(), 24.0);
         float y = wrap(hash(i, 2) * 14.0F - t * (0.5 + hash(i, 4) * 0.5), f.camY(), 14.0);
         float z = wrap(hash(i, 3) * 24.0F + t * 0.3, f.camZ(), 24.0);
         float s = 0.09F * this.size.f();
         float a = t * 2.0F + i;
         float c = (float)Math.cos(a) * s;
         float d = (float)Math.sin(a) * s;
         int col = this.tint(i * 0.01F, 0.85F);
         this.mesh
            .quad(x - c, y, z - d, col, x - d * 0.6F, y + s * 0.5F, z + c * 0.6F, col, x + c, y, z + d, col, x + d * 0.6F, y - s * 0.5F, z - c * 0.6F, col);
      }
   }
}
