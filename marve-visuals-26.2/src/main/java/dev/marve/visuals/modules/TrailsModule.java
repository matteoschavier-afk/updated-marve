package dev.marve.visuals.modules;

import dev.marve.visuals.api.Frame;
import dev.marve.visuals.api.PlayerView;
import dev.marve.visuals.api.Scene3D;
import dev.marve.visuals.api.TickCtx;
import dev.marve.visuals.core.Category;
import dev.marve.visuals.core.Marve;
import dev.marve.visuals.core.Module;
import dev.marve.visuals.core.Setting;
import dev.marve.visuals.util.Colors;
import dev.marve.visuals.util.Mesh;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class TrailsModule extends Module {
   private final Setting.Mode mode = this.mode("Mode", "Rainbow", new String[]{"Rainbow", "RGB", "Neon", "Particle"});
   private final Setting.Color color = this.color("Color", 9133302);
   private final Setting.Bool rainbowParticles = this.bool("Rainbow Particles", true);
   private final Setting.Num length = this.num("Length", 40.0, 8.0, 120.0, 1.0);
   private final Setting.Num width = this.num("Width", 0.16, 0.04, 0.6, 0.01);
   private final Setting.Num speed = this.num("Speed", 1.0, 0.1, 5.0, 0.1);
   private final Setting.Num particleSize = this.num("Particle Size", 1.0, 0.3, 3.0, 0.1);
   private final Setting.Num yOffset = this.num("Y Offset", 0.1, 0.0, 2.0, 0.05);
   private final ArrayList<double[]> pts = new ArrayList<>();
   private final Mesh mesh = new Mesh();

   public TrailsModule(Marve ctx) {
      super(ctx, "Trails", "Leuchtende Spur hinter dem Spieler.", Category.COSMETICS, "Cosmetics");
      this.color.vis = () -> this.mode.is("Neon") || this.mode.is("Particle") && !(Boolean)this.rainbowParticles.get();
      this.rainbowParticles.vis = () -> this.mode.is("Particle");
      this.width.vis = () -> !this.mode.is("Particle");
      this.length.vis = () -> !this.mode.is("Particle");
      this.particleSize.vis = () -> this.mode.is("Particle");
   }

   @Override
   public void onDisable() {
      this.pts.clear();
   }

   private static double d2(double[] a, double[] b) {
      double x = a[0] - b[0];
      double y = a[1] - b[1];
      double z = a[2] - b[2];
      return x * x + y * y + z * z;
   }

   @Override
   public void onTick(TickCtx t) {
      PlayerView p = t.self();
      if (p == null) {
         this.pts.clear();
      } else {
         double[] c = new double[]{p.x(), p.y() + (Double)this.yOffset.get(), p.z()};
         if (!this.pts.isEmpty() && d2(this.pts.get(0), c) > 64.0) {
            this.pts.clear();
         }

         boolean moved = this.pts.isEmpty() || d2(this.pts.get(0), c) > 1.0E-4;
         if (moved) {
            this.pts.add(0, c);
         } else if (!this.pts.isEmpty()) {
            this.pts.remove(this.pts.size() - 1);
         }

         while (this.pts.size() > this.length.i()) {
            this.pts.remove(this.pts.size() - 1);
         }

         if (this.mode.is("Particle") && moved) {
            ThreadLocalRandom r = ThreadLocalRandom.current();

            for (int i = 0; i < 2; i++) {
               this.ctx
                  .fx
                  .add(
                     c[0] + (r.nextDouble() - 0.5) * 0.3,
                     c[1],
                     c[2] + (r.nextDouble() - 0.5) * 0.3,
                     (r.nextDouble() - 0.5) * 0.02,
                     0.01,
                     (r.nextDouble() - 0.5) * 0.02,
                     this.rainbowParticles.get() ? Colors.rainbow(r.nextFloat() * 0.3F, this.speed.f()) : (Integer)this.color.get(),
                     0.12F * this.particleSize.f(),
                     20,
                     0.0F,
                     0.95F,
                     false
                  );
            }
         }
      }
   }

   private int colorAt(int i) {
      String var2 = (String)this.mode.get();

      return switch (var2) {
         case "Rainbow" -> Colors.hsb(Colors.time() * this.speed.f() * 0.1F + i * 0.02F, 0.8F, 1.0F);
         case "RGB" -> Colors.hsb(Colors.time() * this.speed.f() * 0.1F, 0.8F, 1.0F);
         default -> this.color.get();
      };
   }

   @Override
   public void onWorld(Scene3D s, Frame f) {
      if (!this.mode.is("Particle") && this.pts.size() >= 2) {
         PlayerView self = null;

         for (PlayerView p : f.players()) {
            if (p.self()) {
               self = p;
            }
         }

         if (self != null) {
            List<double[]> path = new ArrayList<>(this.pts.size());
            path.add(new double[]{self.x(), self.y() + (Double)this.yOffset.get(), self.z()});

            for (int i = 1; i < this.pts.size(); i++) {
               path.add(this.pts.get(i));
            }

            if (this.mode.is("Neon")) {
               this.ribbon(s, f, path, this.width.f() * 2.6F, 0.22F, true);
               this.ribbon(s, f, path, this.width.f() * 0.7F, 0.95F, true);
            } else {
               this.ribbon(s, f, path, this.width.f(), 0.9F, false);
            }
         }
      }
   }

   private void ribbon(Scene3D s, Frame f, List<double[]> path, float w, float aMul, boolean additive) {
      int n = path.size();
      float[] lx = new float[n];
      float[] ly = new float[n];
      float[] lz = new float[n];
      float[] rx = new float[n];
      float[] ry = new float[n];
      float[] rz = new float[n];
      int[] col = new int[n];
      double[] prev = new double[]{0.0, 1.0, 0.0};

      for (int i = 0; i < n; i++) {
         double[] p = path.get(i);
         double[] a = path.get(Math.max(0, i - 1));
         double[] b = path.get(Math.min(n - 1, i + 1));
         double px = p[0] - f.camX();
         double py = p[1] - f.camY();
         double pz = p[2] - f.camZ();
         double tx = a[0] - b[0];
         double ty = a[1] - b[1];
         double tz = a[2] - b[2];
         double sx = ty * pz - tz * py;
         double sy = tz * px - tx * pz;
         double sz = tx * py - ty * px;
         double len = Math.sqrt(sx * sx + sy * sy + sz * sz);
         if (len < 1.0E-6) {
            sx = prev[0];
            sy = prev[1];
            sz = prev[2];
         } else {
            sx /= len;
            sy /= len;
            sz /= len;
         }

         prev = new double[]{sx, sy, sz};
         float k = (float)i / (n - 1);
         double hw = w * 0.5 * (1.0 - 0.75 * k);
         lx[i] = (float)(px + sx * hw);
         ly[i] = (float)(py + sy * hw);
         lz[i] = (float)(pz + sz * hw);
         rx[i] = (float)(px - sx * hw);
         ry[i] = (float)(py - sy * hw);
         rz[i] = (float)(pz - sz * hw);
         col[i] = Colors.a(this.colorAt(i), aMul * (float)Math.pow(1.0F - k, 1.3));
      }

      for (int i = 0; i < n - 1; i++) {
         this.mesh
            .quad(
               lx[i],
               ly[i],
               lz[i],
               col[i],
               rx[i],
               ry[i],
               rz[i],
               col[i],
               rx[i + 1],
               ry[i + 1],
               rz[i + 1],
               col[i + 1],
               lx[i + 1],
               ly[i + 1],
               lz[i + 1],
               col[i + 1]
            );
      }

      this.mesh.flush(s, additive);
   }
}
