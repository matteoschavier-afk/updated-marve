package dev.marve.visuals.gui;

import dev.marve.visuals.api.Canvas;
import dev.marve.visuals.core.HudModule;
import dev.marve.visuals.core.Marve;
import dev.marve.visuals.core.Module;
import dev.marve.visuals.util.Colors;
import dev.marve.visuals.util.Gfx;

public final class HudEditor {
   private static final int SNAP = 5;
   private static final int EDGE = 4;
   private final Marve ctx;
   private HudModule drag;
   private int offX;
   private int offY;
   private int sw;
   private int sh;

   public HudEditor(Marve ctx) {
      this.ctx = ctx;
   }

   public void render(Canvas c, int mx, int my) {
      this.sw = c.width();
      this.sh = c.height();
      c.fill(0, 0, this.sw, this.sh, Colors.a(0, 0.45F));
      if (this.drag != null) {
         this.drag.moveTo(snap(mx - this.offX, this.drag.width(), this.sw), snap(my - this.offY, this.drag.height(), this.sh), this.sw, this.sh);
         c.fill(this.sw / 2, 0, this.sw / 2 + 1, this.sh, Colors.a(this.ctx.theme.accent(), 0.35F));
         c.fill(0, this.sh / 2, this.sw, this.sh / 2 + 1, Colors.a(this.ctx.theme.accent(), 0.35F));
      }

      for (Module m : this.ctx.modules.all) {
         if (m instanceof HudModule h && h.isEnabled()) {
            Gfx.outline(c, h.px(this.sw) - 1, h.py(this.sh) - 1, h.width() + 2, h.height() + 2, Colors.a(this.ctx.theme.accent(), h == this.drag ? 1.0F : 0.6F));
         }
      }

      Gfx.centered(c, "Drag elements, press Esc to save", this.sw / 2, this.sh - 40, -1513744);
   }

   private static int snap(int pos, int size, int screen) {
      if (Math.abs(pos - 4) <= 5) {
         return 4;
      } else if (Math.abs(screen - 4 - size - pos) <= 5) {
         return screen - 4 - size;
      } else {
         return Math.abs(pos + size / 2 - screen / 2) <= 5 ? screen / 2 - size / 2 : Math.max(0, Math.min(screen - size, pos));
      }
   }

   public void mouseDown(int mx, int my, int button) {
      if (button == 0) {
         for (Module m : this.ctx.modules.all) {
            if (m instanceof HudModule h && h.isEnabled()) {
               int x = h.px(this.sw);
               int y = h.py(this.sh);
               if (mx >= x && mx < x + h.width() && my >= y && my < y + h.height()) {
                  this.drag = h;
                  this.offX = mx - x;
                  this.offY = my - y;
               }
            }
         }
      }
   }

   public void mouseUp() {
      this.drag = null;
   }

   public void close() {
      this.drag = null;
      this.ctx.config.saveCurrent();
   }
}
