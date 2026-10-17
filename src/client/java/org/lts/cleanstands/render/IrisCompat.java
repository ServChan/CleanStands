package org.lts.cleanstands.render;

import net.fabricmc.loader.api.FabricLoader;
import org.lts.cleanstands.ModLog;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

public final class IrisCompat {
    private static final ModLog LOGGER = ModLog.of("Iris");
    private static final boolean PRESENT = FabricLoader.getInstance().isModLoaded("iris");
    private static final MethodHandle SHADOW_PASS = PRESENT ? findShadowPass() : null;
    private static boolean failed;

    private IrisCompat() {
    }

    public static boolean isRenderingShadowPass() {
        if (!PRESENT) {
            return false;
        }
        if (SHADOW_PASS == null || failed) {
            return true;
        }
        try {
            return (boolean) SHADOW_PASS.invokeExact();
        } catch (Throwable failure) {
            failed = true;
            LOGGER.warn("Could not ask Iris about its shadow pass; face culling is off while Iris is loaded", failure);
            return true;
        }
    }

    private static MethodHandle findShadowPass() {
        try {
            Class<?> api = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
            MethodHandles.Lookup lookup = MethodHandles.publicLookup();
            Object instance = lookup.findStatic(api, "getInstance", MethodType.methodType(api)).invoke();
            return lookup.findVirtual(api, "isRenderingShadowPass", MethodType.methodType(boolean.class))
                    .bindTo(instance)
                    .asType(MethodType.methodType(boolean.class));
        } catch (Throwable failure) {
            LOGGER.warn("Iris is loaded but its API is unavailable; face culling is off", failure);
            return null;
        }
    }
}
