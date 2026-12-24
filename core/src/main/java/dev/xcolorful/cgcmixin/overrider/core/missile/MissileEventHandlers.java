package dev.xcolorful.cgcmixin.overrider.core.missile;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.bullet.BulletEvent;
import dev.xcolorful.cgcmixin.overrider.core.bullet.BulletTriggerType;
import dev.xcolorful.cgcmixin.overrider.core.event.OverriderEventBus;
import dev.xcolorful.customgun.core.api.event.CustomEventType;
import dev.xcolorful.customgun.core.api.event.EventPriority;
import dev.xcolorful.customgun.core.api.event.EventType;
import dev.xcolorful.customgun.core.api.event.ICustomEventRegister;

/**
 * F09 事件注册入口：GUN_FIRE_EVENT、玩家 tick/重生/切维度与服务端子弹丢弃事件。
 */
@NeedHumanReview
@PureAiGenerated
public final class MissileEventHandlers {

    private static boolean registered;

    private MissileEventHandlers() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void registerAll(ICustomEventRegister register) {
        if (registered) {
            return;
        }
        registered = true;
        register.register(MissileCustomEventHandler.get(), CustomEventType.GUN_FIRE_EVENT,
                EventPriority.HIGHEST, false);
        MissileTickHandler tickHandler = MissileTickHandler.get();
        register.register(tickHandler, EventType.SERVER_PLAYER_TICK_EVENT, EventPriority.NORMAL, false);
        register.register(tickHandler, EventType.PLAYER_RESPAWN_EVENT, EventPriority.NORMAL, false);
        register.register(tickHandler, EventType.ENTITY_TRAVEL_DIMENSION_EVENT, EventPriority.NORMAL, false);
        OverriderEventBus.subscribe(BulletEvent.class, MissileEventHandlers::onBulletEvent);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void onBulletEvent(BulletEvent event) {
        if (event.matches(BulletTriggerType.ON_BULLET_DISCARD)) {
            MissileManager.onMissileDiscarded(event.getBullet());
        }
    }
}
