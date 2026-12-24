package dev.xcolorful.cgcmixin.overrider.core.action;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;

/**
 * F15 动作锁动作枚举（对应上游 {@code S2CActionLockState.Action}）。
 * <p>
 * 枚举顺序参与网络序列化（按 ordinal 传输），后续新增动作只能追加在末尾。
 */
@NeedHumanReview
@PureAiGenerated
public enum ActionLockAction {
    SPRINT,
    AIM,
    WALK,
    JUMP,
    FIRE,
    RELOAD,
    MISSILE_FIRE,
    ZOOM,
    ROTATE,
    SHOOT_KEY,
    INVENTORY,
    INSPECT,
    DROP;

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable ActionLockAction fromName(String name) {
        if (name == null) {
            return null;
        }
        try {
            return ActionLockAction.valueOf(name.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }
}
