package org.lts.cleanstands.mixin;

import net.minecraft.client.Options;
import net.minecraft.client.gui.font.FontManager;
import org.lts.cleanstands.render.CachedText;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FontManager.class)
public abstract class FontManagerMixin {
    @Inject(method = "apply", at = @At("RETURN"))
    private void cleanstands$fontsReloaded(CallbackInfo ci) {
        CachedText.invalidateFonts();
    }

    @Inject(method = "updateOptions(Lnet/minecraft/client/Options;)V", at = @At("RETURN"))
    private void cleanstands$fontOptionsChanged(Options options, CallbackInfo ci) {
        CachedText.invalidateFonts();
    }
}
