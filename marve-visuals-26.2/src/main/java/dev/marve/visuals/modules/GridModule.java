package dev.marve.visuals.modules;

import dev.marve.visuals.api.Frame;
import dev.marve.visuals.api.PlayerView;
import dev.marve.visuals.core.Marve;

public class GridModule extends FxModule {
   public GridModule(Marve ctx) {
      super(ctx, "Grid", 9133302);
   }

   @Override
   protected void draw(Frame f, float t) {
      PlayerView p = self(f);
      if (p != null) {
         float y = (float)(Math.floor(p.y() + 0.01) - f.camY()) + 0.02F;
         float cx = (float)(p.x() - f.camX());
         float cz = (float)(p.z() - f.camZ());
         int reach = 8;

         for (int i = -reach; i <= reach; i++) {
            float gx = (float)(Math.floor(p.x()) + i - f.camX());
            float gz = (float)(Math.floor(p.z()) + i - f.camZ());
            float al = (1.0F - Math.abs(i) / (reach + 1.0F)) * (0.55F + 0.25F * (float)Math.sin(t * 2.0F - Math.abs(i) * 0.6F));
            int mid = this.tint(i * 0.03F, al);
            int end = this.tint(i * 0.03F, 0.0F);
            float w = 0.025F * this.size.f();
            this.line(gx, y, cz - reach, gx, y, cz, w, end, mid);
            this.line(gx, y, cz, gx, y, cz + reach, w, mid, end);
            this.line(cx - reach, y, gz, cx, y, gz, w, end, mid);
            this.line(cx, y, gz, cx + reach, y, gz, w, mid, end);
         }
      }
   }
}
