package dev.xcolorful.cgcmixin.overrider.core.rotation;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;

/**
 * 一段解析后的视角旋转限制（对应上游 {@code RotationLimit}）。
 * <p>
 * {@code yawCenter} 为当前参考偏航，{@code yawMin}/{@code yawMax} 为相对该中心的偏航偏移；
 * {@code pitchMin}/{@code pitchMax} 为绝对俯仰范围（-90..90）。
 */
@NeedHumanReview
@PureAiGenerated
public record RotationLimit(double yawCenter, double yawMin, double yawMax, double pitchMin, double pitchMax) {

    public RotationLimit {
        for (double value : new double[] {yawCenter, yawMin, yawMax, pitchMin, pitchMax}) {
            if (!Double.isFinite(value)) {
                throw new IllegalArgumentException("nonfinite limit");
            }
        }
        if (yawMin < -180 || yawMax > 180 || yawMin > yawMax
                || pitchMin < -90 || pitchMax > 90 || pitchMin > pitchMax) {
            throw new IllegalArgumentException("invalid limit");
        }
    }
}
