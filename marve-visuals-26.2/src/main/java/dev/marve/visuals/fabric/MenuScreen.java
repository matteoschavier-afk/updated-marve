package dev.marve.visuals.fabric;

import dev.marve.visuals.gui.ClickGui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

final class MenuScreen extends Screen {
   private final ClickGui gui;

   MenuScreen(ClickGui gui) {
      super(Component.literal("Marve"));
      this.gui = gui;
      gui.open();
   }

   @Override
   public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float delta) {
   }

   @Override
   public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float delta) {
      gui.render(new GuiCanvas(g, true), mx, my);
   }

   @Override
   public void tick() {
      if (gui.isClosed()) minecraft.gui.setScreen(null);
   }

   @Override
   public boolean mouseClicked(MouseButtonEvent e, boolean doubled) {
      gui.mouseDown((int) e.x(), (int) e.y(), e.button());
      return true;
   }

   @Override
   public boolean mouseDragged(MouseButtonEvent e, double dx, double dy) {
      gui.mouseDrag((int) e.x());
      return true;
   }

   @Override
   public boolean mouseReleased(MouseButtonEvent e) {
      gui.mouseUp();
      return true;
   }

   @Override
   public boolean mouseScrolled(double x, double y, double h, double v) {
      gui.scroll(v);
      return true;
   }

   @Override
   public boolean charTyped(CharacterEvent e) {
      for (char c : Character.toChars(e.codepoint())) gui.charTyped(c);
      return true;
   }

   @Override
   public boolean keyPressed(KeyEvent e) {
      gui.keyPressed(e.key());
      return true;
   }

   @Override
   public boolean isPauseScreen() { return false; }
}
