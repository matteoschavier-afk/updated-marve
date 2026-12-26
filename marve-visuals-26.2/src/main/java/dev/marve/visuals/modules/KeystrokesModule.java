package dev.marve.visuals.modules;

import dev.marve.visuals.api.Canvas;
import dev.marve.visuals.api.Input;
import dev.marve.visuals.core.HudModule;
import dev.marve.visuals.core.Marve;
import dev.marve.visuals.core.Setting;
import dev.marve.visuals.util.Anim;
import dev.marve.visuals.util.Colors;
import dev.marve.visuals.util.Gfx;

public class KeystrokesModule extends HudModule {
   private final Setting.Bool mouse = this.bool("Mouse Buttons", true);
   private final Setting.Bool space = this.bool("Spacebar", true);
   private final Anim.Smooth[] a = new Anim.Smooth[7];

   public KeystrokesModule(Marve ctx) {
      super(ctx, "Keystrokes", "Zeigt WASD, Maus und Leertaste an.", 0.01, 0.12);
      this.defaultOn();

      for (int i = 0; i < this.a.length; i++) {
         this.a[i] = new Anim.Smooth();
      }
   }

   @Override
   public int width() {
      return 70;
   }

   @Override
   public int height() {
      return 48 + (this.mouse.get() ? 26 : 0) + (this.space.get() ? 16 : 0);
   }

   @Override
   protected void draw(Canvas c, int x, int y) {
      Input in = this.ctx.platform.input();
      CpsModule cps = this.ctx.modules.get(CpsModule.class);
      this.key(c, 0, in.forward(), "W", x + 24, y, 22, 22, null);
      this.key(c, 1, in.left(), "A", x, y + 24, 22, 22, null);
      this.key(c, 2, in.back(), "S", x + 24, y + 24, 22, 22, null);
      this.key(c, 3, in.right(), "D", x + 48, y + 24, 22, 22, null);
      int cy = y + 48;
      if ((Boolean)this.mouse.get()) {
         this.key(c, 4, in.attack(), "LMB", x, cy, 34, 24, cps.left() + " CPS");
         this.key(c, 5, in.use(), "RMB", x + 36, cy, 34, 24, cps.right() + " CPS");
         cy += 26;
      }

      if ((Boolean)this.space.get()) {
         this.key(c, 6, in.jump(), "SPACE", x, cy, 70, 14, null);
      }
   }

   private void key(Canvas c, int i, boolean down, String label, int x, int y, int w, int h, String sub) {
      float t = this.a[i].to(down ? 1.0F : 0.0F, 22.0F);
      int bg = Colors.lerp(723728, this.ctx.theme.accent(), t);
      if ((Boolean)this.background.get()) {
         Gfx.roundRect(c, x, y, w, h, Math.min(this.ctx.theme.radius(), 4), Colors.a(bg, 0.55F + 0.35F * t));
      }

      int tc = 0xFF000000 | Colors.lerp(13223386, 16777215, t);
      if (sub == null) {
         Gfx.text(c, label, x + (w - c.textWidth(label)) / 2, y + (h - 8) / 2, tc);
      } else {
         Gfx.text(c, label, x + (w - c.textWidth(label)) / 2, y + 4, tc);
         Gfx.text(c, sub, x + (w - c.textWidth(sub)) / 2, y + 13, Colors.a(12104908, 0.9F));
      }
   }
}
