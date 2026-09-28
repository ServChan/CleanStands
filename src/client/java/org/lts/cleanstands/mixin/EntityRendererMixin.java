package org.lts.cleanstands.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import org.lts.cleanstands.CleanStandsConfig;
import org.lts.cleanstands.NameTagCache;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin {
    @Inject(method = "shouldRender(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/client/renderer/culling/Frustum;DDDF)Z",
            at = @At("HEAD"), cancellable = true)
    private void cleanstands$shouldRender(Entity entity, Frustum frustum, double x, double y, double z, float partialTick,
                                          CallbackInfoReturnable<Boolean> cir) {
        CleanStandsConfig config = CleanStandsConfig.getInstance();
        if (config.shouldHideEntity(entity)
                || config.shouldSkipEmptyStand(entity)
                || config.shouldCullItemFrame(entity, x, y, z)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "getNameTag(Lnet/minecraft/world/entity/Entity;)Lnet/minecraft/network/chat/Component;",
            at = @At("HEAD"), cancellable = true)
    private void cleanstands$getNameTag(Entity entity, CallbackInfoReturnable<Component> cir) {
        if (entity instanceof NameTagCache cache && CleanStandsConfig.getInstance().shouldCacheNameTags()) {
            cir.setReturnValue(cache.cleanstands$cachedDisplayName());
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
}
