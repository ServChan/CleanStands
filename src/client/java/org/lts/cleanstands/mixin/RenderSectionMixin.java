package org.lts.cleanstands.mixin;

import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import org.lts.cleanstands.render.SectionVisibility;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(SectionRenderDispatcher.RenderSection.class)
public abstract class RenderSectionMixin implements SectionVisibility.VisibilityStamp {
    @Unique
    private int cleanstands$stamp;

    @Override
    public int cleanstands$stamp() {
        return cleanstands$stamp;
    }

    @Override
    public void cleanstands$setStamp(int stamp) {
        cleanstands$stamp = stamp;
    }
}
