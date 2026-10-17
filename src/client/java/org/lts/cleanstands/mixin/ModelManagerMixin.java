package org.lts.cleanstands.mixin;

import net.minecraft.client.resources.model.ModelManager;
import org.lts.cleanstands.render.ItemModelCache;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ModelManager.class)
public abstract class ModelManagerMixin {
    @Inject(method = "apply", at = @At("RETURN"))
    private void cleanstands$modelsReloaded(CallbackInfo ci) {
        ItemModelCache.invalidate();
    }
}
