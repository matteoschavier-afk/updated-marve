package dev.marve.visuals.modules;

import dev.marve.visuals.core.Category;
import dev.marve.visuals.core.Marve;
import dev.marve.visuals.core.Module;
import dev.marve.visuals.core.Setting;
import java.util.List;

public class PresetsModule extends Module {
   private final Setting.Mode sel = this.mode("Preset", "(keins)", new String[]{"(keins)"});

   public PresetsModule(Marve ctx) {
      super(ctx, "Presets", "Eigene Konfigurationen speichern und laden.", Category.CLIENT, "Config");
      this.lock();
      this.action("Load selected", () -> {
         if (ctx.config.loadPreset((String)this.sel.get())) {
            ctx.platform.chat("Preset geladen: " + (String)this.sel.get());
         }
      });
      this.action("Save as new", () -> {
         List<String> l = ctx.config.listPresets();
         int n = l.size() + 1;
         String name = "preset-" + n;

         while (l.contains(name)) {
            name = "preset-" + ++n;
         }

         ctx.config.savePreset(name);
         this.refresh();
         this.sel.set(name);
      });
      this.action("Overwrite selected", () -> {
         if (!this.sel.is("(keins)")) {
            ctx.config.savePreset((String)this.sel.get());
         }
      });
   }

   public void refresh() {
      List<String> l = this.ctx.config.listPresets();
      this.sel.setOptions(l.isEmpty() ? List.of("(keins)") : l);
   }
}
