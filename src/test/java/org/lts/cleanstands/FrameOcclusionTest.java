package org.lts.cleanstands;

import net.minecraft.core.Direction;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class FrameOcclusionTest {
    private static final FrameOcclusion.OpaqueCells SOLID_Z0_WALL = (x, y, z) -> z == 0;

    @Test
    public void testCameraInFrontIsNeverCulled() {
        assertFalse(FrameOcclusion.isHiddenBehindSupport(Direction.SOUTH, 0, 64, 0,
                0.5, 64.5, 4.0, (x, y, z) -> true));
    }

    @Test
    public void testCameraInsideWallLayerIsNeverCulled() {
        assertFalse(FrameOcclusion.isHiddenBehindSupport(Direction.SOUTH, 0, 64, 0,
                3.5, 64.5, 0.5, (x, y, z) -> true));
    }

    @Test
    public void testSolidWallHidesFrameFromBehind() {
        assertTrue(FrameOcclusion.isHiddenBehindSupport(Direction.SOUTH, 0, 64, 0,
                0.5, 64.5, -5.0, SOLID_Z0_WALL));
    }

    @Test
    public void testTransparentSupportKeepsFrameVisible() {
        FrameOcclusion.OpaqueCells glassSupport = (x, y, z) -> z == 0 && !(x == 0 && y == 64);
        assertFalse(FrameOcclusion.isHiddenBehindSupport(Direction.SOUTH, 0, 64, 0,
                0.5, 64.5, -5.0, glassSupport));
    }

    @Test
    public void testLonePillarKeepsProtrudingItemVisible() {
        FrameOcclusion.OpaqueCells pillar = (x, y, z) -> x == 0 && z == 0;
        assertFalse(FrameOcclusion.isHiddenBehindSupport(Direction.SOUTH, 0, 64, 0,
                0.5, 64.5, -5.0, pillar));
    }

    @Test
    public void testFloatingFixedFrameIsNeverCulled() {
        assertFalse(FrameOcclusion.isHiddenBehindSupport(Direction.SOUTH, 0, 64, 0,
                0.5, 64.5, -5.0, (x, y, z) -> false));
    }

    @Test
    public void testHoleOnTheSightLineKeepsFrameVisible() {
        FrameOcclusion.OpaqueCells holeNearFrame = (x, y, z) -> z == 0 && x != 2;
        assertFalse(FrameOcclusion.isHiddenBehindSupport(Direction.SOUTH, 0, 64, 0,
                5.5, 64.5, -5.0, holeNearFrame));

        FrameOcclusion.OpaqueCells holeFarAway = (x, y, z) -> z == 0 && x != 5;
        assertTrue(FrameOcclusion.isHiddenBehindSupport(Direction.SOUTH, 0, 64, 0,
                5.5, 64.5, -5.0, holeFarAway));
    }

    @Test
    public void testGrazingAngleIsNotCulled() {
        assertFalse(FrameOcclusion.isHiddenBehindSupport(Direction.SOUTH, 0, 64, 0,
                60.5, 64.5, -1.5, SOLID_Z0_WALL));
    }

    @Test
    public void testNorthFacingFrame() {
        FrameOcclusion.OpaqueCells wall = (x, y, z) -> z == 0;
        assertTrue(FrameOcclusion.isHiddenBehindSupport(Direction.NORTH, 0, 64, 0,
                0.5, 64.5, 6.0, wall));
        assertFalse(FrameOcclusion.isHiddenBehindSupport(Direction.NORTH, 0, 64, 0,
                0.5, 64.5, -6.0, wall));
    }

    @Test
    public void testFloorAndCeilingFrames() {
        FrameOcclusion.OpaqueCells floor = (x, y, z) -> y == 63;
        assertTrue(FrameOcclusion.isHiddenBehindSupport(Direction.UP, 0, 63, 0,
                0.5, 58.0, 0.5, floor));
        assertFalse(FrameOcclusion.isHiddenBehindSupport(Direction.UP, 0, 63, 0,
                0.5, 66.0, 0.5, floor));

        FrameOcclusion.OpaqueCells ceiling = (x, y, z) -> y == 70;
        assertTrue(FrameOcclusion.isHiddenBehindSupport(Direction.DOWN, 0, 70, 0,
                0.5, 75.0, 0.5, ceiling));
    }

    @Test
    public void testEastFacingChecksOnlyTheWallLayer() {
        Set<String> probed = new HashSet<>();
        boolean hidden = FrameOcclusion.isHiddenBehindSupport(Direction.EAST, 10, 64, 3,
                2.0, 64.5, 3.5, (x, y, z) -> {
                    probed.add(x + "," + y + "," + z);
                    return x == 10;
                });
        assertTrue(hidden);
        assertFalse(probed.isEmpty());
        assertTrue(probed.stream().allMatch(cell -> cell.startsWith("10,")));
    }
}
