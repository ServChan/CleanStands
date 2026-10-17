package org.lts.cleanstands.mixin;

import net.minecraft.network.chat.MutableComponent;
import org.lts.cleanstands.render.CachedText;
import org.lts.cleanstands.render.StableComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(MutableComponent.class)
public abstract class MutableComponentMixin implements StableComponent {
    @Unique
    private boolean cleanstands$stable;
    @Unique
    private CachedText cleanstands$text;
    @Unique
    private int cleanstands$width;
    @Unique
    private int cleanstands$widthGeneration = -1;

    @Override
    public void cleanstands$markStable() {
        cleanstands$stable = true;
    }

    @Override
    public boolean cleanstands$isStable() {
        return cleanstands$stable;
    }

    @Override
    public CachedText cleanstands$cachedText() {
        return cleanstands$text;
    }

    @Override
    public void cleanstands$setCachedText(CachedText text) {
        cleanstands$text = text;
    }

    @Override
    public int cleanstands$width() {
        return cleanstands$width;
    }

    @Override
    public int cleanstands$widthGeneration() {
        return cleanstands$widthGeneration;
    }

    @Override
    public void cleanstands$setWidth(int width, int generation) {
        cleanstands$width = width;
        cleanstands$widthGeneration = generation;
    }
}
