package dev.marve.visuals.fx;

import dev.marve.visuals.api.Frame;
import dev.marve.visuals.api.Scene3D;
import dev.marve.visuals.util.Cam;
import dev.marve.visuals.util.Colors;
import dev.marve.visuals.util.Mesh;
import java.util.ArrayList;

public final class Particles {
   private static final int MAX = 1200;
   private static final float[] COS = new float[9];
   private static final float[] SIN = new float[9];
   private final ArrayList<Particles.P> list = new ArrayList<>();
   private final Mesh mesh = new Mesh();

   public int count() {
      return this.list.size();
   }

   public void clear() {
      this.list.clear();
   }

   public void add(double x, double y, double z, double vx, double vy, double vz, int rgb, float size, int life, float grav, float drag, boolean star) {
      if (this.list.size() < 1200) {
         Particles.P p = new Particles.P();
         p.x = p.px = x;
         p.y = p.py = y;
         p.z = p.pz = z;
         p.vx = vx;
         p.vy = vy;
         p.vz = vz;
         p.rgb = rgb;
         p.size = size;
         p.life = Math.max(1, life);
         p.grav = grav;
         p.drag = drag;
         p.star = star;
         this.list.add(p);
      }
   }

   public void tick() {
      for (int i = this.list.size() - 1; i >= 0; i--) {
         Particles.P p = this.list.get(i);
         if (++p.age > p.life) {
            this.list.set(i, this.list.get(this.list.size() - 1));
            this.list.remove(this.list.size() - 1);
         } else {
            p.px = p.x;
            p.py = p.y;
            p.pz = p.z;
            p.vy = p.vy - p.grav;
            p.vx = p.vx * p.drag;
            p.vy = p.vy * p.drag;
            p.vz = p.vz * p.drag;
            p.x = p.x + p.vx;
            p.y = p.y + p.vy;
            p.z = p.z + p.vz;
         }
      }
   }

   public void render(Scene3D s, Frame f) {
      if (!this.list.isEmpty()) {
         float[] r = Cam.right(f.yaw());
         float[] u = Cam.up(f.yaw(), f.pitch());

         for (Particles.P p : this.list) {
            float k = 1.0F - (float)p.age / p.life;
            float al = (float)Math.pow(k, 0.6);
            float x = (float)(p.px + (p.x - p.px) * f.partial() - f.camX());
            float y = (float)(p.py + (p.y - p.py) * f.partial() - f.camY());
            float z = (float)(p.pz + (p.z - p.pz) * f.partial() - f.camZ());
            float sz = p.size * (0.4F + 0.6F * k);
            int core = Colors.a(Colors.lerp(p.rgb, 16777215, 0.45F), al);
            int edge = Colors.a(p.rgb, p.star ? al * 0.9F : 0.0F);

            for (int j = 0; j < 8; j++) {
               float r0 = p.star ? ((j & 1) == 0 ? 1.0F : 0.32F) : 1.0F;
               float r1 = p.star ? ((j + 1 & 1) == 0 ? 1.0F : 0.32F) : 1.0F;
               this.mesh
                  .tri(
                     x,
                     y,
                     z,
                     core,
                     x + (r[0] * COS[j] + u[0] * SIN[j]) * sz * r0,
                     y + (r[1] * COS[j] + u[1] * SIN[j]) * sz * r0,
                     z + (r[2] * COS[j] + u[2] * SIN[j]) * sz * r0,
                     edge,
                     x + (r[0] * COS[j + 1] + u[0] * SIN[j + 1]) * sz * r1,
                     y + (r[1] * COS[j + 1] + u[1] * SIN[j + 1]) * sz * r1,
                     z + (r[2] * COS[j + 1] + u[2] * SIN[j + 1]) * sz * r1,
                     edge
                  );
            }
         }

         this.mesh.flush(s, true);
      }
   }

   static {
      for (int j = 0; j <= 8; j++) {
         COS[j] = (float)Math.cos(j * Math.PI / 4.0);
         SIN[j] = (float)Math.sin(j * Math.PI / 4.0);
      }
   }

   private static final class P {
      double x;
      double y;
      double z;
      double px;
      double py;
      double pz;
      double vx;
      double vy;
      double vz;
      float size;
      float grav;
      float drag;
      int life;
      int age;
      int rgb;
      boolean star;
   }
}
