package dev.marve.visuals.modules;

import dev.marve.visuals.api.Frame;
import dev.marve.visuals.api.PlayerView;
import dev.marve.visuals.api.Scene3D;
import dev.marve.visuals.core.Category;
import dev.marve.visuals.core.Marve;
import dev.marve.visuals.core.Setting;
import dev.marve.visuals.util.Colors;

public class HaloModule extends RingModule {
   private final Setting.Num radius = this.num("Radius", 0.35, 0.2, 0.8, 0.01);
   private final Setting.Num lift = this.num("Height", 0.25, 0.0, 0.8, 0.01);

   public HaloModule(Marve ctx) {
      super(ctx, "Halo", "Schwebender Lichtring über dem Kopf (Third Person).", Category.COSMETICS, "Cosmetics", 16639626);
   }

   @Override
   public void onWorld(Scene3D s, Frame f) {
      if (f.thirdPerson()) {
         for (PlayerView p : f.players()) {
            if (p.self() && !p.hidden()) {
               float y = (float)(p.y() - f.camY()) + p.height() + this.lift.f() + (float)Math.sin(Colors.time() * 2.0F) * 0.04F;
               float x = (float)(p.x() - f.camX());
               float z = (float)(p.z() - f.camZ());
               this.ring(x, y, z, this.radius.f(), 0.08F, 1.0F);
               this.ring(x, y, z, this.radius.f() * 1.35F, this.radius.f() * 0.4F, 0.35F);
            }
         }

         this.mesh.flush(s, true);
      }
   }
}
