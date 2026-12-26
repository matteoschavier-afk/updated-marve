package dev.marve.visuals.modules;

import dev.marve.visuals.api.Frame;
import dev.marve.visuals.api.PlayerView;
import dev.marve.visuals.core.Marve;

public class ShieldModule extends FxModule {
   public ShieldModule(Marve ctx) {
      super(ctx, "Shield", 3718648);
   }

   @Override
   protected void draw(Frame f, float t) {
      PlayerView p = self(f);
      if (p != null && f.thirdPerson()) {
         float x = (float)(p.x() - f.camX());
         float y = (float)(p.y() - f.camY()) + p.height() / 2.0F;
         float z = (float)(p.z() - f.camZ());
         float rad = 1.15F * this.size.f();

         for (int ring = 1; ring < 8; ring++) {
            double lat = ring * Math.PI / 8.0 - (Math.PI / 2);
            float ry = (float)Math.sin(lat) * rad;
            float rr = (float)Math.cos(lat) * rad;
            float pulse = 0.2F + 0.5F * (float)Math.pow(0.5 + 0.5 * Math.sin(t * 3.0F - ring * 0.8), 3.0);

            for (int i = 0; i < 24; i++) {
               double a = i * Math.PI / 12.0 + t * 0.5;
               double b = a + (Math.PI / 12);
               this.line(
                  x + rr * (float)Math.cos(a),
                  y + ry,
                  z + rr * (float)Math.sin(a),
                  x + rr * (float)Math.cos(b),
                  y + ry,
                  z + rr * (float)Math.sin(b),
                  0.025F,
                  this.tint(ring * 0.1F, pulse),
                  this.tint(ring * 0.1F, pulse)
               );
            }
         }
      }
   }
}
