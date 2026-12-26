package dev.marve.visuals.core;

import dev.marve.visuals.api.Canvas;
import dev.marve.visuals.util.Colors;
import dev.marve.visuals.util.Gfx;

public abstract class HudModule extends Module {
   public final Setting.Num posX;
   public final Setting.Num posY;
   public final Setting.Bool background;

   protected HudModule(Marve ctx, String name, String desc, double x, double y) {
      super(ctx, name, desc, Category.HUD, "Overlay");
      this.posX = this.add(new Setting.Num("X", x, 0.0, 1.0, 0.0));
      this.posX.hidden = true;
      this.posY = this.add(new Setting.Num("Y", y, 0.0, 1.0, 0.0));
      this.posY.hidden = true;
      this.background = this.bool("Background", true);
   }

   public abstract int width();

   public abstract int height();

   protected abstract void draw(Canvas var1, int var2, int var3);

   public int px(int sw) {
      return Math.round((float)((Double)this.posX.get() * Math.max(0, sw - this.width())));
   }

   public int py(int sh) {
      return Math.round((float)((Double)this.posY.get() * Math.max(0, sh - this.height())));
   }

   public void moveTo(int x, int y, int sw, int sh) {
      this.posX.setRaw((double)x / Math.max(1, sw - this.width()));
      this.posY.setRaw((double)y / Math.max(1, sh - this.height()));
   }

   @Override
   public void onHud(Canvas c) {
      this.draw(c, this.px(c.width()), this.py(c.height()));
   }

   protected void panel(Canvas c, int x, int y, int w, int h) {
      if ((Boolean)this.background.get()) {
         Gfx.roundRect(c, x, y, w, h, this.ctx.theme.radius(), Colors.a(723728, this.ctx.theme.panelAlpha()));
         c.fill(x, y + 2, x + 2, y + h - 2, Colors.a(this.ctx.theme.accent(), 1.0F));
      }
   }
}
