package dev.marve.visuals.fabric;

import dev.marve.visuals.gui.HudEditor;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

final class HudScreen extends Screen {
   private final HudEditor editor;

   HudScreen(HudEditor editor) {
      super(Component.literal("HUD"));
      this.editor = editor;
   }

   @Override
   public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float delta) {
      editor.render(new GuiCanvas(g, false), mx, my);
   }

   @Override
   public boolean mouseClicked(MouseButtonEvent e, boolean doubled) {
      editor.mouseDown((int) e.x(), (int) e.y(), e.button());
      return true;
   }

   @Override
   public boolean mouseReleased(MouseButtonEvent e) {
      editor.mouseUp();
      return true;
   }

   @Override
   public void removed() { editor.close(); }

   @Override
   public boolean isPauseScreen() { return false; }
}
