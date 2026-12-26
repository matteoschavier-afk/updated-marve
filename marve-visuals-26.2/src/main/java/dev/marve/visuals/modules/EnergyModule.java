package dev.marve.visuals.modules;

import dev.marve.visuals.api.Frame;
import dev.marve.visuals.api.PlayerView;
import dev.marve.visuals.core.Marve;

public class EnergyModule extends FxModule {
   public EnergyModule(Marve ctx) {
      super(ctx, "Energy", 2282478);
   }

   @Override
   protected void draw(Frame f, float t) {
      PlayerView p = self(f);
      if (p != null && f.thirdPerson()) {
         for (int i = 0; i < 18; i++) {
            float k = (hash(i, 1) + t * (0.5F + hash(i, 2) * 0.5F)) % 1.0F;
            float a = hash(i, 3) * 6.283F;
            float rad = 0.45F + hash(i, 4) * 0.4F;
            float x = (float)(p.x() - f.camX()) + (float)Math.cos(a) * rad;
            float z = (float)(p.z() - f.camZ()) + (float)Math.sin(a) * rad;
            float y = (float)(p.y() - f.camY()) + k * 2.4F;
            this.line(x, y, z, x, y + 0.5F * this.size.f(), z, 0.04F, this.tint(i * 0.05F, 0.0F), this.tint(i * 0.05F, (float)Math.sin(Math.PI * k)));
         }
      }
   }
}
