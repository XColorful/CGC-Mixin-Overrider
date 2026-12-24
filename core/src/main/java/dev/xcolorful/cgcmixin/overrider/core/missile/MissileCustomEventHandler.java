package dev.xcolorful.cgcmixin.overrider.core.missile;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.common.ILogicalSideOnly;
import dev.xcolorful.customgun.core.api.event.CustomEventType;
import dev.xcolorful.customgun.core.api.event.ICustomEvent;
import dev.xcolorful.customgun.core.api.event.ICustomEventHandler;
import dev.xcolorful.customgun.core.api.event.gun.GunFireEvent;
import net.minecraft.server.level.ServerPlayer;

/**
 * F09 CGC 自定义事件处理：在服务端 {@code GUN_FIRE_EVENT} 上执行导弹必须锁定/TV 引导互斥校验。
 */
@NeedHumanReview
@PureAiGenerated
public final class MissileCustomEventHandler implements ICustomEventHandler {

    private static final MissileCustomEventHandler INSTANCE = new MissileCustomEventHandler();

    private MissileCustomEventHandler() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static MissileCustomEventHandler get() {
        return INSTANCE;
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public String getEventHandlerName() {
        return "cgcmoverrider-missile-fire";
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void handleEvent(CustomEventType eventType, ICustomEvent event) {
        if (eventType != CustomEventType.GUN_FIRE_EVENT) {
            onReceiveWrongEvent(eventType);
            return;
        }
        if (!(event instanceof GunFireEvent fireEvent)) {
            return;
        }
        if (event instanceof ILogicalSideOnly side && side.getLogicalSide().isClient()) {
            return;
        }
        if (fireEvent.getLivingShooter() instanceof ServerPlayer player) {
            MissileManager.onGunFire(player, fireEvent.getGunItem(), fireEvent);
        }
    }
}
