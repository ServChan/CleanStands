package org.lts.cleanstands;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.phys.EntityHitResult;

import java.util.Arrays;

/**
 * Prepares a stable nearest-frame allowlist on the client tick, outside of the render hooks.
 *
 * <p>The heavy work (scanning every loaded entity, ranking by distance) is throttled: it only
 * re-runs every {@link #RECOMPUTE_INTERVAL_TICKS} ticks, or immediately when the camera crosses
 * into a new block. Between recomputes the previous snapshot is reused, which is an accurate
 * enough approximation for a "keep the nearest N frames" budget and removes almost all of the
 * per-tick allocation the old implementation produced in crowded shops.</p>
 */
public final class ItemFrameBudgetManager {
    private static final int[] NO_IDS = new int[0];
    private static final int RECOMPUTE_INTERVAL_TICKS = 3;

    private static volatile Snapshot snapshot = Snapshot.DISABLED;
    /** Entity id of the item frame under the crosshair, or {@code -1}. Refreshed every tick. */
    private static volatile int targetedFrameId = -1;

    // --- Client-thread only scratch state (never touched from the render thread) ---
    private static int[] scratchIds = new int[128];
    private static double[] scratchDist = new double[128];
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

        targetedFrameId = client.hitResult instanceof EntityHitResult hitResult
                && hitResult.getEntity() instanceof ItemFrame targetedFrame
                ? targetedFrame.getId()
                : -1;

        if (config.itemFrameRenderBudget <= 0) {
            snapshot = Snapshot.DISABLED;
            lastComputedTick = Long.MIN_VALUE;
            return;
        }

        double cameraX = client.player.getX();
        double cameraY = client.player.getEyeY();
        double cameraZ = client.player.getZ();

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
        for (Entity entity : client.level.entitiesForRendering()) {
            if (!(entity instanceof ItemFrame frame)
                    || config.shouldCullItemFrameBeforeBudget(frame, cameraX, cameraY, cameraZ)) {
                continue;
            }
            if (count == scratchIds.length) {
                scratchIds = Arrays.copyOf(scratchIds, count * 2);
                scratchDist = Arrays.copyOf(scratchDist, count * 2);
            }
            scratchIds[count] = frame.getId();
            scratchDist[count] = frame.distanceToSqr(cameraX, cameraY, cameraZ);
            count++;
        }

        int budget = config.itemFrameRenderBudget;
        if (count <= budget) {
            // Every visible frame fits inside the budget, so the budget culls nothing.
            snapshot = Snapshot.DISABLED;
            return;
        }

        // Move the nearest `budget` frames to the front (partial selection sort). budget is capped
        // at 384 and is typically far smaller than `count` in the crowded case this guards against,
        // so this is cheaper and allocation-free compared to sorting the whole list.
        for (int i = 0; i < budget; i++) {
            int best = i;
            for (int j = i + 1; j < count; j++) {
                if (scratchDist[j] < scratchDist[best]
                        || (scratchDist[j] == scratchDist[best] && scratchIds[j] < scratchIds[best])) {
                    best = j;
                }
            }
            if (best != i) {
                double tmpDist = scratchDist[i];
                scratchDist[i] = scratchDist[best];
                scratchDist[best] = tmpDist;
                int tmpId = scratchIds[i];
                scratchIds[i] = scratchIds[best];
                scratchIds[best] = tmpId;
            }
        }

        int[] visibleIds = Arrays.copyOf(scratchIds, budget);
        Arrays.sort(visibleIds); // ascending, for binary-search lookups on the render thread
        snapshot = new Snapshot(true, visibleIds);
    }

    private static void reset() {
        snapshot = Snapshot.DISABLED;
        targetedFrameId = -1;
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
        return id != targetedFrameId && Arrays.binarySearch(current.visibleIds, id) < 0;
    }

    /** True when {@code frame} is the item frame currently under the player's crosshair. */
    public static boolean isInteractionTarget(ItemFrame frame) {
        int id = targetedFrameId;
        return id != -1 && id == frame.getId();
    }

    private record Snapshot(boolean active, int[] visibleIds) {
        private static final Snapshot DISABLED = new Snapshot(false, NO_IDS);
    }
}
