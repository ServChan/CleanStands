package org.lts.cleanstands;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class SignTextCullingTest {
    private static boolean frontHidden(float yRot, double camX, double camY, double camZ) {
        return SignTextCulling.isSideTurnedAway(SignTextCulling.frontNormalX(yRot), SignTextCulling.frontNormalZ(yRot),
                0.5, 0.5, 0.5, camX, camY, camZ);
    }

    private static boolean backHidden(float yRot, double camX, double camY, double camZ) {
        return SignTextCulling.isSideTurnedAway(-SignTextCulling.frontNormalX(yRot), -SignTextCulling.frontNormalZ(yRot),
                0.5, 0.5, 0.5, camX, camY, camZ);
    }

    @Test
    public void testFrontNormalMatchesVanillaFacingConvention() {
        assertEquals(0.0, SignTextCulling.frontNormalX(0f), 1e-9);
        assertEquals(1.0, SignTextCulling.frontNormalZ(0f), 1e-9);
        assertEquals(-1.0, SignTextCulling.frontNormalX(90f), 1e-9);
        assertEquals(0.0, SignTextCulling.frontNormalZ(90f), 1e-9);
    }

    @Test
    public void testCameraInFrontSkipsOnlyTheBackText() {
        assertFalse(frontHidden(0f, 0.5, 1.6, 6.0));
        assertTrue(backHidden(0f, 0.5, 1.6, 6.0));
    }

    @Test
    public void testCameraBehindSkipsOnlyTheFrontText() {
        assertTrue(frontHidden(0f, 0.5, 1.6, -6.0));
        assertFalse(backHidden(0f, 0.5, 1.6, -6.0));
    }

    @Test
    public void testRotatedSign() {
        assertTrue(frontHidden(90f, 6.0, 0.5, 0.5));
        assertFalse(frontHidden(90f, -6.0, 0.5, 0.5));
    }

    @Test
    public void testEdgeOnAndCloseCamerasKeepBothSides() {
        assertFalse(frontHidden(0f, 8.0, 0.5, 0.4));
        assertFalse(backHidden(0f, 8.0, 0.5, 0.6));
        assertFalse(frontHidden(0f, 0.5, 0.5, 0.4));
        assertFalse(frontHidden(0f, 10.0, 0.5, -1.0), "grazing views from behind keep the text");
    }

    @Test
    public void testLookingDownFromAboveBehind() {
        assertTrue(frontHidden(0f, 0.5, 3.0, -2.0));
        assertFalse(frontHidden(0f, 0.5, 12.0, -1.0), "steep views keep the text");
    }
}
