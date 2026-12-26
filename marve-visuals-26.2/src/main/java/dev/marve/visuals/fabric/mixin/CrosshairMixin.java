package dev.marve.visuals.fabric.mixin;

import dev.marve.visuals.modules.CrosshairModule;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import dev.marve.visuals.fabric.MarveFabric;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
public class CrosshairMixin {
   @Inject(method = "extractCrosshair", at = @At("HEAD"), cancellable = true)
   private void marve$crosshair(GuiGraphicsExtractor g, DeltaTracker d, CallbackInfo ci) {
      if (MarveFabric.marve != null && MarveFabric.marve.modules.get(CrosshairModule.class).isEnabled()) ci.cancel();
   }
}
