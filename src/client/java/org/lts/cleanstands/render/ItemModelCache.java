package org.lts.cleanstands.render;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.renderer.entity.state.ItemFrameRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.util.Util;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.lts.cleanstands.CleanStandsConfig;

public final class ItemModelCache {
    static final long REFRESH_MILLIS = 1000L;

    private static int generation;

    private ItemModelCache() {
    }

    public static void invalidate() {
        generation++;
    }

    public static void resolve(ItemModelResolver resolver, ItemStackRenderState output, ItemStack stack,
                               ItemDisplayContext context, Entity entity, ItemFrameRenderState state, Operation<Void> original) {
        if (!CleanStandsConfig.getInstance().cachesItemModels() || !(entity instanceof Holder holder)) {
            original.call(resolver, output, stack, context, entity);
            return;
        }
        long now = Util.getMillis();
        ItemStackRenderState cached = holder.cleanstands$cachedItem();
        if (cached != null
                && holder.cleanstands$cachedStack() == stack
                && holder.cleanstands$cachedGeneration() == generation
                && isFresh(holder.cleanstands$cachedAt(), now)) {
            ((StateAccess) state).cleanstands$setItem(cached);
            RenderStats.itemReused++;
            return;
        }
        original.call(resolver, output, stack, context, entity);
        RenderStats.itemBuilt++;
        if (output.isAnimated()) {
            holder.cleanstands$store(null, null, generation, now);
        } else {
            holder.cleanstands$store(output, stack, generation, now);
        }
    }

    static boolean isFresh(long cachedAt, long now) {
        long age = now - cachedAt;
        return age >= 0 && age < REFRESH_MILLIS;
    }

    public interface Holder {
        ItemStackRenderState cleanstands$cachedItem();

        ItemStack cleanstands$cachedStack();

        int cleanstands$cachedGeneration();

        long cleanstands$cachedAt();

        void cleanstands$store(ItemStackRenderState item, ItemStack stack, int generation, long at);
    }

    public interface StateAccess {
        void cleanstands$setItem(ItemStackRenderState item);
    }
}
