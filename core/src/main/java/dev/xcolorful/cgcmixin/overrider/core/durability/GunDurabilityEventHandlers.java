package dev.xcolorful.cgcmixin.overrider.core.durability;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.event.CustomEventType;
import dev.xcolorful.customgun.core.api.event.EventType;
import dev.xcolorful.customgun.core.api.event.ICustomEventRegister;

/**
 * 注册枪械耐久相关的 CGC 事件处理器。
 */
@NeedHumanReview
@PureAiGenerated
public final class GunDurabilityEventHandlers {

    private GunDurabilityEventHandlers() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void registerAll(ICustomEventRegister register) {
        GunDurabilityTickHandler tickHandler = GunDurabilityTickHandler.get();
        register.register(tickHandler, EventType.SERVER_TICK_EVENT);
        register.register(tickHandler, EventType.SERVER_PLAYER_TICK_EVENT);

        GunDurabilityFireHandler fireHandler = GunDurabilityFireHandler.get();
        register.register(fireHandler, CustomEventType.SHOOTER_FIRE_EVENT);
        register.register(fireHandler, CustomEventType.GUN_FIRE_EVENT);
    }
}
