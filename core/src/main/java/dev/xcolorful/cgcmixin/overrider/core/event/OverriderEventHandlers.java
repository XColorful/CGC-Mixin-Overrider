package dev.xcolorful.cgcmixin.overrider.core.event;

import dev.xcolorful.cgcmixin.overrider.core.action.ActionLockManager;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.network.OverriderSyncService;
import dev.xcolorful.cgcmixin.overrider.core.script.GunModifierCacheEventHandler;
import dev.xcolorful.cgcmixin.overrider.core.signal.SignalManager;
import dev.xcolorful.customgun.core.api.event.CustomEventType;
import dev.xcolorful.customgun.core.api.event.EventType;
import dev.xcolorful.customgun.core.api.event.ICustomEventRegister;
import dev.xcolorful.customgun.core.api.event.IEntityTravelDimensionEvent;
import dev.xcolorful.customgun.core.api.event.IEvent;
import dev.xcolorful.customgun.core.api.event.IEventHandler;
import dev.xcolorful.customgun.core.api.event.IEventRegister;
import dev.xcolorful.customgun.core.api.event.IPlayerRespawnEvent;
import net.minecraft.server.level.ServerPlayer;

/**
 * 通过 CGC 模组事件接口注册的服务端生命周期处理：
 * 信号过期清理、重生/切换维度后重新下发配置与玩家扩展数据。
 * <p>
 * 登录/登出与配置重载事件 CGC 尚未提供对应封装，由 forge-compat / forgeclient 平台层订阅。
 */
@NeedHumanReview
@PureAiGenerated
public final class OverriderEventHandlers implements IEventHandler {

    private static final OverriderEventHandlers INSTANCE = new OverriderEventHandlers();

    private OverriderEventHandlers() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void registerAll(IEventRegister register) {
        register.register(INSTANCE, EventType.SERVER_TICK_EVENT);
        register.register(INSTANCE, EventType.PLAYER_RESPAWN_EVENT);
        register.register(INSTANCE, EventType.ENTITY_TRAVEL_DIMENSION_EVENT);
        if (register instanceof ICustomEventRegister customRegister) {
            customRegister.register(GunModifierCacheEventHandler.get(), CustomEventType.SHOOTER_GUN_MODIFIER_CACHE_EVENT);
        }
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public String getEventHandlerName() {
        return "cgcmoverrider";
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void handleEvent(EventType eventType, IEvent event) {
        switch (eventType) {
            case SERVER_TICK_EVENT -> {
                SignalManager.onServerTick();
                ActionLockManager.onServerTick();
            }
            case PLAYER_RESPAWN_EVENT -> {
                if (event instanceof IPlayerRespawnEvent respawnEvent && respawnEvent.getEntity() instanceof ServerPlayer player) {
                    ActionLockManager.reinitialize(player);
                    OverriderSyncService.syncPlayer(player);
                }
            }
            case ENTITY_TRAVEL_DIMENSION_EVENT -> {
                if (event instanceof IEntityTravelDimensionEvent travelEvent && travelEvent.getEntity() instanceof ServerPlayer player) {
                    ActionLockManager.reinitialize(player);
                    OverriderSyncService.syncPlayer(player);
                }
            }
            default -> {
            }
        }
    }
}
