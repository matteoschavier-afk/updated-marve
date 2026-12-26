package dev.marve.visuals.modules;

import dev.marve.visuals.core.Category;
import dev.marve.visuals.core.Marve;
import dev.marve.visuals.core.Module;
import dev.marve.visuals.core.Setting;
import dev.marve.visuals.util.Colors;
import dev.marve.visuals.util.Mesh;

abstract class RingModule extends Module {
   protected final Setting.Color color;
   protected final Setting.Bool rainbow;
   protected final Mesh mesh = new Mesh();

   RingModule(Marve ctx, String name, String desc, Category cat, String sub, int rgb) {
      super(ctx, name, desc, cat, sub);
      this.color = this.color("Color", rgb);
      this.rainbow = this.bool("Rainbow", false);
      this.color.vis = () -> !(Boolean)this.rainbow.get();
   }

   protected void ring(float x, float y, float z, float radius, float width, float alpha) {
      for (int i = 0; i < 40; i++) {
         float a = i / 40.0F;
         float b = (i + 1) / 40.0F;
         float ca = (float)Math.cos(a * Math.PI * 2.0);
         float sa = (float)Math.sin(a * Math.PI * 2.0);
         float cb = (float)Math.cos(b * Math.PI * 2.0);
         float sb = (float)Math.sin(b * Math.PI * 2.0);
         float in = Math.max(0.0F, radius - width);
         this.mesh
            .quad(
               x + ca * in,
               y,
               z + sa * in,
               Colors.a(this.tint(a), 0.0F),
               x + ca * radius,
               y,
               z + sa * radius,
               Colors.a(this.tint(a), alpha),
               x + cb * radius,
               y,
               z + sb * radius,
               Colors.a(this.tint(b), alpha),
               x + cb * in,
               y,
               z + sb * in,
               Colors.a(this.tint(b), 0.0F)
            );
      }
   }

   protected int tint(float offset) {
      return this.rainbow.get() ? Colors.rainbow(offset, 1.0F) : (Integer)this.color.get();
   }
}
