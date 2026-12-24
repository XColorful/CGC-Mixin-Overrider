package dev.xcolorful.cgcmixin.overrider.core.extras;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import org.jetbrains.annotations.Nullable;

/**
 * 对应扩展数据 {@code missile.flight_profile_type}。
 */
@NeedHumanReview
@PureAiGenerated
public enum FlightProfileType {
    PURE_PURSUIT,
    HEIGHT_OFFSET_PURE_PURSUIT,
    PROPORTIONAL_NAVIGATION,
    TOP_ATTACK;

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable FlightProfileType fromString(String value) {
        return switch (value) {
            case "pure_pursuit" -> PURE_PURSUIT;
            case "height_offset_pure_pursuit" -> HEIGHT_OFFSET_PURE_PURSUIT;
            case "proportional_navigation" -> PROPORTIONAL_NAVIGATION;
            case "top_attack" -> TOP_ATTACK;
            default -> null;
        };
    }
}
