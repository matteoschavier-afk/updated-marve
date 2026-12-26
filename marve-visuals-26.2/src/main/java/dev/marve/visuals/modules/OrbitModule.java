package dev.marve.visuals.modules;

import dev.marve.visuals.api.*;
import dev.marve.visuals.core.*;
import dev.marve.visuals.core.Module;
import dev.marve.visuals.util.*;

public class OrbitModule extends Module {
   private final Setting.Color color = this.color("Color", 0x22D3EE);
   private final Setting.Num count = this.num("Orbs", 4, 1, 10, 1);
   private final Setting.Num radius = this.num("Radius", 0.9, 0.4, 2.0, 0.05);
   private final Setting.Num speed = this.num("Speed", 1.0, 0.2, 4.0, 0.1);
   private final Mesh mesh = new Mesh();

   public OrbitModule(Marve ctx) {
      super(ctx, "Orbit Orbs", "Lichtkugeln, die um dich kreisen.", Category.COSMETICS, "Cosmetics");
   }

   private void orb(float x, float y, float z, float r, int c) {
      float[][] v = {{r, 0, 0}, {0, 0, r}, {-r, 0, 0}, {0, 0, -r}};
      for (int i = 0; i < 4; i++) {
         float[] a = v[i], b = v[(i + 1) % 4];
         for (int up = -1; up <= 1; up += 2) {
            this.mesh.tri(x, y + up * r, z, c, x + a[0], y, z + a[2], c, x + b[0], y, z + b[2], c);
         }
      }
   }

   @Override
   public void onWorld(Scene3D s, Frame f) {
      if (!f.thirdPerson()) return;
      for (PlayerView p : f.players()) {
         if (!p.self() || p.hidden()) continue;
         int n = (int) Math.round(this.count.get());
         for (int i = 0; i < n; i++) {
            for (int t = 0; t < 10; t++) {
               float time = Colors.time() * this.speed.f() * 2.0F - t * 0.09F;
               float a = time + i * 6.2831F / n;
               float x = (float) (p.x() - f.camX()) + (float) Math.cos(a) * this.radius.f();
               float z = (float) (p.z() - f.camZ()) + (float) Math.sin(a) * this.radius.f();
               float y = (float) (p.y() - f.camY()) + p.height() * 0.5F + (float) Math.sin(a * 2.0F + i) * 0.35F;
               this.orb(x, y, z, 0.07F * (1.0F - t / 11.0F), Colors.a(this.color.get(), 0.85F * (1.0F - t / 10.0F)));
            }
         }
      }
      this.mesh.flush(s, true);
   }
}
