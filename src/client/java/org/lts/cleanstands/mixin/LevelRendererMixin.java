package org.lts.cleanstands.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import org.lts.cleanstands.CleanStandsConfig;
import org.lts.cleanstands.render.FaceCulling;
import org.lts.cleanstands.render.SectionVisibility;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {
    @Inject(method = "clearVisibleSections()V", at = @At("HEAD"))
    private void cleanstands$forgetVisibleSections(CallbackInfo ci) {
        SectionVisibility.onSectionsCleared();
    }

    @WrapOperation(
            method = "render",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/feature/FeatureRenderDispatcher;prepareFrame(Lnet/minecraft/client/renderer/SubmitNodeStorage;)Lnet/minecraft/client/renderer/feature/FeatureRenderDispatcher$PreparedFrame;")
    )
    private FeatureRenderDispatcher.PreparedFrame cleanstands$prepareMainFrame(FeatureRenderDispatcher dispatcher, SubmitNodeStorage storage,
                                                                              Operation<FeatureRenderDispatcher.PreparedFrame> original) {
        FaceCulling.beginMainPass(CleanStandsConfig.getInstance().cullsItemFaces());
        try {
            return original.call(dispatcher, storage);
        } finally {
            FaceCulling.endMainPass();
        }
    }
}
