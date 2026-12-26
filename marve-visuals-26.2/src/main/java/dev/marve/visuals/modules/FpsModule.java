package dev.marve.visuals.modules;

import dev.marve.visuals.api.Canvas;
import dev.marve.visuals.core.HudModule;
import dev.marve.visuals.core.Marve;
import dev.marve.visuals.util.Colors;
import dev.marve.visuals.util.Gfx;

public class FpsModule extends HudModule {
   public FpsModule(Marve ctx) {
      super(ctx, "FPS Counter", "Zeigt die aktuelle Framerate.", 0.01, 0.02);
      this.defaultOn();
   }

   private String num() {
      return String.valueOf(this.ctx.platform.fps());
   }

   @Override
   public int width() {
      return this.ctx.platform.textWidth(this.num() + " FPS", 0) + 12;
   }

   @Override
   public int height() {
      return 16;
   }

   @Override
   protected void draw(Canvas c, int x, int y) {
      this.panel(c, x, y, this.width(), this.height());
      String n = this.num();
      Gfx.text(c, n, x + 7, y + 4, Colors.a(this.ctx.theme.accent(), 1.0F));
      Gfx.text(c, " FPS", x + 7 + c.textWidth(n), y + 4, Colors.a(13223386, 1.0F));
   }
}
