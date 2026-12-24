package dev.xcolorful.cgcmixin.overrider.core.bullet;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.event.CustomEventType;
import dev.xcolorful.customgun.core.api.event.EventPriority;
import dev.xcolorful.customgun.core.api.event.ICustomEventRegister;

/**
 * 注册子弹扩展弹道相关的 CGC 事件处理器。
 */
@NeedHumanReview
@PureAiGenerated
public final class BulletEventHandlers {

    private BulletEventHandlers() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void registerAll(ICustomEventRegister register) {
        BulletProjectileEventHandler handler = BulletProjectileEventHandler.get();
        register.register(handler, CustomEventType.PROJECTILE_HIT_ENTITY_EVENT, EventPriority.NORMAL, true);
        register.register(handler, CustomEventType.PROJECTILE_HIT_ENTITY_FINISH_EVENT, EventPriority.NORMAL, true);
        register.register(handler, CustomEventType.PROJECTILE_HIT_BLOCK_EVENT, EventPriority.NORMAL, true);
    }
}
