package org.lts.cleanstands.mixin;

import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.layers.WingsLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import org.lts.cleanstands.CleanStandsConfig;
import org.lts.cleanstands.render.NameOnlyState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {
    @Shadow
    @Final
    protected List<? extends RenderLayer<?, ?>> layers;

    @Unique
    private int cleanstands$vanillaLayersState;

    @Inject(method = "shouldRenderLayers(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;)Z",
            at = @At("HEAD"), cancellable = true)
    private void cleanstands$shouldRenderLayers(LivingEntityRenderState state, CallbackInfoReturnable<Boolean> cir) {
        CleanStandsConfig config = CleanStandsConfig.getInstance();
        if (NameOnlyState.isNameOnly(state)
                || config.shouldHideLayers(state)
                || (config.shouldSkipEmptyLayers(state) && cleanstands$hasOnlyEquipmentLayers())) {
            cir.setReturnValue(false);
        }
    }

    @Unique
    private boolean cleanstands$hasOnlyEquipmentLayers() {
        if (cleanstands$vanillaLayersState == 0) {
            boolean equipmentOnly = true;
            for (RenderLayer<?, ?> layer : layers) {
                if (!(layer instanceof HumanoidArmorLayer<?, ?, ?>
                        || layer instanceof ItemInHandLayer<?, ?>
                        || layer instanceof WingsLayer<?, ?>
                        || layer instanceof CustomHeadLayer<?, ?>)) {
                    equipmentOnly = false;
                    break;
                }
            }
            cleanstands$vanillaLayersState = equipmentOnly ? 1 : 2;
        }
        return cleanstands$vanillaLayersState == 1;
    }
}
