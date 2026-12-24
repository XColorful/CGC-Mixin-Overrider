package dev.xcolorful.cgcmixin.overrider.core.dash;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;

/**
 * 冲刺运动模式（对应上游 TaCZ Arcana {@code Dash.Mode}）。
 */
@NeedHumanReview
@PureAiGenerated
public enum DashMode {
    /** 沿 yaw/pitch 全向冲刺。 */
    OMNI_DIRECTIONAL,
    /** 水平冲刺，贴墙面或障碍前自动抬升。 */
    GROUND_FOLLOW,
    /** 无碰撞位移，结束时关闭 {@code noPhysics} 并清空速度。 */
    BLINK;

    @NeedHumanReview
    @PureAiGenerated
    public static DashMode fromString(String value) {
        for (DashMode mode : values()) {
            if (mode.name().equalsIgnoreCase(value)) {
                return mode;
            }
        }
        return null;
    }
}
