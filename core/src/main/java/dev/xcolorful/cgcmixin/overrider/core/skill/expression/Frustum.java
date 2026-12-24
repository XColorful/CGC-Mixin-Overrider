package dev.xcolorful.cgcmixin.overrider.core.skill.expression;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.world.phys.Vec3;

/**
 * 固定视角锥体判定（对应上游 {@code Frustum}），供 {@code fixed_pos} 选择器过滤实体。
 */
@NeedHumanReview
@PureAiGenerated
public final class Frustum {

    private final Vec3 pos;
    private final double halfHeight;
    private final double halfWidth;
    private final Vec3 look;
    private final Vec3 right;
    private final Vec3 up;
    private final double range;

    public Frustum(Vec3 pos, float yaw, float pitch, double fov, float aspect, double range) {
        this.pos = pos;
        double fovRad = Math.toRadians(fov);
        this.halfHeight = Math.tan(fovRad / 2.0);
        this.halfWidth = this.halfHeight * aspect;
        this.look = Vec3.directionFromRotation(pitch, yaw).normalize();
        if (Math.abs(pitch) > 89.9f) {
            double yawRad = Math.toRadians(yaw);
            this.right = new Vec3(-Math.cos(yawRad), 0.0, -Math.sin(yawRad)).normalize();
        } else {
            this.right = this.look.cross(new Vec3(0.0, 1.0, 0.0)).normalize();
        }
        this.up = this.right.cross(this.look).normalize();
        this.range = range;
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean isInFrustum(Vec3 center) {
        Vec3 v = center.subtract(this.pos);
        double z = v.dot(this.look);
        if (z < 0.0 || z > this.range) {
            return false;
        }
        double hBound = z * this.halfHeight;
        double wBound = z * this.halfWidth;
        double y = Math.abs(v.dot(this.up));
        double x = Math.abs(v.dot(this.right));
        return y <= hBound && x <= wBound;
    }
}
