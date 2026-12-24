package dev.xcolorful.cgcmixin.overrider.core.rotation;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;

/**
 * F12/F14 技能配置中的旋转范围描述（对应上游 {@code RotationSpec}）。
 * <p>
 * {@code yawReference} 为 {@code CURRENT} 或 {@code FIXED}；{@code pitchReference} 为
 * {@code CURRENT}、{@code HORIZONTAL} 或 {@code FIXED}。旋转范围在应用时解析为
 * {@link RotationLimit} 并交给 {@link RotationManager}。
 */
@NeedHumanReview
@PureAiGenerated
public record RotationSpec(
        double yawMin,
        double yawMax,
        double pitchMin,
        double pitchMax,
        String yawReference,
        String pitchReference,
        double yawCenter,
        double pitchCenter,
        boolean releaseOnMove,
        boolean releaseOnPoseChange,
        boolean releaseOnItemChange
) {

    public RotationSpec {
        for (double value : new double[] {yawMin, yawMax, pitchMin, pitchMax, yawCenter, pitchCenter}) {
            if (!Double.isFinite(value)) {
                throw new IllegalArgumentException("rotation angles must be finite");
            }
        }
        if (yawMin < -180 || yawMax > 180 || yawMin > yawMax
                || pitchMin < -180 || pitchMax > 180 || pitchMin > pitchMax) {
            throw new IllegalArgumentException("rotation bounds invalid");
        }
        if (!"CURRENT".equals(yawReference) && !"FIXED".equals(yawReference)) {
            throw new IllegalArgumentException("yawReference must be CURRENT or FIXED");
        }
        if (!"CURRENT".equals(pitchReference) && !"HORIZONTAL".equals(pitchReference)
                && !"FIXED".equals(pitchReference)) {
            throw new IllegalArgumentException("pitchReference must be CURRENT, HORIZONTAL or FIXED");
        }
        if (Math.abs(pitchCenter) > 90) {
            throw new IllegalArgumentException("pitchCenter must be within -90..90");
        }
    }

    /**
     * 以当前水平视角为参考的默认范围（当前偏航 ±yawRange，俯仰在给定区间内）。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static RotationSpec centered(double yawMin, double yawMax, double pitchMin, double pitchMax) {
        return new RotationSpec(yawMin, yawMax, pitchMin, pitchMax,
                "CURRENT", "HORIZONTAL", 0.0, 0.0, false, false, false);
    }
}
