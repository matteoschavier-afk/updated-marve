package dev.marve.visuals.modules;

import dev.marve.visuals.api.Frame;
import dev.marve.visuals.api.PlayerView;
import dev.marve.visuals.api.Scene3D;
import dev.marve.visuals.api.TickCtx;
import dev.marve.visuals.core.Category;
import dev.marve.visuals.core.Marve;
import dev.marve.visuals.core.Setting;
import dev.marve.visuals.util.Anim;
import dev.marve.visuals.util.Clock;
import java.util.ArrayList;
import java.util.List;

public class JumpCircleModule extends RingModule {
   private final Setting.Num size = this.num("Size", 1.4, 0.5, 4.0, 0.1);
   private final Setting.Num time = this.num("Duration (s)", 0.8, 0.2, 3.0, 0.1);
   private final List<JumpCircleModule.Circle> circles = new ArrayList<>();
   private PlayerView last;
   private boolean rising;

   public JumpCircleModule(Marve ctx) {
      super(ctx, "Jump Circles", "Leuchtender Kreis beim Absprung.", Category.COSMETICS, "Effects", 9133302);
   }

   @Override
   public void onTick(TickCtx t) {
      PlayerView p = t.self();
      if (p != null && this.last != null) {
         double dy = p.y() - this.last.y();
         if (!this.rising && dy > 0.3 && dy < 1.0) {
            this.circles.add(new JumpCircleModule.Circle(this.last.x(), this.last.y(), this.last.z(), Clock.nanos()));
         }

         this.rising = dy > 0.01;
      }

      this.last = p;
   }

   @Override
   public void onDisable() {
      this.circles.clear();
      this.last = null;
   }

   @Override
   public void onWorld(Scene3D s, Frame f) {
      this.circles.removeIf(cx -> (float)(Clock.nanos() - cx.born) / 1.0E9F > this.time.f());

      for (JumpCircleModule.Circle c : this.circles) {
         float k = (float)(Clock.nanos() - c.born) / 1.0E9F / this.time.f();
         float r = this.size.f() * Anim.outCubic(k);
         this.ring((float)(c.x - f.camX()), (float)(c.y - f.camY()) + 0.03F, (float)(c.z - f.camZ()), r, r * 0.45F, 1.0F - k);
      }

      this.mesh.flush(s, true);
   }

   private record Circle(double x, double y, double z, long born) {
   }
}
