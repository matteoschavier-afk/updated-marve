package dev.marve.visuals.fabric.mixin;

import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.client.renderer.state.level.SkyRenderState;
import dev.marve.visuals.fabric.MarveFabric;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SkyRenderer.class)
public class SkyMixin {
   @Inject(method = "extractRenderState", at = @At("TAIL"))
   private void marve$sky(ClientLevel level, float partial, Camera camera, SkyRenderState state, CallbackInfo ci) {
      int c = MarveFabric.marve == null ? 0 : MarveFabric.marve.skyColor();
      if (c != 0) state.skyColor = 0xFF000000 | c;
   }
}
