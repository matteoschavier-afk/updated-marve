package dev.marve.visuals.core;

import dev.marve.visuals.util.Json;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

public final class Config {
   private final Marve m;
   private final Path dir;
   private final Path presets;

   public Config(Marve m) {
      this.m = m;
      this.dir = m.platform.configDir().resolve("marve-visuals");
      this.presets = this.dir.resolve("presets");

      try {
         Files.createDirectories(this.presets);
      } catch (IOException var3) {
         m.platform.log("Config-Ordner: " + var3);
      }
   }

   public Path dir() {
      return this.dir;
   }

   private Map<String, Object> snapshot() {
      Map<String, Object> mods = new LinkedHashMap<>();

      for (Module mod : this.m.modules.all) {
         Map<String, Object> o = new LinkedHashMap<>();
         Map<String, Object> st = new LinkedHashMap<>();
         if (!mod.locked) {
            o.put("enabled", mod.isEnabled());
         }

         for (Setting<?> s : mod.settings) {
            if (s.persistent()) {
               st.put(s.name, s.save());
            }
         }

         o.put("settings", st);
         mods.put(mod.name, o);
      }

      Map<String, Object> root = new LinkedHashMap<>();
      root.put("version", 1.0);
      root.put("modules", mods);
      return root;
   }

   private void apply(Map<String, Object> root) {
      Map<String, Object> mods = Json.obj(root.get("modules"));
      if (mods != null) {
         for (Module mod : this.m.modules.all) {
            Map<String, Object> o = Json.obj(mods.get(mod.name));
            if (o != null) {
               Map<String, Object> st = Json.obj(o.get("settings"));
               if (st != null) {
                  for (Setting<?> s : mod.settings) {
                     if (s.persistent() && st.containsKey(s.name)) {
                        try {
                           s.load(st.get(s.name));
                        } catch (Exception var10) {
                        }
                     }
                  }
               }

               if (!mod.locked && o.get("enabled") instanceof Boolean b) {
                  mod.setEnabled(b);
               }
            }
         }
      }
   }

   private void write(Path p) {
      try {
         Files.writeString(p, Json.write(this.snapshot()));
      } catch (IOException var3) {
         this.m.platform.log("Speichern: " + var3);
      }
   }

   private boolean read(Path p) {
      try {
         if (!Files.exists(p)) {
            return false;
         } else {
            Map<String, Object> root = Json.obj(Json.parse(Files.readString(p)));
            if (root == null) {
               return false;
            } else {
               this.apply(root);
               return true;
            }
         }
      } catch (Exception var3) {
         this.m.platform.log("Laden fehlgeschlagen (" + p.getFileName() + "): " + var3);
         return false;
      }
   }

   public static String clean(String n) {
      return n == null ? "" : n.replaceAll("[^A-Za-z0-9_-]", "");
   }

   public void saveCurrent() {
      this.write(this.dir.resolve("current.json"));
   }

   public boolean loadCurrent() {
      return this.read(this.dir.resolve("current.json"));
   }

   public boolean savePreset(String n) {
      n = clean(n);
      if (n.isEmpty()) {
         return false;
      } else {
         this.write(this.presets.resolve(n + ".json"));
         return true;
      }
   }

   public boolean loadPreset(String n) {
      n = clean(n);
      return !n.isEmpty() && this.read(this.presets.resolve(n + ".json"));
   }

   public List<String> listPresets() {
      try {
         List var2;
         try (Stream<Path> s = Files.list(this.presets)) {
            var2 = s.<String>map(p -> p.getFileName().toString()).filter(f -> f.endsWith(".json")).map(f -> f.substring(0, f.length() - 5)).sorted().toList();
         }

         return var2;
      } catch (IOException var6) {
         return List.of();
      }
   }
}
