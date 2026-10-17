package org.lts.cleanstands.mixin;

import net.minecraft.client.renderer.entity.state.ItemFrameRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import org.lts.cleanstands.render.ItemModelCache;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(ItemFrameRenderState.class)
public abstract class ItemFrameRenderStateMixin implements ItemModelCache.StateAccess {
    @Shadow
    @Final
    @Mutable
    public ItemStackRenderState item;

    @Override
    public void cleanstands$setItem(ItemStackRenderState item) {
        this.item = item;
    }
}
