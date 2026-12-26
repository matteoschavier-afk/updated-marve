package dev.marve.visuals.modules;

import dev.marve.visuals.api.PlayerView;
import dev.marve.visuals.api.TickCtx;
import dev.marve.visuals.core.Category;
import dev.marve.visuals.core.Marve;
import dev.marve.visuals.core.Module;
import dev.marve.visuals.core.Setting;
import java.util.concurrent.ThreadLocalRandom;

public class AmbienceModule extends Module {
   private final Setting.Mode style = this.mode("Style", "Fireflies", new String[]{"Fireflies", "Snow", "Stars"});
   private final Setting.Color color = this.color("Color", 10980346);
   private final Setting.Num amount = this.num("Amount", 3.0, 1.0, 12.0, 1.0);
   private final Setting.Num size = this.num("Size", 1.0, 0.3, 3.0, 0.1);

   public AmbienceModule(Marve ctx) {
      super(ctx, "Ambience", "Schwebende Partikel rund um dich.", Category.WORLD, "Atmosphere");
      this.color.vis = () -> !this.style.is("Snow");
   }

   @Override
   public void onTick(TickCtx t) {
      PlayerView p = t.self();
      if (p != null) {
         ThreadLocalRandom r = ThreadLocalRandom.current();
         boolean snow = this.style.is("Snow");
         boolean star = this.style.is("Stars");

         for (int i = 0; i < this.amount.i(); i++) {
            this.ctx
               .fx
               .add(
                  p.x() + r.nextDouble(-12.0, 12.0),
                  p.y() + r.nextDouble(snow ? 3.0 : 0.0, 8.0),
                  p.z() + r.nextDouble(-12.0, 12.0),
                  r.nextDouble(-0.015, 0.015),
                  snow ? -0.06 : r.nextDouble(-0.008, 0.015),
                  r.nextDouble(-0.015, 0.015),
                  snow ? 16777215 : (Integer)this.color.get(),
                  (star ? 0.13F : 0.06F) * this.size.f(),
                  60,
                  0.0F,
                  1.0F,
                  star
               );
         }
      }
   }
}
