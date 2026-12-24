package dev.xcolorful.cgcmixin.overrider.core.rotation;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;

/**
 * 一次强制转向的参数（对应上游 {@code ForceRotation} 动作）。
 * <p>
 * {@code durationTicks} 为 0 时立即转向；大于 0 时在指定 tick 数内从当前视角平滑插值到目标。
 */
@NeedHumanReview
@PureAiGenerated
public record ForceRotationSpec(float yaw, float pitch, boolean relative, int durationTicks) {

    public ForceRotationSpec {
        if (!Float.isFinite(yaw) || !Float.isFinite(pitch)) {
            throw new IllegalArgumentException("force rotation angles must be finite");
        }
        if (durationTicks < 0) {
            throw new IllegalArgumentException("durationTicks must be >= 0");
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static ForceRotationSpec instant(float yaw, float pitch, boolean relative) {
        return new ForceRotationSpec(yaw, pitch, relative, 0);
    }
}
