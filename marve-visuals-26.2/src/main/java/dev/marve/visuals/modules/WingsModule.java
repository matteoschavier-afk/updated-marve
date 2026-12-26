package dev.marve.visuals.modules;

import dev.marve.visuals.api.*;
import dev.marve.visuals.core.*;
import dev.marve.visuals.core.Module;
import dev.marve.visuals.util.*;

public class WingsModule extends Module {
   private final Setting.Color color = this.color("Color", 0xA855F7);
   private final Setting.Bool rainbow = this.bool("Rainbow", false);
   private final Setting.Num size = this.num("Size", 1.0, 0.5, 2.0, 0.05);
   private final Setting.Num speed = this.num("Flap Speed", 1.0, 0.2, 3.0, 0.1);
   private final Mesh mesh = new Mesh();

   public WingsModule(Marve ctx) {
      super(ctx, "Wings", "Leuchtende Flügel (Third Person).", Category.COSMETICS, "Cosmetics");
   }

   @Override
   public void onWorld(Scene3D s, Frame f) {
      if (!f.thirdPerson()) return;
      for (PlayerView p : f.players()) {
         if (!p.self() || p.hidden()) continue;
         double yaw = Math.toRadians(f.yaw());
         float fx = (float) -Math.sin(yaw), fz = (float) Math.cos(yaw);
         float rx = -fz, rz = fx;
         float x = (float) (p.x() - f.camX()) - fx * 0.22F;
         float y = (float) (p.y() - f.camY()) + p.height() * 0.68F;
         float z = (float) (p.z() - f.camZ()) - fz * 0.22F;
         float open = 0.55F + 0.35F * (float) Math.sin(Colors.time() * 3.0F * this.speed.f());
         float k = this.size.f();
         for (int side = -1; side <= 1; side += 2) {
            float ox = (float) (rx * side * Math.cos(open) - fx * Math.sin(open));
            float oz = (float) (rz * side * Math.cos(open) - fz * Math.sin(open));
            for (int i = 0; i < 7; i++) {
               float a = i / 6.0F, b = (i + 1) / 6.0F;
               int rgb = this.rainbow.get() ? Colors.rainbow(a * 0.5F, 2.0F) : Colors.lerp(this.color.get(), 0xFFFFFF, a * 0.45F);
               float len = k * (1.25F - a * 0.65F);
               float len2 = k * (1.25F - b * 0.65F) * 0.82F;
               float h1 = k * (0.65F - a * 1.35F), h2 = k * (0.65F - b * 1.35F);
               this.mesh.tri(x, y, z, Colors.a(rgb, 0.75F),
                  x + ox * len, y + h1, z + oz * len, Colors.a(rgb, 0.05F),
                  x + ox * len2 * 0.7F, y + h2 * 0.8F, z + oz * len2 * 0.7F, Colors.a(rgb, 0.35F));
            }
         }
      }
      this.mesh.flush(s, true);
   }
}
