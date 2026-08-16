package org.lts.cleanstands.mixin;

import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import org.lts.cleanstands.CleanStandsConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {
    @Inject(method = "shouldRenderLayers(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;)Z",
            at = @At("HEAD"), cancellable = true)
    private void cleanstands$shouldRenderLayers(LivingEntityRenderState state, CallbackInfoReturnable<Boolean> cir) {
        if (CleanStandsConfig.getInstance().shouldHideLayers(state)) {
            cir.setReturnValue(false);
        }
    }
}
