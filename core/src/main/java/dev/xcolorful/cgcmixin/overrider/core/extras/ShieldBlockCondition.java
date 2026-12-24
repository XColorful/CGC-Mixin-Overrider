package dev.xcolorful.cgcmixin.overrider.core.extras;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import org.jetbrains.annotations.Nullable;

/**
 * 对应扩展数据 {@code shield.blocking_condition}。
 */
@NeedHumanReview
@PureAiGenerated
public enum ShieldBlockCondition {
    WHEN_AIMING,
    WHEN_NOT_AIMING,
    ALWAYS;

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable ShieldBlockCondition fromString(String value) {
        return switch (value) {
            case "when_aiming" -> WHEN_AIMING;
            case "when_not_aiming" -> WHEN_NOT_AIMING;
            case "always" -> ALWAYS;
            default -> null;
        };
    }
}
