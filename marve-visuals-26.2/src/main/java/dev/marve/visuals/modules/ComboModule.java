package dev.marve.visuals.modules;

import dev.marve.visuals.api.*;
import dev.marve.visuals.core.*;
import dev.marve.visuals.core.Module;
import dev.marve.visuals.util.*;

public class ComboModule extends HudModule {
   private int combo;
   private long last;

   public ComboModule(Marve ctx) {
      super(ctx, "Combo Counter", "Zählt Treffer in Folge.", 0.5, 0.62);
   }

   public void hit() {
      long now = System.currentTimeMillis();
      this.combo = now - this.last > 2500L ? 1 : this.combo + 1;
      this.last = now;
   }

   private String label() {
      return (System.currentTimeMillis() - this.last > 2500L ? 0 : this.combo) + " COMBO";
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
