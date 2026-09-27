package org.lts.cleanstands;

import net.minecraft.core.Direction;

public final class FrameOcclusion {
    static final double CONTENT_HALF_WIDTH = 1.0;
    static final double CONTENT_DEPTH = 0.5625;
    static final int MAX_CELLS_PER_AXIS = 4;

    @FunctionalInterface
    public interface OpaqueCells {
        boolean isOpaque(int x, int y, int z);
    }

    private FrameOcclusion() {
    }

    public static boolean isHiddenBehindSupport(Direction facing, int supportX, int supportY, int supportZ,
                                                double cameraX, double cameraY, double cameraZ,
                                                OpaqueCells cells) {
        Direction.Axis normal = facing.getAxis();
        int step = facing.getAxisDirection().getStep();
        int supportNormal = pick(normal, supportX, supportY, supportZ);
        double frontFace = supportNormal + (step > 0 ? 1 : 0);
        double cameraDepth = step * (pick(normal, cameraX, cameraY, cameraZ) - frontFace);
        if (cameraDepth > -1.0) {
            return false;
        }

        double spread = (CONTENT_DEPTH + 1.0) / (CONTENT_DEPTH - cameraDepth);
        Direction.Axis first = normal == Direction.Axis.X ? Direction.Axis.Y : Direction.Axis.X;
        Direction.Axis second = normal == Direction.Axis.Z ? Direction.Axis.Y : Direction.Axis.Z;

        int firstSupport = pick(first, supportX, supportY, supportZ);
        int secondSupport = pick(second, supportX, supportY, supportZ);
        double firstCamera = pick(first, cameraX, cameraY, cameraZ);
        double secondCamera = pick(second, cameraX, cameraY, cameraZ);

        double firstLow = lowerBound(firstSupport, firstCamera, spread);
        double firstHigh = upperBound(firstSupport, firstCamera, spread);
        double secondLow = lowerBound(secondSupport, secondCamera, spread);
        double secondHigh = upperBound(secondSupport, secondCamera, spread);

        int firstFrom = (int) Math.floor(firstLow);
        int firstTo = (int) Math.ceil(firstHigh) - 1;
        int secondFrom = (int) Math.floor(secondLow);
        int secondTo = (int) Math.ceil(secondHigh) - 1;
        if (firstTo - firstFrom >= MAX_CELLS_PER_AXIS || secondTo - secondFrom >= MAX_CELLS_PER_AXIS) {
            return false;
        }

        for (int a = firstFrom; a <= firstTo; a++) {
            for (int b = secondFrom; b <= secondTo; b++) {
                int x = normal == Direction.Axis.X ? supportNormal : a;
                int y = normal == Direction.Axis.Y ? supportNormal : (first == Direction.Axis.Y ? a : b);
                int z = normal == Direction.Axis.Z ? supportNormal : b;
                if (!cells.isOpaque(x, y, z)) {
                    return false;
                }
            }
        }
        return true;
    }

    private static double lowerBound(int support, double camera, double spread) {
        double contentLow = support + 0.5 - CONTENT_HALF_WIDTH;
        return Math.min(contentLow, contentLow + (camera - contentLow) * spread);
    }

    private static double upperBound(int support, double camera, double spread) {
        double contentHigh = support + 0.5 + CONTENT_HALF_WIDTH;
        return Math.max(contentHigh, contentHigh + (camera - contentHigh) * spread);
    }

    private static int pick(Direction.Axis axis, int x, int y, int z) {
        return switch (axis) {
            case X -> x;
            case Y -> y;
            case Z -> z;
        };
    }

    private static double pick(Direction.Axis axis, double x, double y, double z) {
        return switch (axis) {
            case X -> x;
            case Y -> y;
            case Z -> z;
        };
    }
}
