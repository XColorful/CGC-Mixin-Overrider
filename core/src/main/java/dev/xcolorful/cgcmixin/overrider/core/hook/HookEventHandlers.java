package dev.xcolorful.cgcmixin.overrider.core.hook;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.event.CustomEventType;
import dev.xcolorful.customgun.core.api.event.EventPriority;
import dev.xcolorful.customgun.core.api.event.EventType;
import dev.xcolorful.customgun.core.api.event.ICustomEventRegister;

/**
 * 注册钩爪相关的 CGC 事件处理器。
 */
@NeedHumanReview
@PureAiGenerated
public final class HookEventHandlers {

    private HookEventHandlers() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void registerAll(ICustomEventRegister register) {
        HookProjectileEventHandler handler = HookProjectileEventHandler.get();
        register.register(handler, CustomEventType.PROJECTILE_HIT_ENTITY_EVENT, EventPriority.HIGHEST, false);
        register.register(handler, CustomEventType.PROJECTILE_HIT_BLOCK_EVENT, EventPriority.HIGHEST, false);
        register.register(HookTickHandler.get(), EventType.SERVER_TICK_EVENT);
    }
}
