package dev.marve.visuals.modules;

import dev.marve.visuals.api.Frame;
import dev.marve.visuals.api.PlayerView;
import dev.marve.visuals.api.Scene3D;
import dev.marve.visuals.core.Category;
import dev.marve.visuals.core.Marve;
import dev.marve.visuals.core.Module;
import dev.marve.visuals.core.Setting;
import dev.marve.visuals.util.Cam;
import dev.marve.visuals.util.Colors;
import dev.marve.visuals.util.Mesh;

abstract class FxModule extends Module {
   protected final Setting.Color color;
   protected final Setting.Bool rainbow;
   protected final Setting.Num size;
   protected final Mesh mesh = new Mesh();
   private float[] r;
   private float[] u;

   FxModule(Marve ctx, String name, int rgb) {
      super(ctx, name, name, Category.COSMETICS, "Effects");
      this.color = this.color("Color", rgb);
      this.rainbow = this.bool("Rainbow", false);
      this.size = this.num("Size", 1.0, 0.3, 3.0, 0.1);
      this.color.vis = () -> !(Boolean)this.rainbow.get();
   }

   protected abstract void draw(Frame var1, float var2);

   @Override
   public void onWorld(Scene3D s, Frame f) {
      this.r = Cam.right(f.yaw());
      this.u = Cam.up(f.yaw(), f.pitch());
      this.draw(f, Colors.time());
      this.mesh.flush(s, true);
   }

   protected int tint(float offset, float alpha) {
      return Colors.a(this.rainbow.get() ? Colors.rainbow(offset, 1.0F) : (Integer)this.color.get(), alpha);
   }

   protected static float hash(int i, int k) {
      double v = Math.sin(i * 127.1 + k * 311.7) * 43758.5453;
      return (float)(v - Math.floor(v));
   }

   protected static float wrap(double v, double cam, double range) {
      double d = v - cam;
      return (float)(d - range * Math.floor(d / range + 0.5));
   }

   protected static PlayerView self(Frame f) {
      for (PlayerView p : f.players()) {
         if (p.self()) {
            return p;
         }
      }

      return null;
   }

   protected void glow(float x, float y, float z, float s, int argb) {
      int edge = argb & 16777215;

      for (int j = 0; j < 8; j++) {
         float a = (float)(j * Math.PI / 4.0);
         float b = (float)((j + 1) * Math.PI / 4.0);
         float ax = (float)Math.cos(a) * s;
         float ay = (float)Math.sin(a) * s;
         float bx = (float)Math.cos(b) * s;
         float by = (float)Math.sin(b) * s;
         this.mesh
            .tri(
               x,
               y,
               z,
               argb,
               x + this.r[0] * ax + this.u[0] * ay,
               y + this.r[1] * ax + this.u[1] * ay,
               z + this.r[2] * ax + this.u[2] * ay,
               edge,
               x + this.r[0] * bx + this.u[0] * by,
               y + this.r[1] * bx + this.u[1] * by,
               z + this.r[2] * bx + this.u[2] * by,
               edge
            );
      }
   }

   protected void line(float ax, float ay, float az, float bx, float by, float bz, float width, int ca, int cb) {
      float dx = bx - ax;
      float dy = by - ay;
      float dz = bz - az;
      float sx = dy * az - dz * ay;
      float sy = dz * ax - dx * az;
      float sz = dx * ay - dy * ax;
      float len = (float)Math.sqrt(sx * sx + sy * sy + sz * sz);
      if (!(len < 1.0E-5F)) {
         float k = width / len / 2.0F;
         sx *= k;
         sy *= k;
         sz *= k;
         this.mesh.quad(ax + sx, ay + sy, az + sz, ca, ax - sx, ay - sy, az - sz, ca, bx - sx, by - sy, bz - sz, cb, bx + sx, by + sy, bz + sz, cb);
      }
   }
}
