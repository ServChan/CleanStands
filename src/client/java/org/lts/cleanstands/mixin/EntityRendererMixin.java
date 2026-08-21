package org.lts.cleanstands.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.Entity;
import org.lts.cleanstands.CleanStandsConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin {
    @Inject(method = "shouldRender(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/client/renderer/culling/Frustum;DDD)Z",
            at = @At("HEAD"), cancellable = true)
    private void cleanstands$shouldRender(Entity entity, Frustum frustum, double x, double y, double z,
                                          CallbackInfoReturnable<Boolean> cir) {
        CleanStandsConfig config = CleanStandsConfig.getInstance();
        if (config.shouldHideEntity(entity) || config.shouldCullItemFrame(entity, x, y, z)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "submitNameDisplay(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
            at = @At("HEAD"), cancellable = true)
    private void cleanstands$submitNameDisplay(EntityRenderState state, PoseStack poseStack,
                                               SubmitNodeCollector submitNodeCollector,
                                               CameraRenderState cameraRenderState,
                                               CallbackInfo ci) {
        if (CleanStandsConfig.getInstance().shouldHideNameTags(state)) {
            ci.cancel();
        }
    }

    @Inject(method = "shouldShowName(Lnet/minecraft/world/entity/Entity;D)Z",
            at = @At("HEAD"), cancellable = true)
    private void cleanstands$shouldShowName(Entity entity, double distance, CallbackInfoReturnable<Boolean> cir) {
        if (CleanStandsConfig.getInstance().shouldHideName(entity)) {
            cir.setReturnValue(false);
        }
    }
}
