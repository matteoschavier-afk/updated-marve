package dev.marve.visuals.modules;

import dev.marve.visuals.api.*;
import dev.marve.visuals.core.*;
import dev.marve.visuals.core.Module;
import dev.marve.visuals.util.*;

public class ShootingStarsModule extends Module {
   private final Setting.Color color = this.color("Color", 0xBFDBFE);
   private final Setting.Num amount = this.num("Amount", 6, 1, 20, 1);
   private final Mesh mesh = new Mesh();

   public ShootingStarsModule(Marve ctx) {
      super(ctx, "Shooting Stars", "Sternschnuppen am Himmel.", Category.SKY, "Sky");
   }

   private static float rnd(int i, int salt) {
      double v = Math.sin(i * 127.1 + salt * 311.7) * 43758.5453;
      return (float) (v - Math.floor(v));
   }

   @Override
   public void onWorld(Scene3D s, Frame f) {
      int n = (int) Math.round(this.amount.get());
      for (int i = 0; i < n; i++) {
         float cycle = Colors.time() * (0.25F + rnd(i, 1) * 0.2F) + rnd(i, 2);
         int run = (int) Math.floor(cycle) * 31 + i;
         float t = cycle - (float) Math.floor(cycle);
         float ang = rnd(run, 3) * 6.2831F;
         float dx = (float) Math.cos(ang + 1.7F), dz = (float) Math.sin(ang + 1.7F);
         float x = (float) Math.cos(ang) * 60.0F + dx * t * 45.0F;
         float z = (float) Math.sin(ang) * 60.0F + dz * t * 45.0F;
         float y = 35.0F + rnd(run, 4) * 25.0F - t * 14.0F;
         float fade = (float) Math.sin(t * Math.PI);
         int head = Colors.a(this.color.get(), fade);
         int tail = Colors.a(this.color.get(), 0.0F);
         this.mesh.tri(x, y + 0.3F, z, head, x, y - 0.3F, z, head, x - dx * 9.0F, y + 2.8F, z - dz * 9.0F, tail);
      }
      this.mesh.flush(s, true);
   }
}
