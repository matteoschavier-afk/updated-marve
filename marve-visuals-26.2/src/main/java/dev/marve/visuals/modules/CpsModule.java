package dev.marve.visuals.modules;

import dev.marve.visuals.api.Canvas;
import dev.marve.visuals.core.HudModule;
import dev.marve.visuals.core.Marve;
import dev.marve.visuals.core.Setting;
import dev.marve.visuals.util.Clock;
import dev.marve.visuals.util.Colors;
import dev.marve.visuals.util.Gfx;
import java.util.ArrayDeque;

public class CpsModule extends HudModule {
   private final Setting.Bool showRmb = this.bool("Show RMB", true);
   private final ArrayDeque<Long> l = new ArrayDeque<>();
   private final ArrayDeque<Long> r = new ArrayDeque<>();

   public CpsModule(Marve ctx) {
      super(ctx, "CPS Counter", "Klicks pro Sekunde (links | rechts).", 0.01, 0.065);
      this.defaultOn();
   }

   public void press(int button) {
      long t = Clock.nanos() / 1000000L;
      if (button == 0) {
         this.l.add(t);
      } else if (button == 1) {
         this.r.add(t);
      }
   }

   private static int count(ArrayDeque<Long> q) {
      long n = Clock.nanos() / 1000000L;

      while (!q.isEmpty() && n - q.peekFirst() > 1000L) {
         q.pollFirst();
      }

      return q.size();
   }

   public int left() {
      return count(this.l);
   }

   public int right() {
      return count(this.r);
   }

   private String text() {
      return this.showRmb.get() ? this.left() + " | " + this.right() + " CPS" : this.left() + " CPS";
   }

   @Override
   public int width() {
      return this.ctx.platform.textWidth(this.text(), 0) + 12;
   }

   @Override
   public int height() {
      return 16;
   }

   @Override
   protected void draw(Canvas c, int x, int y) {
      this.panel(c, x, y, this.width(), this.height());
      Gfx.text(c, this.text(), x + 7, y + 4, Colors.a(15263472, 1.0F));
   }
}
