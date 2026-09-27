package org.lts.cleanstands;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.phys.EntityHitResult;

import java.util.Arrays;

public final class ItemFrameBudgetManager {
    private static final int[] NO_IDS = new int[0];
    private static final int RECOMPUTE_INTERVAL_TICKS = 3;

    private static volatile Snapshot snapshot = Snapshot.DISABLED;

    private static volatile int targetedFrameId = -1;

    private static volatile boolean occlusionCullingAllowed = true;

    private static boolean cameraObserved;
    private static double observedCameraX;
    private static double observedCameraY;
    private static double observedCameraZ;

    private static long[] scratch = new long[128];
    private static long tickCounter;
    private static long lastComputedTick = Long.MIN_VALUE;
    private static int lastCameraBlockX = Integer.MIN_VALUE;
    private static int lastCameraBlockY = Integer.MIN_VALUE;
    private static int lastCameraBlockZ = Integer.MIN_VALUE;

    private ItemFrameBudgetManager() {
    }

    public static void update(Minecraft client) {
        CleanStandsConfig config = CleanStandsConfig.getInstance();
        if (client.level == null || client.player == null || !config.enabled || !config.optimizeItemFrames) {
            reset();
            return;
        }

        occlusionCullingAllowed = !client.player.isSpectator();
        targetedFrameId = client.hitResult instanceof EntityHitResult hitResult
                && hitResult.getEntity() instanceof ItemFrame targetedFrame
                ? targetedFrame.getId()
                : -1;

        if (config.itemFrameRenderBudget <= 0) {
            snapshot = Snapshot.DISABLED;
            lastComputedTick = Long.MIN_VALUE;
            return;
        }

        double cameraX = cameraObserved ? observedCameraX : client.player.getX();
        double cameraY = cameraObserved ? observedCameraY : client.player.getEyeY();
        double cameraZ = cameraObserved ? observedCameraZ : client.player.getZ();

        long now = tickCounter++;
        int blockX = (int) Math.floor(cameraX);
        int blockY = (int) Math.floor(cameraY);
        int blockZ = (int) Math.floor(cameraZ);
        boolean cameraMoved = blockX != lastCameraBlockX || blockY != lastCameraBlockY || blockZ != lastCameraBlockZ;
        if (!cameraMoved && lastComputedTick != Long.MIN_VALUE && now - lastComputedTick < RECOMPUTE_INTERVAL_TICKS) {
            return;
        }
        lastCameraBlockX = blockX;
        lastCameraBlockY = blockY;
        lastCameraBlockZ = blockZ;
        lastComputedTick = now;

        int count = 0;
        int newestSeenId = Integer.MIN_VALUE;
        for (Entity entity : client.level.entitiesForRendering()) {
            if (!(entity instanceof ItemFrame frame)) {
                continue;
            }
            newestSeenId = Math.max(newestSeenId, frame.getId());
            if (config.shouldCullItemFrameBeforeBudget(frame, cameraX, cameraY, cameraZ)) {
                continue;
            }
            if (count == scratch.length) {
                scratch = Arrays.copyOf(scratch, count * 2);
            }
            scratch[count++] = pack(frame.distanceToSqr(cameraX, cameraY, cameraZ), frame.getId());
        }

        int budget = config.itemFrameRenderBudget;
        if (count <= budget) {
            snapshot = Snapshot.DISABLED;
            return;
        }

        snapshot = new Snapshot(true, nearestIds(scratch, count, budget), newestSeenId);
    }

    static long pack(double distanceSq, int id) {
        return ((long) Float.floatToIntBits((float) distanceSq) << 32) | (id & 0xFFFFFFFFL);
    }

    static int[] nearestIds(long[] packed, int count, int budget) {
        Arrays.sort(packed, 0, count);
        int kept = Math.min(budget, count);
        int[] ids = new int[kept];
        for (int i = 0; i < kept; i++) {
            ids[i] = (int) packed[i];
        }
        Arrays.sort(ids);
        return ids;
    }

    public static void observeCamera(double cameraX, double cameraY, double cameraZ) {
        observedCameraX = cameraX;
        observedCameraY = cameraY;
        observedCameraZ = cameraZ;
        cameraObserved = true;
    }

    private static void reset() {
        snapshot = Snapshot.DISABLED;
        cameraObserved = false;
        targetedFrameId = -1;
        occlusionCullingAllowed = true;
        lastComputedTick = Long.MIN_VALUE;
        lastCameraBlockX = Integer.MIN_VALUE;
        lastCameraBlockY = Integer.MIN_VALUE;
        lastCameraBlockZ = Integer.MIN_VALUE;
    }

    public static boolean shouldCull(ItemFrame frame) {
        Snapshot current = snapshot;
        if (!current.active) {
            return false;
        }
        int id = frame.getId();
        return id != targetedFrameId && id <= current.newestSeenId && Arrays.binarySearch(current.visibleIds, id) < 0;
    }

    public static boolean isInteractionTarget(ItemFrame frame) {
        int id = targetedFrameId;
        return id != -1 && id == frame.getId();
    }

    public static boolean isOcclusionCullingAllowed() {
        return occlusionCullingAllowed;
    }

    private record Snapshot(boolean active, int[] visibleIds, int newestSeenId) {
        private static final Snapshot DISABLED = new Snapshot(false, NO_IDS, Integer.MIN_VALUE);
    }
}
