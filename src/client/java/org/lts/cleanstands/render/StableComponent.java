package org.lts.cleanstands.render;

import net.minecraft.network.chat.Component;

public interface StableComponent {
    void cleanstands$markStable();

    boolean cleanstands$isStable();

    CachedText cleanstands$cachedText();

    void cleanstands$setCachedText(CachedText text);

    int cleanstands$width();

    int cleanstands$widthGeneration();

    void cleanstands$setWidth(int width, int generation);

    static void markStable(Component component) {
        if (component instanceof StableComponent stable) {
            stable.cleanstands$markStable();
        }
    }
}
