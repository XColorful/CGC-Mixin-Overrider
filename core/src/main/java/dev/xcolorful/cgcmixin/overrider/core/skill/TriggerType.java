package dev.xcolorful.cgcmixin.overrider.core.skill;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 技能触发类型（对应上游 {@code TriggerType}）。
 * <p>
 * 在保留上游枚举名与可逆/上位类型语义的基础上，额外提供 {@code ON_RELOAD} 上位类型与
 * {@code DEFLECT}/{@code ON_SHIELD_BREAK} 别名解析，便于技能 YAML 使用更直观的名称。
 */
@NeedHumanReview
@PureAiGenerated
public enum TriggerType {
    ON_MAIN_HAND(true),
    ON_SHOOT(false),
    ON_HIT_ENTITY(false),
    ON_HIT_BLOCK(false),
    ON_CROUCH(true),
    ON_STAND(true),
    ON_CRAWL(true),
    ON_HIT_BY_TARGET(false),

    ON_BULLET_EXPLOSION_HIT_ENTITY(false),
    ON_BULLET_EXPLOSION_KILL_ENTITY(false),
    ON_KILL_ENTITY(false),
    ON_HOT_BAR(true),
    ON_OFF_HAND(true),
    ON_STOP_MOVE(true),
    ON_STOP_SPRINT(true),
    ON_MOVE(true),
    ON_SPRINT(true),
    ON_PRE_RELOAD(false),
    ON_POST_RELOAD(false),
    ON_AIM(true),

    ON_SWITCH_FIREMODE(false),
    ON_MELEE_ATTACK(false),
    ON_MELEE_HIT(false),
    ON_ACTION_1(false),
    ON_ACTION_2(false),
    ON_ACTION_3(false),
    ON_ACTION_4(false),

    ON_BULLET_DISCARD(false),

    ON_SWITCH_TO_GUN(true),
    ON_SWITCH_TO_UNDER_BARREL(true),
    ON_SWITCH_AMMO(false),
    ON_JUMP(false),
    ON_BULLET_SPAWN(false),

    ON_SIGNAL(false),

    ON_ZOOM_CHANGE(false),
    ON_AUTO_SHOOT(true),
    ON_BURST_SHOOT(true),
    ON_LOCKING_TARGET(true),
    ON_COMPLETE_LOCKING_TARGET(false),
    ON_PLAYER_TICK(false),

    ON_CLICK(false),
    ON_CHANGE_ATTACHMENT(false),

    ON_HURT(false),
    ON_DEATH(false),

    ON_INSPECT(false),

    ON_SWITCH_FLASHLIGHT(false),
    ON_SWITCH_LASER(false),
    ON_MELEE_KILL(false),

    ON_HOOK_ATTACH_BLOCK(false),
    ON_HOOK_ATTACH_ENTITY(false),
    ON_HOOK_DETACH_BLOCK(false),
    ON_HOOK_DETACH_ENTITY(false),

    ON_BULLET_PENETRATE(false),
    ON_BULLET_DEFLECT(false),
    ON_WHEEL_SCROLL(false),

    ON_BULLET_HIT(false, List.of(ON_HIT_ENTITY, ON_HIT_BLOCK, ON_BULLET_EXPLOSION_HIT_ENTITY)),

    ON_SHIELD_BLOCK_BULLET(false),
    ON_SHIELD_BLOCK_VANILLA(false),
    ON_SHIELD_BLOCK(false, List.of(ON_SHIELD_BLOCK_BULLET, ON_SHIELD_BLOCK_VANILLA)),
    ON_SHIELD_DISABLED(false),
    ON_SHIELD_BREAK(false),

    ON_CHARGE(true),

    /** 服务端切弹请求，在普通换弹/切弹前置检查之前触发。 */
    REQUEST_CHANGE_AMMO(false),

    /** 上游未单独定义的聚合触发：同时覆盖进服/离服换弹阶段。 */
    ON_RELOAD(false, List.of(ON_PRE_RELOAD, ON_POST_RELOAD));

    private static final Map<String, TriggerType> BY_NAME = new HashMap<>();
    private static final Map<TriggerType, List<TriggerType>> SUPER_TYPES = new HashMap<>();

    static {
        for (TriggerType type : values()) {
            BY_NAME.put(type.name().toUpperCase(Locale.ROOT), type);
        }
        BY_NAME.put("DEFLECT", ON_BULLET_DEFLECT);
        for (TriggerType candidate : values()) {
            if (candidate.subTypes == null) {
                continue;
            }
            for (TriggerType subType : candidate.subTypes) {
                SUPER_TYPES.computeIfAbsent(subType, key -> new ArrayList<>()).add(candidate);
            }
        }
    }

    private final boolean reversible;
    private final @Nullable List<TriggerType> subTypes;

    TriggerType(boolean reversible) {
        this(reversible, null);
    }

    TriggerType(boolean reversible, @Nullable List<TriggerType> subTypes) {
        this.reversible = reversible;
        this.subTypes = subTypes == null ? null : Collections.unmodifiableList(subTypes);
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean isReversible() {
        return this.reversible;
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable List<TriggerType> getSubTypes() {
        return this.subTypes;
    }

    @NeedHumanReview
    @PureAiGenerated
    public List<TriggerType> getSuperTypes() {
        return SUPER_TYPES.getOrDefault(this, List.of());
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable TriggerType fromString(@Nullable String name) {
        if (name == null) {
            return null;
        }
        return BY_NAME.get(name.trim().toUpperCase(Locale.ROOT));
    }
}
