package org.lts.cleanstands;

import net.minecraft.util.FormattedCharSequence;
import org.lts.cleanstands.render.CachedText;

public final class SignTextCulling {
    static final double MIN_DEPTH_BEHIND = 0.25;
    static final double MAX_LATERAL_PER_DEPTH = 2.0;

    private SignTextCulling() {
    }

    public static double frontNormalX(float yRotationDegrees) {
        return -Math.sin(Math.toRadians(yRotationDegrees));
    }

    public static double frontNormalZ(float yRotationDegrees) {
        return Math.cos(Math.toRadians(yRotationDegrees));
    }

    public static boolean isSideTurnedAway(double normalX, double normalZ,
                                           double centerX, double centerY, double centerZ,
                                           double cameraX, double cameraY, double cameraZ) {
        double dx = cameraX - centerX;
        double dy = cameraY - centerY;
        double dz = cameraZ - centerZ;
        double depthBehind = -(dx * normalX + dz * normalZ);
        if (depthBehind < MIN_DEPTH_BEHIND) {
            return false;
        }
        double lateralSq = dx * dx + dy * dy + dz * dz - depthBehind * depthBehind;
        double maxLateral = MAX_LATERAL_PER_DEPTH * depthBehind;
        return lateralSq <= maxLateral * maxLateral;
    }

    public static boolean isBlankLine(FormattedCharSequence line) {
        if (line instanceof CachedText cached) {
            return cached.isBlank();
        }
        return line == null || line.accept((index, style, codePoint) -> false);
    }
}
