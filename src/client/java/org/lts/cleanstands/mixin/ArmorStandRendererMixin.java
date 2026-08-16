package org.lts.cleanstands.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ArmorStandRenderer;
import net.minecraft.client.renderer.entity.state.ArmorStandRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.decoration.ArmorStand;
import org.lts.cleanstands.CleanStandsConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ArmorStandRenderer.class)
public abstract class ArmorStandRendererMixin {
    @Inject(method = "submit(Lnet/minecraft/client/renderer/entity/state/ArmorStandRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
            at = @At("HEAD"), cancellable = true)
    private void cleanstands$submit(ArmorStandRenderState state, PoseStack poseStack,
                                   SubmitNodeCollector submitNodeCollector,
                                   CameraRenderState cameraRenderState,
                                   CallbackInfo ci) {
        if (CleanStandsConfig.getInstance().shouldHideState(state)) {
            ci.cancel();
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
