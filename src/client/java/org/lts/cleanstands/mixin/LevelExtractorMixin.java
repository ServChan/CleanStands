package org.lts.cleanstands.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.phys.AABB;
import org.lts.cleanstands.CleanStandsConfig;
import org.lts.cleanstands.render.EntityCulling;
import org.lts.cleanstands.render.RenderStats;
import org.lts.cleanstands.render.SectionVisibility;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelExtractor.class)
public abstract class LevelExtractorMixin {
    @Shadow
    @Final
    private LevelRenderer levelRenderer;

    @Inject(method = "extract(Lnet/minecraft/client/DeltaTracker;Lnet/minecraft/client/Camera;F)V", at = @At("HEAD"))
    private void cleanstands$beginFrame(DeltaTracker deltaTracker, Camera camera, float worldPartialTicks, CallbackInfo ci) {
        RenderStats.beginFrame();
    }

    @Inject(method = "applyFrustum(Lnet/minecraft/client/renderer/culling/Frustum;)V", at = @At("RETURN"))
    private void cleanstands$stampVisibleSections(Frustum frustum, CallbackInfo ci) {
        SectionVisibility.onFrustumApplied(levelRenderer.visibleSections());
    }

    @WrapOperation(
            method = "extractVisibleEntities(Lnet/minecraft/client/Camera;Lnet/minecraft/client/renderer/culling/Frustum;Lnet/minecraft/client/DeltaTracker;Lnet/minecraft/client/renderer/state/level/LevelRenderState;)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/extract/LevelExtractor;isEntityVisible(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/client/renderer/culling/Frustum;DDDFJ)Z")
    )
    private boolean cleanstands$skipHiddenEntities(LevelExtractor extractor, Entity entity, Frustum frustum,
                                                  double camX, double camY, double camZ, float partialTicks,
                                                  long chunkFadeDuration, Operation<Boolean> original) {
        return original.call(extractor, entity, frustum, camX, camY, camZ, partialTicks, chunkFadeDuration)
                && EntityCulling.keep(levelRenderer, entity, camX, camY, camZ);
    }

    @WrapOperation(
            method = "extractVisibleBlockEntities(Lnet/minecraft/client/Camera;FLnet/minecraft/client/renderer/state/level/LevelRenderState;)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/blockentity/BlockEntityRenderDispatcher;tryExtractRenderState(Lnet/minecraft/world/level/block/entity/BlockEntity;FLnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;Z)Lnet/minecraft/client/renderer/blockentity/state/BlockEntityRenderState;")
    )
    private BlockEntityRenderState cleanstands$skipOffscreenSigns(BlockEntityRenderDispatcher dispatcher, BlockEntity blockEntity,
                                                                 float partialTicks, ModelFeatureRenderer.CrumblingOverlay breakProgress,
                                                                 boolean isGloballyRendered,
                                                                 Operation<BlockEntityRenderState> original,
                                                                 @Local(argsOnly = true) Camera camera) {
        if (!(blockEntity instanceof SignBlockEntity)) {
            return original.call(dispatcher, blockEntity, partialTicks, breakProgress, isGloballyRendered);
        }
        if (CleanStandsConfig.getInstance().cullsOffscreenSigns()
                && !camera.getCullFrustum().isVisible(new AABB(blockEntity.getBlockPos()).inflate(0.5))) {
            RenderStats.signsOffscreen++;
            return null;
        }
        BlockEntityRenderState state = original.call(dispatcher, blockEntity, partialTicks, breakProgress, isGloballyRendered);
        if (state != null) {
            RenderStats.signsDrawn++;
        }
        return state;
    }
}
