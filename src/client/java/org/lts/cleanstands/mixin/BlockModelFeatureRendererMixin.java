package org.lts.cleanstands.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.QuadInstance;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.feature.BlockModelFeatureRenderer;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import org.lts.cleanstands.render.FaceCulling;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockModelFeatureRenderer.class)
public abstract class BlockModelFeatureRendererMixin {
    @WrapOperation(
            method = "buildGroup",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/feature/BlockModelFeatureRenderer;putPartQuads(Lnet/minecraft/client/renderer/block/dispatch/BlockStateModelPart;Lcom/mojang/blaze3d/vertex/PoseStack$Pose;Lcom/mojang/blaze3d/vertex/QuadInstance;I[ILcom/mojang/blaze3d/vertex/VertexConsumer;)V")
    )
    private void cleanstands$trackRenderType(BlockStateModelPart part, PoseStack.Pose pose, QuadInstance instance, int tintColor,
                                             int[] tintLayers, VertexConsumer buffer, Operation<Void> original,
                                             @Local BlockModelFeatureRenderer.Submit submit) {
        FaceCulling.setBlockModelType(submit.sheetedDecalPose() == null ? submit.renderType() : null);
        try {
            original.call(part, pose, instance, tintColor, tintLayers, buffer);
        } finally {
            FaceCulling.setBlockModelType(null);
        }
    }

    @WrapOperation(
            method = "putQuad",
            at = @At(value = "INVOKE",
                    target = "Lcom/mojang/blaze3d/vertex/VertexConsumer;putBakedQuad(Lcom/mojang/blaze3d/vertex/PoseStack$Pose;Lnet/minecraft/client/resources/model/geometry/BakedQuad;Lcom/mojang/blaze3d/vertex/QuadInstance;)V")
    )
    private static void cleanstands$skipHiddenFace(VertexConsumer consumer, PoseStack.Pose pose, BakedQuad quad, QuadInstance instance,
                                                   Operation<Void> original) {
        if (!FaceCulling.skipBlockModelQuad(pose, quad)) {
            original.call(consumer, pose, quad, instance);
        }
    }
}
