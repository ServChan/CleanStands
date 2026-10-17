package org.lts.cleanstands.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.feature.TextFeatureRenderer;
import net.minecraft.util.FormattedCharSequence;
import org.lts.cleanstands.CleanStandsConfig;
import org.lts.cleanstands.render.CachedText;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(TextFeatureRenderer.class)
public abstract class TextFeatureRendererMixin {
    @WrapOperation(
            method = "renderText",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/Font;prepareText(Lnet/minecraft/util/FormattedCharSequence;FFIZZI)Lnet/minecraft/client/gui/Font$PreparedText;")
    )
    private static Font.PreparedText cleanstands$reuseText(Font font, FormattedCharSequence text, float x, float y, int color,
                                                           boolean dropShadow, boolean includeEmpty, int backgroundColor,
                                                           Operation<Font.PreparedText> original) {
        if (text instanceof CachedText cached && CleanStandsConfig.getInstance().cachesTextLayout()) {
            return cached.prepareText(font, x, y, color, dropShadow, includeEmpty, backgroundColor, original);
        }
        return original.call(font, text, x, y, color, dropShadow, includeEmpty, backgroundColor);
    }

    @WrapOperation(
            method = "renderText",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/Font;prepare8xTextOutline(Lnet/minecraft/util/FormattedCharSequence;FFI)Lnet/minecraft/client/gui/Font$PreparedText;")
    )
    private static Font.PreparedText cleanstands$reuseOutline(Font font, FormattedCharSequence text, float x, float y, int outlineColor,
                                                              Operation<Font.PreparedText> original) {
        if (text instanceof CachedText cached && CleanStandsConfig.getInstance().cachesTextLayout()) {
            return cached.prepareOutline(font, x, y, outlineColor, original);
        }
        return original.call(font, text, x, y, outlineColor);
    }
}
