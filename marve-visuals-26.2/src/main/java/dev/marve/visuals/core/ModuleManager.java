package dev.marve.visuals.core;

import dev.marve.visuals.modules.*;
import dev.marve.visuals.api.Canvas;
import dev.marve.visuals.api.Frame;
import dev.marve.visuals.api.Scene3D;
import dev.marve.visuals.api.TickCtx;
import dev.marve.visuals.modules.AmbienceModule;
import dev.marve.visuals.modules.AuroraModule;
import dev.marve.visuals.modules.BlockOverlayModule;
import dev.marve.visuals.modules.ChinaHatModule;
import dev.marve.visuals.modules.ConstellationModule;
import dev.marve.visuals.modules.CpsModule;
import dev.marve.visuals.modules.CrosshairModule;
import dev.marve.visuals.modules.EnergyModule;
import dev.marve.visuals.modules.FootstepsModule;
import dev.marve.visuals.modules.FpsModule;
import dev.marve.visuals.modules.GridModule;
import dev.marve.visuals.modules.HaloModule;
import dev.marve.visuals.modules.HitEffectsModule;
import dev.marve.visuals.modules.JumpCircleModule;
import dev.marve.visuals.modules.KeystrokesModule;
import dev.marve.visuals.modules.KillEffectsModule;
import dev.marve.visuals.modules.LanternsModule;
import dev.marve.visuals.modules.LyricsModule;
import dev.marve.visuals.modules.PetalsModule;
import dev.marve.visuals.modules.PresetsModule;
import dev.marve.visuals.modules.ShieldModule;
import dev.marve.visuals.modules.SkyModule;
import dev.marve.visuals.modules.StardustModule;
import dev.marve.visuals.modules.TargetRingModule;
import dev.marve.visuals.modules.ThemeModule;
import dev.marve.visuals.modules.TrailsModule;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class ModuleManager {
   public final List<Module> all = new ArrayList<>();
   private final Map<Class<?>, Module> byClass = new HashMap<>();
   private final Marve ctx;

   public ModuleManager(Marve ctx) {
      this.ctx = ctx;
      this.reg(new SkyModule(ctx));
      this.reg(new WingsModule(ctx));
      this.reg(new OrbitModule(ctx));
      this.reg(new ShootingStarsModule(ctx));
      this.reg(new WatermarkModule(ctx));
      this.reg(new CoordsModule(ctx));
      this.reg(new ClockModule(ctx));
      this.reg(new ComboModule(ctx));
      this.reg(new LyricsModule(ctx));
      this.reg(new HitEffectsModule(ctx));
      this.reg(new ChinaHatModule(ctx));
      this.reg(new TrailsModule(ctx));
      this.reg(new ShieldModule(ctx));
      this.reg(new ConstellationModule(ctx));
      this.reg(new AuroraModule(ctx));
      this.reg(new PetalsModule(ctx));
      this.reg(new LanternsModule(ctx));
      this.reg(new StardustModule(ctx));
      this.reg(new GridModule(ctx));
      this.reg(new EnergyModule(ctx));
      this.reg(new BlockOverlayModule(ctx));
      this.reg(new KillEffectsModule(ctx));
      this.reg(new FootstepsModule(ctx));
      this.reg(new JumpCircleModule(ctx));
      this.reg(new HaloModule(ctx));
      this.reg(new TargetRingModule(ctx));
      this.reg(new AmbienceModule(ctx));
      this.reg(new FpsModule(ctx));
      this.reg(new CpsModule(ctx));
      this.reg(new KeystrokesModule(ctx));
      this.reg(new CrosshairModule(ctx));
      this.reg(new ThemeModule(ctx));
      this.reg(new PresetsModule(ctx));
   }

   private void reg(Module m) {
      switch (m.name) {
         case "Sky", "Aurora", "Lyrics", "Constellation", "Stardust", "Lanterns", "Shooting Stars" -> m.category = Category.SKY;
         case "Hit Effects", "Kill Effects", "Target Ring" -> m.category = Category.COMBAT;
         case "China Hat", "Halo", "Shield", "Trails", "Footsteps", "Jump Circles", "Wings", "Orbit Orbs" -> m.category = Category.COSMETICS;
         case "Ambience", "Petals", "Grid", "Energy", "Block Overlay" -> m.category = Category.WORLD;
         default -> {
         }
      }

      this.all.add(m);
      this.byClass.put(m.getClass(), m);
   }

   public <T extends Module> T get(Class<T> c) {
      return c.cast(this.byClass.get(c));
   }

   public List<Module> in(Category c) {
      List<Module> l = new ArrayList<>();

      for (Module m : this.all) {
         if (m.category == c) {
            l.add(m);
         }
      }

      return l;
   }

   private void fail(Module m, Throwable t) {
      this.ctx.platform.log("Modul '" + m.name + "' abgestürzt und deaktiviert: " + t);
      m.broken = true;
      m.setEnabled(false);
   }

   private boolean live(Module m) {
      return m.isEnabled() && !m.broken;
   }

   public void tick(TickCtx t) {
      for (Module m : this.all) {
         if (this.live(m)) {
            try {
               m.onTick(t);
            } catch (Throwable var5) {
               this.fail(m, var5);
            }
         }
      }
   }

   public void hud(Canvas c) {
      for (Module m : this.all) {
         if (this.live(m)) {
            try {
               m.onHud(c);
            } catch (Throwable var5) {
               this.fail(m, var5);
            }
         }
      }
   }

   public void world(Scene3D s, Frame f) {
      for (Module m : this.all) {
         if (this.live(m)) {
            try {
               m.onWorld(s, f);
            } catch (Throwable var6) {
               this.fail(m, var6);
            }
         }
      }
   }
}
