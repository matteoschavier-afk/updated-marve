package dev.marve.visuals.modules;

import dev.marve.visuals.api.Frame;
import dev.marve.visuals.core.Marve;
import dev.marve.visuals.util.Anim;
import dev.marve.visuals.util.Clock;
import java.util.ArrayList;
import java.util.List;

public class KillEffectsModule extends FxModule {
   private final List<double[]> kills = new ArrayList<>();

   public KillEffectsModule(Marve ctx) {
      super(ctx, "Kill Effects", 16020150);
   }

   public void burst(double x, double y, double z) {
      this.kills.add(new double[]{x, y, z, Clock.nanos() / 1.0E9});
   }

   @Override
   public void onDisable() {
      this.kills.clear();
   }

   @Override
   protected void draw(Frame f, float t) {
      double now = Clock.nanos() / 1.0E9;
      this.kills.removeIf(kx -> now - kx[3] > 1.4);

      for (double[] k : this.kills) {
         float age = (float)((now - k[3]) / 1.4);
         float al = 1.0F - age;
         float out = Anim.outCubic(age) * 3.0F * this.size.f();
         float x = (float)(k[0] - f.camX());
         float y = (float)(k[1] - f.camY());
         float z = (float)(k[2] - f.camZ());
         this.line(x, y, z, x, y + 14.0F * Anim.outCubic(age), z, 0.5F * al, this.tint(0.0F, al), this.tint(0.2F, 0.0F));

         for (int i = 0; i < 40; i++) {
            float a = hash(i, 1) * 6.283F;
            float v = hash(i, 2) * 2.0F - 0.6F;
            float len = (float)Math.sqrt(1.0F + v * v);
            float dx = (float)Math.cos(a) / len;
            float dy = v / len;
            float dz = (float)Math.sin(a) / len;
            float tail = out * 0.7F;
            this.line(
               x + dx * tail,
               y + 1.0F + dy * tail,
               z + dz * tail,
               x + dx * out,
               y + 1.0F + dy * out,
               z + dz * out,
               0.05F,
               this.tint(i * 0.02F, 0.0F),
               this.tint(i * 0.02F, al)
            );
            this.glow(x + dx * out, y + 1.0F + dy * out, z + dz * out, 0.12F * al, this.tint(i * 0.02F, al));
         }
      }
   }
}
