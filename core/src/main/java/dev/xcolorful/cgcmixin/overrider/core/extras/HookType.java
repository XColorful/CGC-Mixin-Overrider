package dev.xcolorful.cgcmixin.overrider.core.extras;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import org.jetbrains.annotations.Nullable;

/**
 * 对应扩展数据 {@code hook.type}。
 */
@NeedHumanReview
@PureAiGenerated
public enum HookType {
    PULLING,
    CHASING,
    CONVERGING;

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable HookType fromString(String value) {
        return switch (value) {
            case "pulling" -> PULLING;
            case "chasing" -> CHASING;
            case "converging" -> CONVERGING;
            default -> null;
        };
    }
}
