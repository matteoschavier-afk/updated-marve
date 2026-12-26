package dev.marve.visuals.modules;

import dev.marve.visuals.api.Frame;
import dev.marve.visuals.core.Marve;

public class AuroraModule extends FxModule {
   public AuroraModule(Marve ctx) {
      super(ctx, "Aurora", 3462041);
   }

   @Override
   protected void draw(Frame f, float t) {
      for (int band = 0; band < 3; band++) {
         float px = 0.0F;
         float pz = 0.0F;
         float py = 0.0F;
         float ph = 0.0F;

         for (int i = 0; i <= 48; i++) {
            double a = i / 48.0 * Math.PI * 1.4 + band * 2.1;
            double rad = 55 + band * 8 + Math.sin(a * 5.0 + t * 0.4) * 5.0;
            float x = (float)(Math.cos(a) * rad);
            float z = (float)(Math.sin(a) * rad);
            float y = 24 + band * 5 + (float)Math.sin(a * 3.0 + t * 0.6 + band) * 4.0F;
            float h = (12.0F + 6.0F * (float)Math.sin(a * 9.0 - t)) * this.size.f();
            if (i > 0) {
               float fade = 0.4F * (float)Math.sin(Math.PI * i / 48.0);
               this.mesh
                  .quad(
                     px,
                     py,
                     pz,
                     this.tint(band * 0.2F + i * 0.01F, fade),
                     x,
                     y,
                     z,
                     this.tint(band * 0.2F + i * 0.01F, fade),
                     x,
                     y + h,
                     z,
                     this.tint(band * 0.2F + 0.3F, 0.0F),
                     px,
                     py + ph,
                     pz,
                     this.tint(band * 0.2F + 0.3F, 0.0F)
                  );
            }

            px = x;
            py = y;
            pz = z;
            ph = h;
         }
      }
   }
}
