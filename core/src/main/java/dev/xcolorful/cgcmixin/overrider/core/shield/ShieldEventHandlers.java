package dev.xcolorful.cgcmixin.overrider.core.shield;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.event.CustomEventType;
import dev.xcolorful.customgun.core.api.event.EventType;
import dev.xcolorful.customgun.core.api.event.ICustomEventRegister;

/**
 * 注册枪械护盾相关的 CGC 事件处理器。
 */
@NeedHumanReview
@PureAiGenerated
public final class ShieldEventHandlers {

    private ShieldEventHandlers() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void registerAll(ICustomEventRegister register) {
        register.register(ShieldAttackEventHandler.get(), EventType.LIVING_ATTACK_EVENT);
        register.register(ShieldProjectileEventHandler.get(), CustomEventType.PROJECTILE_HIT_ENTITY_EVENT);
    }
}
