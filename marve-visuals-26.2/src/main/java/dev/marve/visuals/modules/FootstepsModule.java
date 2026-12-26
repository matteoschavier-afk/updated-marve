package dev.marve.visuals.modules;

import dev.marve.visuals.api.Frame;
import dev.marve.visuals.api.PlayerView;
import dev.marve.visuals.api.TickCtx;
import dev.marve.visuals.core.Marve;
import dev.marve.visuals.util.Clock;
import java.util.ArrayDeque;

public class FootstepsModule extends FxModule {
   private final ArrayDeque<double[]> steps = new ArrayDeque<>();
   private double lastY;
   private boolean left;

   public FootstepsModule(Marve ctx) {
      super(ctx, "Footsteps", 10980346);
   }

   @Override
   public void onTick(TickCtx t) {
      PlayerView p = t.self();
      if (p == null) {
         this.steps.clear();
      } else {
         boolean level = Math.abs(p.y() - this.lastY) < 0.001;
         this.lastY = p.y();
         double[] prev = this.steps.peekLast();
         double dx = prev == null ? 1.0 : p.x() - prev[0];
         double dz = prev == null ? 0.0 : p.z() - prev[1];
         if (level && !(dx * dx + dz * dz < 0.5)) {
            double len = Math.max(1.0E-4, Math.hypot(dx, dz));
            double side = (this.left = !this.left) ? 0.16 : -0.16;
            this.steps.add(new double[]{p.x(), p.z(), p.y(), Clock.nanos() / 1.0E9, -dz / len * side, dx / len * side});
         }
      }
   }

   @Override
   public void onDisable() {
      this.steps.clear();
   }

   @Override
   protected void draw(Frame f, float t) {
      double now = Clock.nanos() / 1.0E9;
      this.steps.removeIf(sx -> now - sx[3] > 4.0);

      for (double[] s : this.steps) {
         float x = (float)(s[0] + s[4] - f.camX());
         float y = (float)(s[2] - f.camY()) + 0.02F;
         float z = (float)(s[1] + s[5] - f.camZ());
         float r = 0.14F * this.size.f();
         float al = (float)(1.0 - (now - s[3]) / 4.0);

         for (int j = 0; j < 8; j++) {
            double a = j * Math.PI / 4.0;
            double b = a + (Math.PI / 4);
            this.mesh
               .tri(
                  x,
                  y,
                  z,
                  this.tint(0.0F, al),
                  x + r * (float)Math.cos(a),
                  y,
                  z + r * (float)Math.sin(a),
                  this.tint(0.0F, 0.0F),
                  x + r * (float)Math.cos(b),
                  y,
                  z + r * (float)Math.sin(b),
                  this.tint(0.0F, 0.0F)
               );
         }
      }
   }
}
