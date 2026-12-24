package dev.xcolorful.cgcmixin.overrider.core.extras;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import org.jetbrains.annotations.Nullable;

/**
 * 对应扩展数据 {@code missile.guidance_type}。
 */
@NeedHumanReview
@PureAiGenerated
public enum GuidanceType {
    NONE(false),
    SEMI_ACTIVE_LASER(false),
    SEMI_ACTIVE_LASER_2(false),
    TV(true),
    DRONE(true),
    ACTIVE_RADAR(false);

    private final boolean remoteCamera;

    GuidanceType(boolean remoteCamera) {
        this.remoteCamera = remoteCamera;
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean isRemoteCamera() {
        return this.remoteCamera;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable GuidanceType fromString(String value) {
        return switch (value) {
            case "none" -> NONE;
            case "semi_active_laser" -> SEMI_ACTIVE_LASER;
            case "semi_active_laser_2" -> SEMI_ACTIVE_LASER_2;
            case "tv" -> TV;
            case "drone" -> DRONE;
            case "active_radar" -> ACTIVE_RADAR;
            default -> null;
        };
    }
}
