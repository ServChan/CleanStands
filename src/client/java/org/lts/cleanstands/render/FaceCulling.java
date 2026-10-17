package org.lts.cleanstands.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.Direction;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public final class FaceCulling {
    static final float MARGIN_BLOCKS = 0.25F;

    private static final Matrix4f INVERSE = new Matrix4f();
    private static final Vector3f SCALE = new Vector3f();

    private static boolean mainPass;
    private static PoseStack.Pose preparedPose;
    private static boolean usable;
    private static boolean mirrored;
    private static float cameraX;
    private static float cameraY;
    private static float cameraZ;
    private static float thresholdSq;
    private static RenderType blockModelType;

    private FaceCulling() {
    }

    public static void beginMainPass(boolean enabled) {
        mainPass = enabled && !IrisCompat.isRenderingShadowPass();
        preparedPose = null;
    }

    public static void endMainPass() {
        mainPass = false;
        preparedPose = null;
        blockModelType = null;
    }

    public static boolean skipItemQuad(PoseStack.Pose pose, BakedQuad quad) {
        return mainPass && skip(pose, quad, quad.materialInfo().itemRenderType());
    }

    public static void setBlockModelType(RenderType renderType) {
        blockModelType = renderType;
    }

    public static boolean skipBlockModelQuad(PoseStack.Pose pose, BakedQuad quad) {
        RenderType renderType = blockModelType;
        return mainPass && renderType != null && skip(pose, quad, renderType);
    }

    private static boolean skip(PoseStack.Pose pose, BakedQuad quad, RenderType renderType) {
        if (renderType.hasBlending() || !renderType.pipeline().isCull()) {
            return false;
        }
        if (pose != preparedPose) {
            prepare(pose);
        }
        if (!usable) {
            return false;
        }
        RenderStats.quadsChecked++;
        if (isBackFacing(quad.position0(), quad.position1(), quad.position2(), quad.position3(), quad.direction(),
                cameraX, cameraY, cameraZ, mirrored, thresholdSq)) {
            RenderStats.quadsCulled++;
            return true;
        }
        return false;
    }

    private static void prepare(PoseStack.Pose pose) {
        preparedPose = pose;
        usable = false;
        Matrix4f matrix = pose.pose();
        if (matrix.m03() != 0.0F || matrix.m13() != 0.0F || matrix.m23() != 0.0F || matrix.m33() != 1.0F) {
            return;
        }
        float determinant = matrix.determinant3x3();
        if (!(Math.abs(determinant) > 1.0E-12F)) {
            return;
        }
        matrix.invertAffine(INVERSE);
        matrix.getScale(SCALE);
        float minScale = Math.min(SCALE.x, Math.min(SCALE.y, SCALE.z));
        if (!(minScale > 1.0E-6F)) {
            return;
        }
        cameraX = INVERSE.m30();
        cameraY = INVERSE.m31();
        cameraZ = INVERSE.m32();
        mirrored = determinant < 0.0F;
        float threshold = MARGIN_BLOCKS / minScale;
        thresholdSq = threshold * threshold;
        usable = Float.isFinite(cameraX) && Float.isFinite(cameraY) && Float.isFinite(cameraZ) && Float.isFinite(thresholdSq);
    }

    static boolean isBackFacing(Vector3fc p0, Vector3fc p1, Vector3fc p2, Vector3fc p3, Direction direction,
                                float cameraX, float cameraY, float cameraZ, boolean mirrored, float thresholdSq) {
        float ax = p2.x() - p0.x();
        float ay = p2.y() - p0.y();
        float az = p2.z() - p0.z();
        float bx = p3.x() - p1.x();
        float by = p3.y() - p1.y();
        float bz = p3.z() - p1.z();
        float nx = ay * bz - az * by;
        float ny = az * bx - ax * bz;
        float nz = ax * by - ay * bx;
        if (nx * direction.getStepX() + ny * direction.getStepY() + nz * direction.getStepZ() <= 0.0F) {
            return false;
        }
        float side = nx * (cameraX - p0.x()) + ny * (cameraY - p0.y()) + nz * (cameraZ - p0.z());
        if (mirrored) {
            side = -side;
        }
        if (side >= 0.0F) {
            return false;
        }
        return side * side > thresholdSq * (nx * nx + ny * ny + nz * nz);
    }
}
