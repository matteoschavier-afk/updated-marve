package dev.marve.visuals.modules;

import dev.marve.visuals.api.*;
import dev.marve.visuals.core.*;
import dev.marve.visuals.core.Module;
import dev.marve.visuals.util.*;

public class ClockModule extends HudModule {

   public ClockModule(Marve ctx) {
      super(ctx, "Clock", "Echte Uhrzeit.", 0.99, 0.075);
   }

   private String label() {
      return java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"));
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
