package dev.marve.visuals.modules;

import dev.marve.visuals.api.*;
import dev.marve.visuals.core.*;
import dev.marve.visuals.core.Module;
import dev.marve.visuals.util.*;

public class CoordsModule extends HudModule {
   private String pos = "XYZ -";

   public CoordsModule(Marve ctx) {
      super(ctx, "Coordinates", "Deine Position.", 0.01, 0.98);
   }

   private String label() {
      return this.pos;
   }

   @Override
   public void onTick(TickCtx t) {
      PlayerView p = t.self();
      if (p != null) {
         this.pos = "XYZ " + (int) Math.floor(p.x()) + " " + (int) Math.floor(p.y()) + " " + (int) Math.floor(p.z());
      }
   }

   @Override
   public int width() {
      return this.ctx.platform.textWidth(this.label(), 0) + 14;
   }

   @Override
   public int height() {
      return 16;
   }

   @Override
   protected void draw(Canvas c, int x, int y) {
      this.panel(c, x, y, this.width(), this.height());
      Gfx.text(c, this.label(), x + 7, y + 4, Colors.a(this.ctx.theme.accent(), 1.0F));
   }
}
