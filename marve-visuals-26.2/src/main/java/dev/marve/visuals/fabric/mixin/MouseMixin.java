package dev.marve.visuals.fabric.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;
import dev.marve.visuals.fabric.MarveFabric;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public class MouseMixin {
   @Inject(method = "onButton", at = @At("HEAD"))
   private void marve$press(long window, MouseButtonInfo info, int action, CallbackInfo ci) {
      if (action == 1 && MarveFabric.marve != null && Minecraft.getInstance().gui.screen() == null) {
         MarveFabric.marve.mouseButton(info.button());
      }
   }
}
