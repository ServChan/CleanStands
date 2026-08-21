package org.lts.cleanstands.mixin;

import net.minecraft.client.renderer.entity.ArmorStandRenderer;
import net.minecraft.client.renderer.entity.state.ArmorStandRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.world.entity.decoration.ArmorStand;
import org.lts.cleanstands.CleanStandsConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ArmorStandRenderer.class)
public abstract class ArmorStandRendererMixin {
    @Inject(method = "getRenderType(Lnet/minecraft/client/renderer/entity/state/ArmorStandRenderState;ZZZ)Lnet/minecraft/client/renderer/rendertype/RenderType;",
            at = @At("HEAD"), cancellable = true)
    private void cleanstands$hideModel(ArmorStandRenderState state, boolean bodyVisible,
                                       boolean translucent, boolean glowing,
                                       CallbackInfoReturnable<RenderType> cir) {
        if (CleanStandsConfig.getInstance().shouldHideModel(state)) {
            cir.setReturnValue(null);
        }
    }

    @Inject(method = "shouldShowName(Lnet/minecraft/world/entity/decoration/ArmorStand;D)Z",
            at = @At("HEAD"), cancellable = true)
    private void cleanstands$shouldShowName(ArmorStand stand, double distance, CallbackInfoReturnable<Boolean> cir) {
        if (CleanStandsConfig.getInstance().shouldHideName(stand)) {
            cir.setReturnValue(false);
        }
    }
}
