package org.lts.cleanstands.render;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.ViewArea;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;

import java.util.List;

public final class SectionVisibility {
    static final int MAX_SECTIONS_PER_AXIS = 3;
    private static final boolean REPLACED_SECTION_RENDERER = FabricLoader.getInstance().isModLoaded("sodium");

    private static final BlockPos.MutableBlockPos CURSOR = new BlockPos.MutableBlockPos();
    private static int generation;
    private static int visibleCount;

    private SectionVisibility() {
    }

    public static void onFrustumApplied(List<SectionRenderDispatcher.RenderSection> visible) {
        int stamp = ++generation;
        for (int i = 0, size = visible.size(); i < size; i++) {
            ((VisibilityStamp) visible.get(i)).cleanstands$setStamp(stamp);
        }
        visibleCount = visible.size();
    }

    public static void onSectionsCleared() {
        generation++;
        visibleCount = 0;
    }

    public static boolean isActive() {
        return !REPLACED_SECTION_RENDERER && visibleCount > 0;
    }

    public static boolean isHidden(LevelRenderer renderer, AABB box) {
        if (!isActive()) {
            return false;
        }
        ViewArea area = renderer.viewArea();
        if (area == null) {
            return false;
        }
        int minX = SectionPos.blockToSectionCoord(Mth.floor(box.minX));
        int minY = SectionPos.blockToSectionCoord(Mth.floor(box.minY));
        int minZ = SectionPos.blockToSectionCoord(Mth.floor(box.minZ));
        int maxX = SectionPos.blockToSectionCoord(Mth.floor(box.maxX));
        int maxY = SectionPos.blockToSectionCoord(Mth.floor(box.maxY));
        int maxZ = SectionPos.blockToSectionCoord(Mth.floor(box.maxZ));
        if (!spansFewSections(minX, maxX) || !spansFewSections(minY, maxY) || !spansFewSections(minZ, maxZ)) {
            return false;
        }
        int stamp = generation;
        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    SectionRenderDispatcher.RenderSection section = area.getRenderSectionAt(
                            CURSOR.set(SectionPos.sectionToBlockCoord(x), SectionPos.sectionToBlockCoord(y), SectionPos.sectionToBlockCoord(z)));
                    if (section == null || section.getSectionNode() != SectionPos.asLong(x, y, z)) {
                        return false;
                    }
                    if (((VisibilityStamp) section).cleanstands$stamp() == stamp) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    static boolean spansFewSections(int min, int max) {
        return max >= min && max - min < MAX_SECTIONS_PER_AXIS;
    }

    public interface VisibilityStamp {
        int cleanstands$stamp();

        void cleanstands$setStamp(int stamp);
    }
}
