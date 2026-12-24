package dev.xcolorful.cgcmixin.overrider.core.action;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.common.ILogicalSideOnly;
import dev.xcolorful.customgun.core.api.event.CustomEventType;
import dev.xcolorful.customgun.core.api.event.EventPriority;
import dev.xcolorful.customgun.core.api.event.ICustomEvent;
import dev.xcolorful.customgun.core.api.event.ICustomEventHandler;
import dev.xcolorful.customgun.core.api.event.ICustomEventRegister;
import dev.xcolorful.customgun.core.api.event.gun.GunFireEvent;
import dev.xcolorful.customgun.core.api.event.shooter.ILivingShooterEvent;
import dev.xcolorful.customgun.core.api.event.shooter.ShooterFireEvent;
import dev.xcolorful.customgun.core.api.event.shooter.ShooterInspectEvent;
import dev.xcolorful.customgun.core.api.event.shooter.ShooterReloadEvent;
import dev.xcolorful.customgun.core.api.event.shooter.ShooterSwitchAimEvent;
import net.minecraft.server.level.ServerPlayer;

/**
 * F15 服务端权威动作锁事件拦截：在 CGC 的射击/瞄准/换弹/检视事件触发时，
 * 根据 {@link ActionLockManager} 的锁状态取消对应动作。
 * <p>
 * 客户端侧同步由客户端输入拦截与 {@code ClientActionLockState} 处理；本处理器只处理服务端逻辑侧事件。
 */
@NeedHumanReview
@PureAiGenerated
public final class ActionLockEventHandlers implements ICustomEventHandler {

    private static final ActionLockEventHandlers INSTANCE = new ActionLockEventHandlers();

    private ActionLockEventHandlers() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static ActionLockEventHandlers get() {
        return INSTANCE;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void registerAll(ICustomEventRegister register) {
        register.register(INSTANCE, CustomEventType.SHOOTER_FIRE_EVENT, EventPriority.HIGHEST, false);
        register.register(INSTANCE, CustomEventType.GUN_FIRE_EVENT, EventPriority.HIGHEST, false);
        register.register(INSTANCE, CustomEventType.SHOOTER_SWITCH_AIM_EVENT, EventPriority.HIGHEST, false);
        register.register(INSTANCE, CustomEventType.SHOOTER_RELOAD_EVENT, EventPriority.HIGHEST, false);
        register.register(INSTANCE, CustomEventType.SHOOTER_INSPECT_EVENT, EventPriority.HIGHEST, false);
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public String getEventHandlerName() {
        return "cgcmoverrider-action-lock";
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void handleEvent(CustomEventType type, ICustomEvent event) {
        if (event instanceof ILogicalSideOnly side && side.getLogicalSide().isClient()) {
            return;
        }
        if (!(event instanceof ILivingShooterEvent shooterEvent)
                || !(shooterEvent.getLivingShooter() instanceof ServerPlayer player)) {
            return;
        }
        switch (type) {
            case SHOOTER_FIRE_EVENT, GUN_FIRE_EVENT -> {
                if (event instanceof ShooterFireEvent || event instanceof GunFireEvent) {
                    if (isFireLocked(player)) {
                        event.setCanceled(true);
                    }
                }
            }
            case SHOOTER_SWITCH_AIM_EVENT -> {
                if (event instanceof ShooterSwitchAimEvent aimEvent
                        && aimEvent.getIsAiming()
                        && ActionLockManager.shouldCancel(player, ActionLockAction.AIM)) {
                    aimEvent.setCanceled(true);
                }
            }
            case SHOOTER_RELOAD_EVENT -> {
                if (event instanceof ShooterReloadEvent
                        && ActionLockManager.shouldCancel(player, ActionLockAction.RELOAD)) {
                    event.setCanceled(true);
                }
            }
            case SHOOTER_INSPECT_EVENT -> {
                if (event instanceof ShooterInspectEvent
                        && ActionLockManager.shouldCancel(player, ActionLockAction.INSPECT)) {
                    event.setCanceled(true);
                }
            }
            default -> {
            }
        }
    }

    private static boolean isFireLocked(ServerPlayer player) {
        return ActionLockManager.shouldCancel(player, ActionLockAction.FIRE)
                || ActionLockManager.shouldCancel(player, ActionLockAction.SHOOT_KEY)
                || ActionLockManager.shouldCancel(player, ActionLockAction.MISSILE_FIRE);
    }
}
