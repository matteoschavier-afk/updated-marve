package dev.marve.visuals.modules;

import dev.marve.visuals.api.Frame;
import dev.marve.visuals.api.PlayerView;
import dev.marve.visuals.api.Scene3D;
import dev.marve.visuals.core.Category;
import dev.marve.visuals.core.Marve;
import dev.marve.visuals.core.Module;
import dev.marve.visuals.core.Setting;
import dev.marve.visuals.util.Colors;
import dev.marve.visuals.util.Mesh;

public class ChinaHatModule extends Module {
   private final Setting.Mode design = this.mode("Design", "Cone", new String[]{"Cone", "Dome", "Layered"});
   private final Setting.Mode colorMode = this.mode("Color Mode", "Gradient", new String[]{"Static", "Rainbow", "Gradient"});
   private final Setting.Color colorA = this.color("Color A", 9133302);
   private final Setting.Color colorB = this.color("Color B", 15485081);
   private final Setting.Num radius = this.num("Radius", 0.65, 0.3, 1.2, 0.01);
   private final Setting.Num height = this.num("Height", 0.38, 0.1, 0.9, 0.01);
   private final Setting.Num yOffset = this.num("Y Offset", 0.0, -0.3, 0.4, 0.01);
   private final Setting.Num opacity = this.num("Opacity", 0.6, 0.1, 1.0, 0.05);
   private final Setting.Num speed = this.num("Speed", 1.0, 0.1, 5.0, 0.1);
   private final Setting.Num segments = this.num("Segments", 40.0, 12.0, 96.0, 4.0);
   private final Setting.Bool outline = this.bool("Outline", true);
   private final Setting.Bool others = this.bool("Other Players", false);
   private final Setting.Bool firstPerson = this.bool("First Person", false);
   private final Mesh mesh = new Mesh();

   public ChinaHatModule(Marve ctx) {
      super(ctx, "China Hat", "Animierter Hut über dem Kopf.", Category.COSMETICS, "Cosmetics");
      this.colorA.vis = () -> !this.colorMode.is("Rainbow");
      this.colorB.vis = () -> this.colorMode.is("Gradient");
   }

   private float[][] profile() {
      String var1 = (String)this.design.get();
      switch (var1) {
         case "Dome":
            float[][] p = new float[7][];

            for (int i = 0; i < 7; i++) {
               double a0 = i / 7.0 * Math.PI / 2.0;
               double a1 = (i + 1) / 7.0 * Math.PI / 2.0;
               p[i] = new float[]{(float)Math.cos(a0), (float)Math.sin(a0), (float)Math.cos(a1), (float)Math.sin(a1)};
            }

            return p;
         case "Layered":
            return new float[][]{{1.0F, 0.0F, 0.55F, 0.35F}, {0.8F, 0.35F, 0.35F, 0.7F}, {0.6F, 0.7F, 0.0F, 1.0F}};
         default:
            return new float[][]{{1.0F, 0.0F, 0.0F, 1.0F}};
      }
   }

   private int colorAt(float a, float h) {
      float t = Colors.time() * this.speed.f() * 0.1F;
      String var4 = (String)this.colorMode.get();

      return switch (var4) {
         case "Static" -> this.colorA.get();
         case "Rainbow" -> Colors.hsb(a + t + h * 0.15F, 0.8F, 1.0F);
         default -> Colors.lerp((Integer)this.colorA.get(), (Integer)this.colorB.get(), 0.5F + 0.5F * (float)Math.sin((a + t) * Math.PI * 2.0 + h));
      };
   }

   @Override
   public void onWorld(Scene3D s, Frame f) {
      int seg = this.segments.i();
      float[] cs = new float[seg + 1];
      float[] sn = new float[seg + 1];

      for (int j = 0; j <= seg; j++) {
         double a = (double)j / seg * Math.PI * 2.0;
         cs[j] = (float)Math.cos(a);
         sn[j] = (float)Math.sin(a);
      }

      float[][] prof = this.profile();
      float r = this.radius.f();
      float hh = this.height.f();
      float al = this.opacity.f();

      for (PlayerView p : f.players()) {
         if (!p.hidden() && (p.self() ? f.thirdPerson() || (Boolean)this.firstPerson.get() : (Boolean)this.others.get())) {
            float bx = (float)(p.x() - f.camX());
            float by = (float)(p.y() - f.camY()) + p.height() + this.yOffset.f();
            float bz = (float)(p.z() - f.camZ());

            for (float[] sg : prof) {
               for (int j = 0; j < seg; j++) {
                  float a0 = (float)j / seg;
                  float a1 = (float)(j + 1) / seg;
                  this.mesh
                     .quad(
                        bx + r * sg[0] * cs[j],
                        by + hh * sg[1],
                        bz + r * sg[0] * sn[j],
                        Colors.a(this.colorAt(a0, sg[1]), al * (1.0F - 0.35F * sg[1])),
                        bx + r * sg[2] * cs[j],
                        by + hh * sg[3],
                        bz + r * sg[2] * sn[j],
                        Colors.a(this.colorAt(a0, sg[3]), al * (1.0F - 0.35F * sg[3])),
                        bx + r * sg[2] * cs[j + 1],
                        by + hh * sg[3],
                        bz + r * sg[2] * sn[j + 1],
                        Colors.a(this.colorAt(a1, sg[3]), al * (1.0F - 0.35F * sg[3])),
                        bx + r * sg[0] * cs[j + 1],
                        by + hh * sg[1],
                        bz + r * sg[0] * sn[j + 1],
                        Colors.a(this.colorAt(a1, sg[1]), al * (1.0F - 0.35F * sg[1]))
                     );
               }
            }

            if ((Boolean)this.outline.get()) {
               for (int j = 0; j < seg; j++) {
                  float a0 = (float)j / seg;
                  float a1 = (float)(j + 1) / seg;
                  int c0 = Colors.a(this.colorAt(a0, 0.0F), 0.95F);
                  int c1 = Colors.a(this.colorAt(a1, 0.0F), 0.95F);
                  this.mesh
                     .quad(
                        bx + r * cs[j],
                        by - 0.012F,
                        bz + r * sn[j],
                        c0,
                        bx + r * cs[j],
                        by + 0.012F,
                        bz + r * sn[j],
                        c0,
                        bx + r * cs[j + 1],
                        by + 0.012F,
                        bz + r * sn[j + 1],
                        c1,
                        bx + r * cs[j + 1],
                        by - 0.012F,
                        bz + r * sn[j + 1],
                        c1
                     );
                  this.mesh
                     .quad(
                        bx + r * cs[j],
                        by,
                        bz + r * sn[j],
                        c0,
                        bx + r * 1.05F * cs[j],
                        by,
                        bz + r * 1.05F * sn[j],
                        c0,
                        bx + r * 1.05F * cs[j + 1],
                        by,
                        bz + r * 1.05F * sn[j + 1],
                        c1,
                        bx + r * cs[j + 1],
                        by,
                        bz + r * sn[j + 1],
                        c1
                     );
               }
            }
         }
      }

      this.mesh.flush(s, false);
   }
}
