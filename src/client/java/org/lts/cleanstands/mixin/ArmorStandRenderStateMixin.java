package org.lts.cleanstands.mixin;

import net.minecraft.client.renderer.entity.state.ArmorStandRenderState;
import org.lts.cleanstands.render.NameOnlyState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(ArmorStandRenderState.class)
public abstract class ArmorStandRenderStateMixin implements NameOnlyState {
    @Unique
    private boolean cleanstands$nameOnly;

    @Override
    public boolean cleanstands$nameOnly() {
        return cleanstands$nameOnly;
    }

    @Override
    public void cleanstands$setNameOnly(boolean nameOnly) {
        cleanstands$nameOnly = nameOnly;
    }
}
