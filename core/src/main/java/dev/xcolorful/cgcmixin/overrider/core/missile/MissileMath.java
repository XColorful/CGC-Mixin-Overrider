package dev.xcolorful.cgcmixin.overrider.core.missile;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * F09 导弹制导使用的角度与方向计算（对应上游 MissileManager 的数学辅助函数），
 * 同时供客户端 TV/无人机相机复用。
 */
@NeedHumanReview
@PureAiGenerated
public final class MissileMath {

    private MissileMath() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static double angleBetweenRad(Vec3 v1, Vec3 v2) {
        if (v1.lengthSqr() < 0.001 || v2.lengthSqr() < 0.001) {
            return 0.0;
        }
        Vec3 n1 = v1.normalize();
        Vec3 n2 = v2.normalize();
        double dot = Mth.clamp(n1.dot(n2), -1.0, 1.0);
        return Math.acos(dot);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static double degToRad(double degrees) {
        return degrees * Math.PI / 180.0;
    }

    /**
     * 将世界方向向量转换为相机 yaw/pitch（与上游 vecToYawPitch 一致）。
     *
     * @return {@code [yaw, pitch]}
     */
    @NeedHumanReview
    @PureAiGenerated
    public static float[] vecToYawPitch(Vec3 direction) {
        double x = direction.x;
        double y = direction.y;
        double z = direction.z;
        double horizontalLength = Math.sqrt(x * x + z * z);
        if (horizontalLength < 0.001) {
            float pitchDeg = y > 0 ? -90.0f : 90.0f;
            return new float[] {0.0f, pitchDeg};
        }
        double yawRad = Math.atan2(-x, z);
        double length = Math.sqrt(x * x + y * y + z * z);
        double pitchRad = Math.asin(Mth.clamp(y / length, -1.0, 1.0));
        float pitchDeg = (float) Math.toDegrees(pitchRad);
        float yawDeg = (float) Math.toDegrees(yawRad);
        if (yawDeg > 180.0f) {
            yawDeg -= 360.0f;
        } else if (yawDeg < -180.0f) {
            yawDeg += 360.0f;
        }
        return new float[] {yawDeg, -pitchDeg};
    }

    /**
     * 相机 pitch/yaw 转方向向量（与上游 calculateViewVector 一致）。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static Vec3 calculateViewVector(float xRot, float yRot) {
        float f = xRot * ((float) Math.PI / 180.0f);
        float f1 = -yRot * ((float) Math.PI / 180.0f);
        float f2 = Mth.cos(f1);
        float f3 = Mth.sin(f1);
        float f4 = Mth.cos(f);
        float f5 = Mth.sin(f);
        return new Vec3(f3 * f4, -f5, f2 * f4);
    }

    /**
     * 固定视线方向（对应上游 Entity.getFixedLookAngle 对子弹的适配）。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static Vec3 fixedLookAngle(float xRot, float yRot) {
        double xRotRad = Math.toRadians(xRot);
        double yRotRad = Math.toRadians(yRot);
        double y = Math.sin(xRotRad);
        double horizontal = Math.cos(xRotRad);
        double x = Math.sin(yRotRad) * horizontal;
        double z = Math.cos(yRotRad) * horizontal;
        return new Vec3(x, y, z);
    }

    /**
     * 球面插值，用于 TV 相机偏转钳制。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static Vec3 slerp(Vec3 start, Vec3 end, double t) {
        double dot = Mth.clamp(start.dot(end), -1.0, 1.0);
        double theta = Math.acos(dot);
        double sinTheta = Math.sin(theta);
        if (sinTheta < 1.0e-6) {
            return start.lerp(end, t).normalize();
        }
        double weightStart = Math.sin((1.0 - t) * theta) / sinTheta;
        double weightEnd = Math.sin(t * theta) / sinTheta;
        return start.scale(weightStart).add(end.scale(weightEnd)).normalize();
    }
}
