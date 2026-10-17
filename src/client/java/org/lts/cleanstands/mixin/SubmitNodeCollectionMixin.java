package org.lts.cleanstands.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;
import org.lts.cleanstands.CleanStandsConfig;
import org.lts.cleanstands.render.CachedText;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SubmitNodeCollection.class)
public abstract class SubmitNodeCollectionMixin {
    @WrapOperation(
            method = "submitNameTag",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Font;width(Lnet/minecraft/network/chat/FormattedText;)I")
    )
    private int cleanstands$cachedNameWidth(Font font, FormattedText name, Operation<Integer> original) {
        if (CleanStandsConfig.getInstance().cachesTextLayout()) {
            return CachedText.componentWidth(font, name, original);
        }
        return original.call(font, name);
    }

    @WrapOperation(
            method = "submitNameTag",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/network/chat/Component;getVisualOrderText()Lnet/minecraft/util/FormattedCharSequence;")
    )
    private FormattedCharSequence cleanstands$cachedNameText(Component name, Operation<FormattedCharSequence> original) {
        if (CleanStandsConfig.getInstance().cachesTextLayout()) {
            return CachedText.componentText(name, original);
        }
        return original.call(name);
    }
}
