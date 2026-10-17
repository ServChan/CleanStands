package org.lts.cleanstands.mixin;

import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.item.ItemStack;
import org.lts.cleanstands.render.ItemModelCache;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(ItemFrame.class)
public abstract class ItemFrameMixin implements ItemModelCache.Holder {
    @Unique
    private ItemStackRenderState cleanstands$cachedItem;
    @Unique
    private ItemStack cleanstands$cachedStack;
    @Unique
    private int cleanstands$cachedGeneration;
    @Unique
    private long cleanstands$cachedAt;

    @Override
    public ItemStackRenderState cleanstands$cachedItem() {
        return cleanstands$cachedItem;
    }

    @Override
    public ItemStack cleanstands$cachedStack() {
        return cleanstands$cachedStack;
    }

    @Override
    public int cleanstands$cachedGeneration() {
        return cleanstands$cachedGeneration;
    }

    @Override
    public long cleanstands$cachedAt() {
        return cleanstands$cachedAt;
    }

    @Override
    public void cleanstands$store(ItemStackRenderState item, ItemStack stack, int generation, long at) {
        cleanstands$cachedItem = item;
        cleanstands$cachedStack = stack;
        cleanstands$cachedGeneration = generation;
        cleanstands$cachedAt = at;
    }
}
