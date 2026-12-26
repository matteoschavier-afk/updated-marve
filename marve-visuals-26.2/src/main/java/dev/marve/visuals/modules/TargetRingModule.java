package dev.marve.visuals.modules;

import dev.marve.visuals.api.Frame;
import dev.marve.visuals.api.PlayerView;
import dev.marve.visuals.api.Scene3D;
import dev.marve.visuals.core.Category;
import dev.marve.visuals.core.Marve;
import dev.marve.visuals.core.Setting;
import dev.marve.visuals.util.Clock;
import dev.marve.visuals.util.Colors;

public class TargetRingModule extends RingModule {
   private final Setting.Num radius = this.num("Radius", 0.7, 0.3, 1.5, 0.05);
   private final Setting.Num hold = this.num("Duration (s)", 3.0, 1.0, 10.0, 0.5);
   private double x;
   private double y;
   private double z;
   private float h;
   private long hitAt;
   private boolean has;

   public TargetRingModule(Marve ctx) {
      super(ctx, "Target Ring", "Auf- und abfahrender Ring am zuletzt getroffenen Ziel.", Category.COSMETICS, "Effects", 15485081);
   }

   public void hit(double nx, double ny, double nz, float height) {
      this.x = nx;
      this.y = ny;
      this.z = nz;
      this.h = height;
      this.hitAt = Clock.nanos();
      this.has = true;
   }

   @Override
   public void onDisable() {
      this.has = false;
   }

   @Override
   public void onWorld(Scene3D s, Frame f) {
      if (this.has && !((float)(Clock.nanos() - this.hitAt) / 1.0E9F > this.hold.f())) {
         for (PlayerView p : f.players()) {
            double dx = p.x() - this.x;
            double dy = p.y() - this.y;
            double dz = p.z() - this.z;
            if (!p.self() && dx * dx + dy * dy + dz * dz < 2.25) {
               this.x = p.x();
               this.y = p.y();
               this.z = p.z();
               break;
            }
         }

         float wave = 0.5F + 0.5F * (float)Math.sin(Colors.time() * 4.0F);
         float rx = (float)(this.x - f.camX());
         float ry = (float)(this.y - f.camY()) + this.h * wave;
         float rz = (float)(this.z - f.camZ());

         for (int i = 0; i < 4; i++) {
            this.ring(rx, ry - i * 0.05F * (float)Math.cos(Colors.time() * 4.0F), rz, this.radius.f(), 0.12F, 0.9F - i * 0.22F);
         }

         this.mesh.flush(s, true);
      }
   }
}
