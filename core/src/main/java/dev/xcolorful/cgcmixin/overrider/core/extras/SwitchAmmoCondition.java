package dev.xcolorful.cgcmixin.overrider.core.extras;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import org.jetbrains.annotations.Nullable;

/**
 * 对应扩展数据 {@code switch_ammo_condition}。
 */
@NeedHumanReview
@PureAiGenerated
public enum SwitchAmmoCondition {
    NONE,
    NOT_FULL,
    EMPTY;

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable SwitchAmmoCondition fromString(String value) {
        return switch (value) {
            case "none" -> NONE;
            case "not_full" -> NOT_FULL;
            case "empty" -> EMPTY;
            default -> null;
        };
    }
}
