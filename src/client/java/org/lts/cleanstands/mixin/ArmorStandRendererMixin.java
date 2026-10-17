package org.lts.cleanstands.mixin;

import net.minecraft.client.model.object.armorstand.ArmorStandArmorModel;
import net.minecraft.client.renderer.entity.ArmorStandRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.ArmorStandRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.decoration.ArmorStand;
import org.lts.cleanstands.CleanStandsConfig;
import org.lts.cleanstands.render.EntityCulling;
import org.lts.cleanstands.render.NameOnlyState;
import org.lts.cleanstands.render.RenderStats;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ArmorStandRenderer.class)
public abstract class ArmorStandRendererMixin extends LivingEntityRenderer<ArmorStand, ArmorStandRenderState, ArmorStandArmorModel> {
    protected ArmorStandRendererMixin(EntityRendererProvider.Context context) {
        super(context, null, 0.0F);
    }

    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/decoration/ArmorStand;Lnet/minecraft/client/renderer/entity/state/ArmorStandRenderState;F)V",
            at = @At("HEAD"), cancellable = true)
    private void cleanstands$extractNameOnly(ArmorStand stand, ArmorStandRenderState state, float partialTicks, CallbackInfo ci) {
        if (!CleanStandsConfig.getInstance().onlyNameTagDrawn(stand, EntityCulling.wasOccluded(stand))) {
            return;
        }
        state.entityType = stand.getType();
        state.x = Mth.lerp(partialTicks, stand.xOld, stand.getX());
        state.y = Mth.lerp(partialTicks, stand.yOld, stand.getY());
        state.z = Mth.lerp(partialTicks, stand.zOld, stand.getZ());
        state.isInvisible = stand.isInvisible();
        state.isInvisibleToPlayer = state.isInvisible;
        state.ageInTicks = stand.tickCount + partialTicks;
        state.boundingBoxWidth = stand.getBbWidth();
        state.boundingBoxHeight = stand.getBbHeight();
        state.eyeHeight = stand.getEyeHeight();
        state.passengerOffset = null;
        this.extractNameTags(stand, state, partialTicks);
        state.isDiscrete = stand.isDiscrete();
        state.leashStates = null;
        state.displayFireAnimation = false;
        state.outlineColor = 0;
        state.lightCoords = this.getPackedLightCoords(stand, partialTicks);
        state.scale = stand.getScale();
        state.isMarker = stand.isMarker();
        state.isSmall = stand.isSmall();
        ((NameOnlyState) state).cleanstands$setNameOnly(true);
        RenderStats.standsNameOnly++;
        ci.cancel();
    }

    @Inject(method = "getRenderType(Lnet/minecraft/client/renderer/entity/state/ArmorStandRenderState;ZZZ)Lnet/minecraft/client/renderer/rendertype/RenderType;",
            at = @At("HEAD"), cancellable = true)
    private void cleanstands$hideModel(ArmorStandRenderState state, boolean bodyVisible,
                                       boolean translucent, boolean glowing,
                                       CallbackInfoReturnable<RenderType> cir) {
        if (NameOnlyState.isNameOnly(state) || CleanStandsConfig.getInstance().shouldHideModel(state)) {
            cir.setReturnValue(null);
        }
    }

    @Inject(method = "shouldShowName(Lnet/minecraft/world/entity/decoration/ArmorStand;D)Z",
            at = @At("HEAD"), cancellable = true)
    private void cleanstands$shouldShowName(ArmorStand stand, double distance, CallbackInfoReturnable<Boolean> cir) {
        if (CleanStandsConfig.getInstance().shouldHideName(stand)) {
            cir.setReturnValue(false);
        }
    }
}
