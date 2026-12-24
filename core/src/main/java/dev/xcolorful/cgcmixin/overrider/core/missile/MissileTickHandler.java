package dev.xcolorful.cgcmixin.overrider.core.missile;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.event.EventType;
import dev.xcolorful.customgun.core.api.event.IEntityTravelDimensionEvent;
import dev.xcolorful.customgun.core.api.event.IEvent;
import dev.xcolorful.customgun.core.api.event.IEventHandler;
import dev.xcolorful.customgun.core.api.event.IPlayerRespawnEvent;
import dev.xcolorful.customgun.core.api.event.IServerPlayerTickEvent;
import net.minecraft.server.level.ServerPlayer;

/**
 * F09 服务端事件处理：玩家 tick 更新锁定目标/锁定时间/必须锁定动作锁；
 * 重生与切换维度时清理玩家导弹锁定与 TV 引导状态。
 */
@NeedHumanReview
@PureAiGenerated
public final class MissileTickHandler implements IEventHandler {

    private static final MissileTickHandler INSTANCE = new MissileTickHandler();

    private MissileTickHandler() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static MissileTickHandler get() {
        return INSTANCE;
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public String getEventHandlerName() {
        return "cgcmoverrider-missile-tick";
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void handleEvent(EventType eventType, IEvent event) {
        switch (eventType) {
            case SERVER_PLAYER_TICK_EVENT -> {
                if (event instanceof IServerPlayerTickEvent tickEvent
                        && tickEvent.getPlayer() instanceof ServerPlayer player) {
                    MissileManager.onPlayerTick(player);
                }
            }
            case PLAYER_RESPAWN_EVENT -> {
                if (event instanceof IPlayerRespawnEvent respawnEvent
                        && respawnEvent.getEntity() instanceof ServerPlayer player) {
                    MissileManager.clearPlayer(player);
                }
            }
            case ENTITY_TRAVEL_DIMENSION_EVENT -> {
                if (event instanceof IEntityTravelDimensionEvent travelEvent
                        && travelEvent.getEntity() instanceof ServerPlayer player) {
                    MissileManager.clearPlayer(player);
                }
            }
            default -> onReceiveWrongEvent(eventType);
        }
    }
}
