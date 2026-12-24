package dev.xcolorful.cgcmixin.overrider.core.durability;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.event.CustomEventType;
import dev.xcolorful.customgun.core.api.event.ICustomEvent;
import dev.xcolorful.customgun.core.api.event.ICustomEventHandler;
import dev.xcolorful.customgun.core.api.event.gun.GunFireEvent;
import dev.xcolorful.customgun.core.api.event.shooter.ShooterFireEvent;

/**
 * 开火事件处理器：损坏时拦截开火；每次成功射击按 {@code damage_probability} 扣除枪械耐久。
 * <p>
 * 客户端侧事件不处理，由服务端权威计算并同步物品 NBT。
 */
@NeedHumanReview
@PureAiGenerated
public final class GunDurabilityFireHandler implements ICustomEventHandler {

    private static final GunDurabilityFireHandler INSTANCE = new GunDurabilityFireHandler();

    private GunDurabilityFireHandler() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static GunDurabilityFireHandler get() {
        return INSTANCE;
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public String getEventHandlerName() {
        return "cgcmoverrider-durability-fire";
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void handleEvent(CustomEventType eventType, ICustomEvent event) {
        switch (eventType) {
            case SHOOTER_FIRE_EVENT -> {
                if (event instanceof ShooterFireEvent fireEvent
                        && fireEvent.getLogicalSide().isServer()
                        && !GunDurabilityManager.isNotBroken(fireEvent.getGunItem())) {
                    fireEvent.setCanceled(true);
                }
            }
            case GUN_FIRE_EVENT -> {
                if (event instanceof GunFireEvent fireEvent && fireEvent.getLogicalSide().isServer()) {
                    if (!GunDurabilityManager.isNotBroken(fireEvent.getGunItem())) {
                        fireEvent.setCanceled(true);
                        return;
                    }
                    if (!fireEvent.isCanceled()) {
                        GunDurabilityManager.damageByShot(fireEvent.getGunItem(), fireEvent.getLivingShooter());
                    }
                }
            }
            default -> onReceiveWrongEvent(eventType);
        }
    }
}
