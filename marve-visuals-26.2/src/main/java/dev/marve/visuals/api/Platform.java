package dev.marve.visuals.api;

import java.nio.file.Path;

public interface Platform {
   void log(String var1);

   void chat(String var1);

   Path configDir();

   void openUrl(String var1);

   int textWidth(String var1, int var2);

   int fps();

   Input input();

   default int[] targetBlock() {
      return null;
   }
}
