package org.lts.cleanstands;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.phys.EntityHitResult;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Prepares a stable nearest-frame allowlist on the client tick, outside render hooks. */
public final class ItemFrameBudgetManager {
    private static volatile Snapshot snapshot = Snapshot.disabled();

    private ItemFrameBudgetManager() {
    }

    public static void update(Minecraft client) {
        CleanStandsConfig config = CleanStandsConfig.getInstance();
        if (client.level == null || client.player == null || !config.enabled || !config.optimizeItemFrames
                || config.itemFrameRenderBudget <= 0) {
            snapshot = Snapshot.disabled();
            return;
        }

        double cameraX = client.player.getX();
        double cameraY = client.player.getEyeY();
        double cameraZ = client.player.getZ();
        List<Candidate> candidates = new ArrayList<>();
        for (Entity entity : client.level.entitiesForRendering()) {
            if (entity instanceof ItemFrame frame
                    && !config.shouldCullItemFrameBeforeBudget(frame, cameraX, cameraY, cameraZ)) {
                double distanceSquared = frame.distanceToSqr(cameraX, cameraY, cameraZ);
                candidates.add(new Candidate(frame.getId(), distanceSquared));
            }
        }

        candidates.sort(Comparator.comparingDouble(Candidate::distanceSquared).thenComparingInt(Candidate::entityId));
        int visibleCount = Math.min(config.itemFrameRenderBudget, candidates.size());
        Set<Integer> visibleIds = new HashSet<>(Math.max(16, visibleCount * 2));
        for (int i = 0; i < visibleCount; i++) {
            visibleIds.add(candidates.get(i).entityId());
        }

        if (client.hitResult instanceof EntityHitResult hitResult
                && hitResult.getEntity() instanceof ItemFrame targetedFrame) {
            visibleIds.add(targetedFrame.getId());
        }

        snapshot = new Snapshot(true, Set.copyOf(visibleIds), candidates.size(), visibleIds.size());
    }

    public static boolean shouldCull(ItemFrame frame) {
        Snapshot current = snapshot;
        return current.active() && !current.visibleIds().contains(frame.getId());
    }

    public static int candidateCount() {
        return snapshot.candidateCount();
    }

    public static int visibleCount() {
        return snapshot.visibleCount();
    }

    private record Candidate(int entityId, double distanceSquared) {
    }

    private record Snapshot(boolean active, Set<Integer> visibleIds, int candidateCount, int visibleCount) {
        private static Snapshot disabled() {
            return new Snapshot(false, Set.of(), 0, 0);
        }
    }
}
