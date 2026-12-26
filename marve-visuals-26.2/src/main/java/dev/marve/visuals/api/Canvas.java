package dev.marve.visuals.api;

public interface Canvas {
   int width();

   int height();

   int textWidth(String var1);

   void text(String var1, int var2, int var3, int var4);

   void fill(int var1, int var2, int var3, int var4, int var5);

   default void bold(String s, int x, int y, int argb) {
      this.text(s, x, y, argb);
   }

   default void small(String s, int x, int y, int argb) {
      this.text(s, x, y, argb);
   }

   default int smallWidth(String s) {
      return this.textWidth(s);
   }

   default void clip(int x1, int y1, int x2, int y2) {
   }

   default void unclip() {
   }
}
