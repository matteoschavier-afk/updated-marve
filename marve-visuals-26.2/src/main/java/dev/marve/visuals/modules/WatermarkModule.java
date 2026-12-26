package dev.marve.visuals.modules;

import dev.marve.visuals.api.*;
import dev.marve.visuals.core.*;
import dev.marve.visuals.core.Module;
import dev.marve.visuals.util.*;

public class WatermarkModule extends HudModule {

   public WatermarkModule(Marve ctx) {
      super(ctx, "Watermark", "Marve-Logo als Overlay.", 0.99, 0.02);
      this.defaultOn();
   }

   private String label() {
      return "MARVE VISUALS";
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
