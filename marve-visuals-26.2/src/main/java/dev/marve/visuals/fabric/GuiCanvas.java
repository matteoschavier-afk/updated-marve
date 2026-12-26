package dev.marve.visuals.fabric;

import dev.marve.visuals.api.Canvas;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.resources.Identifier;

record GuiCanvas(GuiGraphicsExtractor g, boolean menu) implements Canvas {
   private Component styled(String s, String font) {
      Identifier id = menu ? Identifier.fromNamespaceAndPath("marve", font) : Identifier.withDefaultNamespace("default");
      return Component.literal(s).withStyle(st -> st.withFont(new FontDescription.Resource(id)));
   }

   private void draw(String s, String font, int x, int y, int argb) {
      if (argb >>> 24 >= 4) g.text(Minecraft.getInstance().font, styled(s, font), x, y, argb, false);
   }

   public int width() { return g.guiWidth(); }
   public int height() { return g.guiHeight(); }
   public int textWidth(String s) { return Minecraft.getInstance().font.width(styled(s, "ui")); }
   public int smallWidth(String s) { return Minecraft.getInstance().font.width(styled(s, "small")); }
   public void text(String s, int x, int y, int argb) { draw(s, "ui", x, y, argb); }
   public void bold(String s, int x, int y, int argb) { draw(s, "bold", x, y, argb); }
   public void small(String s, int x, int y, int argb) { draw(s, "small", x, y, argb); }
   public void clip(int x1, int y1, int x2, int y2) { g.enableScissor(x1, y1, x2, y2); }
   public void unclip() { g.disableScissor(); }
   public void fill(int x1, int y1, int x2, int y2, int argb) { g.fill(x1, y1, x2, y2, argb); }
}
