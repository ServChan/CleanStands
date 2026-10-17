package org.lts.cleanstands.render;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.phys.AABB;
import org.lts.cleanstands.CleanStandsConfig;
import org.lts.cleanstands.ItemFrameBudgetManager;

public final class EntityCulling {
    private static final double NAME_TAG_DISTANCE_SQ = 64.0 * 64.0;
    private static final double BOX_MARGIN = 0.5;

    private EntityCulling() {
    }

    public static boolean keep(LevelRenderer renderer, Entity entity, double cameraX, double cameraY, double cameraZ) {
        if (entity instanceof ItemFrame frame) {
            return keepFrame(renderer, frame);
        }
        if (entity instanceof ArmorStand stand) {
            return keepStand(renderer, stand, cameraX, cameraY, cameraZ);
        }
        return true;
    }

    private static boolean keepFrame(LevelRenderer renderer, ItemFrame frame) {
        CleanStandsConfig config = CleanStandsConfig.getInstance();
        if (config.cullsHiddenFrames()
                && !ItemFrameBudgetManager.isInteractionTarget(frame)
                && !Minecraft.getInstance().shouldEntityAppearGlowing(frame)
                && SectionVisibility.isHidden(renderer, cullingBox(frame))) {
            RenderStats.framesOccluded++;
            return false;
        }
        RenderStats.framesDrawn++;
        return true;
    }

    private static boolean keepStand(LevelRenderer renderer, ArmorStand stand, double cameraX, double cameraY, double cameraZ) {
        CleanStandsConfig config = CleanStandsConfig.getInstance();
        if (!config.cullsHiddenStands()
                || Minecraft.getInstance().shouldEntityAppearGlowing(stand)
                || !SectionVisibility.isHidden(renderer, cullingBox(stand))) {
            RenderStats.standsDrawn++;
            return true;
        }
        if (config.showsStandNameTag(stand) && !stand.isDiscrete()
                && stand.distanceToSqr(cameraX, cameraY, cameraZ) < NAME_TAG_DISTANCE_SQ) {
            ((OcclusionMark) stand).cleanstands$markOccluded(RenderStats.frame);
            RenderStats.standsDrawn++;
            return true;
        }
        RenderStats.standsOccluded++;
        return false;
    }

    private static AABB cullingBox(Entity entity) {
        return entity.getBoundingBox().inflate(BOX_MARGIN);
    }

    public static boolean wasOccluded(ArmorStand stand) {
        return ((OcclusionMark) stand).cleanstands$occludedFrame() == RenderStats.frame;
    }

    public interface OcclusionMark {
        int cleanstands$occludedFrame();

        void cleanstands$markOccluded(int frame);
    }
}
