package org.lts.cleanstands.mixin;

import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.entity.ItemFrameRenderer;
import org.lts.cleanstands.CleanStandsConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ItemFrameRenderer.class)
public abstract class ItemFrameRendererMixin {
    @Redirect(
            method = "extractRenderState(Lnet/minecraft/world/entity/decoration/ItemFrame;Lnet/minecraft/client/renderer/entity/state/ItemFrameRenderState;F)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/block/BlockModelResolver;updateForItemFrame(Lnet/minecraft/client/renderer/block/BlockModelRenderState;ZZ)V")
    )
    private void cleanstands$updateFrameModel(BlockModelResolver resolver, BlockModelRenderState frameModel,
                                              boolean glowFrame, boolean mapFrame) {
        if (CleanStandsConfig.getInstance().shouldHideItemFrameModel()) {
            frameModel.clear();
        } else {
            resolver.updateForItemFrame(frameModel, glowFrame, mapFrame);
        }
    }
}
