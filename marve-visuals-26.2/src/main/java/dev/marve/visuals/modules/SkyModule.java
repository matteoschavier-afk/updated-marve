package dev.marve.visuals.modules;

import dev.marve.visuals.core.Category;
import dev.marve.visuals.core.Marve;
import dev.marve.visuals.core.Module;
import dev.marve.visuals.core.Setting;
import dev.marve.visuals.util.Anim;
import dev.marve.visuals.util.Clock;
import dev.marve.visuals.util.Colors;

public class SkyModule extends Module {
   public final Setting.Mode preset = this.mode("Preset", "Galaxy", new String[]{"RGB", "Galaxy", "Sunset", "Nebula", "Night", "Animated", "Custom"});
   public final Setting.Color colorA = this.color("Color A", 9133302);
   public final Setting.Color colorB = this.color("Color B", 959977);
   public final Setting.Num speed = this.num("Speed", 1.0, 0.1, 5.0, 0.1);
   public final Setting.Num transition = this.num("Transition (s)", 1.5, 0.0, 5.0, 0.1);
   public final Setting.Num brightness = this.num("Brightness", 1.0, 0.2, 1.5, 0.05);
   private String lastPreset;
   private int from;
   private int out;
   private long lastNs;
   private long changeNs;
   private float phase;

   public SkyModule(Marve ctx) {
      super(ctx, "Sky", "Himmelsfarbe mit Presets, eigenen Farben und weichen Übergängen.", Category.WORLD, "Sky");
      this.defaultOn();
      this.colorA.vis = () -> this.preset.is("Animated") || this.preset.is("Custom");
      this.colorB.vis = () -> this.preset.is("Animated");
   }

   private int target(String p) {
      float ph = this.phase;

      return switch (p) {
         case "RGB" -> Colors.hsb(ph * 0.05F, 0.85F, 1.0F);
         case "Galaxy" -> Colors.palette(ph * 0.03F, 1182259, 3873420, 728158, 5972406);
         case "Sunset" -> Colors.palette(ph * 0.03F, 16742973, 16727423, 8007103, 16757575);
         case "Nebula" -> Colors.palette(ph * 0.04F, 1013358, 8141549, 14362487, 2450411);
         case "Night" -> Colors.palette(ph * 0.02F, 329752, 725040, 657956);
         case "Animated" -> Colors.lerp((Integer)this.colorA.get(), (Integer)this.colorB.get(), 0.5F + 0.5F * (float)Math.sin(ph * 0.6F));
         default -> this.colorA.get();
      };
   }

   public int color() {
      long now = Clock.nanos();
      float dt = this.lastNs == 0L ? 0.0F : Math.min((float)(now - this.lastNs) / 1.0E9F, 0.1F);
      this.lastNs = now;
      this.phase = this.phase + dt * this.speed.f();
      String p = (String)this.preset.get();
      int tgt = this.target(p);
      if (this.lastPreset == null) {
         this.lastPreset = p;
         this.from = this.out = tgt;
         this.changeNs = now - 100000000000L;
      }

      if (!p.equals(this.lastPreset)) {
         this.lastPreset = p;
         this.from = this.out;
         this.changeNs = now;
      }

      float t = this.transition.get() <= 0.0 ? 1.0F : (float)(now - this.changeNs) / 1.0E9F / this.transition.f();
      this.out = Colors.lerp(this.from, tgt, Anim.outCubic(t));
      return 0xFF000000 | Colors.scale(this.out, this.brightness.f());
   }
}
