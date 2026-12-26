package dev.marve.visuals.modules;

import dev.marve.visuals.api.Canvas;
import dev.marve.visuals.core.Category;
import dev.marve.visuals.core.Marve;
import dev.marve.visuals.core.Module;
import dev.marve.visuals.core.Setting;
import dev.marve.visuals.util.Colors;
import java.util.ArrayList;
import java.util.List;

public class CrosshairModule extends Module {
   private final Setting.Mode style = this.mode("Style", "Cross", new String[]{"Cross", "Dot", "Ring", "Square"});
   private final Setting.Color color = this.color("Color", 10980346);
   private final Setting.Bool rainbow = this.bool("Rainbow", false);
   private final Setting.Bool outline = this.bool("Outline", true);
   private final Setting.Num size = this.num("Size", 5.0, 1.0, 15.0, 1.0);
   private final Setting.Num gap = this.num("Gap", 2.0, 0.0, 10.0, 1.0);
   private final Setting.Num thickness = this.num("Thickness", 1.0, 1.0, 4.0, 1.0);

   public CrosshairModule(Marve ctx) {
      super(ctx, "Crosshair", "Eigenes Fadenkreuz (ersetzt das Vanilla-Fadenkreuz).", Category.HUD, "Crosshair");
      this.color.vis = () -> !(Boolean)this.rainbow.get();
      this.gap.vis = () -> this.style.is("Cross");
   }

   @Override
   public void onHud(Canvas c) {
      int cx = c.width() / 2;
      int cy = c.height() / 2;
      int s = this.size.i();
      int g = this.gap.i();
      int t = this.thickness.i();
      int h = t / 2;
      int col = 0xFF000000 | (this.rainbow.get() ? Colors.rainbow(0.0F, 1.0F) : (Integer)this.color.get());
      List<int[]> r = new ArrayList<>();
      String var10 = (String)this.style.get();
      switch (var10) {
         case "Dot":
            r.add(new int[]{cx - t, cy - t, cx + t, cy + t});
            break;
         case "Ring":
            for (int i = 0; i < 32; i++) {
               double a = i * Math.PI / 16.0;
               int px = cx + (int)Math.round(Math.cos(a) * s);
               int py = cy + (int)Math.round(Math.sin(a) * s);
               r.add(new int[]{px - h, py - h, px - h + t, py - h + t});
            }
            break;
         case "Square":
            r.add(new int[]{cx - s, cy - s, cx + s + 1, cy - s + t});
            r.add(new int[]{cx - s, cy + s + 1 - t, cx + s + 1, cy + s + 1});
            r.add(new int[]{cx - s, cy - s, cx - s + t, cy + s + 1});
            r.add(new int[]{cx + s + 1 - t, cy - s, cx + s + 1, cy + s + 1});
            break;
         default:
            r.add(new int[]{cx - h, cy - g - s, cx - h + t, cy - g});
            r.add(new int[]{cx - h, cy + g, cx - h + t, cy + g + s});
            r.add(new int[]{cx - g - s, cy - h, cx - g, cy - h + t});
            r.add(new int[]{cx + g, cy - h, cx + g + s, cy - h + t});
      }

      if ((Boolean)this.outline.get()) {
         for (int[] q : r) {
            c.fill(q[0] - 1, q[1] - 1, q[2] + 1, q[3] + 1, -16777216);
         }
      }

      for (int[] q : r) {
         c.fill(q[0], q[1], q[2], q[3], col);
      }
   }
}
