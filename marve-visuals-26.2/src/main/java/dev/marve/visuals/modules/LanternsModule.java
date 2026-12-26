package dev.marve.visuals.modules;

import dev.marve.visuals.api.Frame;
import dev.marve.visuals.core.Marve;
import dev.marve.visuals.util.Colors;

public class LanternsModule extends FxModule {
   public LanternsModule(Marve ctx) {
      super(ctx, "Lanterns", 16486972);
   }

   @Override
   protected void draw(Frame f, float t) {
      for (int i = 0; i < 28; i++) {
         float x = wrap(hash(i, 1) * 80.0F + Math.sin(t * 0.3 + i), f.camX(), 80.0);
         float z = wrap(hash(i, 3) * 80.0F, f.camZ(), 80.0);
         float rise = (hash(i, 2) + t * 0.012F) % 1.0F;
         float y = 4.0F + rise * 34.0F;
         float s = this.size.f();
         float fade = (float)Math.sin(Math.PI * rise);
         float flicker = 0.85F + 0.15F * (float)Math.sin(t * 9.0F + i);
         this.glow(x, y, z, 1.6F * s, this.tint(i * 0.03F, 0.3F * fade * flicker));
         this.glow(x, y, z, 0.45F * s, Colors.a(16771504, fade * flicker));
      }
   }
}
