package org.lts.cleanstands.render;

import net.minecraft.core.Direction;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class FaceCullingTest {
    private static final float NO_MARGIN = 0.0F;

    private static Vector3fc v(float x, float y, float z) {
        return new Vector3f(x, y, z);
    }

    private static Vector3fc[] southFace() {
        return new Vector3fc[]{v(0, 1, 1), v(0, 0, 1), v(1, 0, 1), v(1, 1, 1)};
    }

    private static Vector3fc[] northFace() {
        return new Vector3fc[]{v(1, 1, 0), v(1, 0, 0), v(0, 0, 0), v(0, 1, 0)};
    }

    private static boolean back(Vector3fc[] quad, Direction direction, float x, float y, float z, boolean mirrored, float thresholdSq) {
        return FaceCulling.isBackFacing(quad[0], quad[1], quad[2], quad[3], direction, x, y, z, mirrored, thresholdSq);
    }

    @Test
    public void testFaceTowardsCameraIsKept() {
        assertFalse(back(southFace(), Direction.SOUTH, 0.5F, 0.5F, 5.0F, false, NO_MARGIN));
        assertFalse(back(northFace(), Direction.NORTH, 0.5F, 0.5F, -5.0F, false, NO_MARGIN));
    }

    @Test
    public void testFaceAwayFromCameraIsSkipped() {
        assertTrue(back(southFace(), Direction.SOUTH, 0.5F, 0.5F, -5.0F, false, NO_MARGIN));
        assertTrue(back(northFace(), Direction.NORTH, 0.5F, 0.5F, 5.0F, false, NO_MARGIN));
    }

    @Test
    public void testMarginKeepsFacesNearTheirPlane() {
        float marginSq = 0.25F * 0.25F;
        assertFalse(back(southFace(), Direction.SOUTH, 0.5F, 0.5F, 0.9F, false, marginSq), "0.1 behind the plane is inside the margin");
        assertTrue(back(southFace(), Direction.SOUTH, 0.5F, 0.5F, 0.5F, false, marginSq), "0.5 behind the plane is culled");
    }

    @Test
    public void testMirroredPoseFlipsTheTest() {
        assertTrue(back(southFace(), Direction.SOUTH, 0.5F, 0.5F, 5.0F, true, NO_MARGIN));
        assertFalse(back(southFace(), Direction.SOUTH, 0.5F, 0.5F, -5.0F, true, NO_MARGIN));
    }

    @Test
    public void testWindingThatDisagreesWithDirectionIsNeverCulled() {
        assertFalse(back(southFace(), Direction.NORTH, 0.5F, 0.5F, -5.0F, false, NO_MARGIN));
        assertFalse(back(southFace(), Direction.NORTH, 0.5F, 0.5F, 5.0F, false, NO_MARGIN));
    }

    @Test
    public void testDegenerateQuadIsKept() {
        Vector3fc point = v(0, 0, 0);
        assertFalse(FaceCulling.isBackFacing(point, point, point, point, Direction.UP, 0, -5, 0, false, NO_MARGIN));
    }

    @Test
    public void testSideFacesOfACube() {
        Vector3fc[] east = {v(1, 1, 1), v(1, 0, 1), v(1, 0, 0), v(1, 1, 0)};
        Vector3fc[] up = {v(0, 1, 0), v(0, 1, 1), v(1, 1, 1), v(1, 1, 0)};
        assertTrue(back(east, Direction.EAST, -3.0F, 0.5F, 0.5F, false, NO_MARGIN));
        assertFalse(back(east, Direction.EAST, 4.0F, 0.5F, 0.5F, false, NO_MARGIN));
        assertTrue(back(up, Direction.UP, 0.5F, -3.0F, 0.5F, false, NO_MARGIN));
        assertFalse(back(up, Direction.UP, 0.5F, 4.0F, 0.5F, false, NO_MARGIN));
    }
}
