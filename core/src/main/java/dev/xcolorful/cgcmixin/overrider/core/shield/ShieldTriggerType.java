package dev.xcolorful.cgcmixin.overrider.core.shield;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import org.jetbrains.annotations.Nullable;

/**
 * 枪械护盾触发器类型（对应上游 Arcana {@code TriggerType} 中的护盾触发器）。
 * <p>
 * {@link #ON_SHIELD_BLOCK} 是 {@link #ON_SHIELD_BLOCK_BULLET} 与 {@link #ON_SHIELD_BLOCK_VANILLA}
 * 的上位触发器；{@link #ON_SHIELD_DISABLED} 对应斧类破盾；
 * {@link #ON_SHIELD_BREAK} 为 CGC 适配新增：护盾耐久因格挡耗尽时触发。
 */
@NeedHumanReview
@PureAiGenerated
public enum ShieldTriggerType {
    ON_SHIELD_BLOCK_BULLET,
    ON_SHIELD_BLOCK_VANILLA,
    ON_SHIELD_BLOCK,
    ON_SHIELD_DISABLED,
    ON_SHIELD_BREAK;

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable ShieldTriggerType fromString(String value) {
        if (value == null) {
            return null;
        }
        for (ShieldTriggerType type : values()) {
            if (type.name().equalsIgnoreCase(value)) {
                return type;
            }
        }
        return null;
    }

    /**
     * @param concrete 实际触发的事件类型
     * @return 监听本类型时是否应接收该实际触发类型
     */
    @NeedHumanReview
    @PureAiGenerated
    public boolean matches(ShieldTriggerType concrete) {
        if (this == ON_SHIELD_BLOCK) {
            return concrete == ON_SHIELD_BLOCK_BULLET || concrete == ON_SHIELD_BLOCK_VANILLA;
        }
        return this == concrete;
    }
}
