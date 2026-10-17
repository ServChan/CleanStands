package org.lts.cleanstands.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.AbstractSignRenderer;
import net.minecraft.client.renderer.blockentity.state.SignRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.phys.Vec3;
import org.lts.cleanstands.CleanStandsConfig;
import org.lts.cleanstands.render.CachedText;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Function;

@Mixin(AbstractSignRenderer.class)
public abstract class AbstractSignRendererMixin {
    @Inject(method = "extractRenderState(Lnet/minecraft/world/level/block/entity/SignBlockEntity;Lnet/minecraft/client/renderer/blockentity/state/SignRenderState;FLnet/minecraft/world/phys/Vec3;Lnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;)V",
            at = @At("RETURN"))
    private void cleanstands$cullSignText(SignBlockEntity sign, SignRenderState state, float partialTicks,
                                          Vec3 cameraPosition, ModelFeatureRenderer.CrumblingOverlay breakProgress,
                                          CallbackInfo ci) {
        CleanStandsConfig.getInstance().cullSignText(sign, state, cameraPosition);
    }

    @WrapOperation(
            method = "submitSignText",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/entity/SignText;getRenderMessages(ZLjava/util/function/Function;)[Lnet/minecraft/util/FormattedCharSequence;")
    )
    private FormattedCharSequence[] cleanstands$keepLineLayouts(SignText text, boolean filtered,
                                                               Function<Component, FormattedCharSequence> prepare,
                                                               Operation<FormattedCharSequence[]> original) {
        FormattedCharSequence[] lines = original.call(text, filtered, prepare);
        if (CleanStandsConfig.getInstance().cachesTextLayout()) {
            CachedText.wrapAll(lines);
        }
        return lines;
    }

    @WrapOperation(
            method = "submitSignText",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Font;width(Lnet/minecraft/util/FormattedCharSequence;)I")
    )
    private int cleanstands$cachedLineWidth(Font font, FormattedCharSequence line, Operation<Integer> original) {
        if (line instanceof CachedText cached && CleanStandsConfig.getInstance().cachesTextLayout()) {
            return cached.width(font, original);
        }
        return original.call(font, line);
    }

    @WrapWithCondition(
            method = "submitSignText",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitText(Lcom/mojang/blaze3d/vertex/PoseStack;FFLnet/minecraft/util/FormattedCharSequence;ZLnet/minecraft/client/gui/Font$DisplayMode;IIII)V")
    )
    private boolean cleanstands$skipBlankLine(SubmitNodeCollector collector, PoseStack poseStack, float x, float y,
                                              FormattedCharSequence line, boolean dropShadow,
                                              Font.DisplayMode displayMode, int lightCoords, int color,
                                              int backgroundColor, int outlineColor) {
        return !CleanStandsConfig.getInstance().shouldSkipSignLine(line);
    }
}
