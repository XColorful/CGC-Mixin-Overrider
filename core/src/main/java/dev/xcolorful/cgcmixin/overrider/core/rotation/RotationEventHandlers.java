package dev.xcolorful.cgcmixin.overrider.core.rotation;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.event.EventPriority;
import dev.xcolorful.customgun.core.api.event.EventType;
import dev.xcolorful.customgun.core.api.event.IEntityTravelDimensionEvent;
import dev.xcolorful.customgun.core.api.event.IEvent;
import dev.xcolorful.customgun.core.api.event.IEventHandler;
import dev.xcolorful.customgun.core.api.event.IEventRegister;
import dev.xcolorful.customgun.core.api.event.IPlayerRespawnEvent;
import dev.xcolorful.customgun.core.api.event.IServerPlayerTickEvent;
import net.minecraft.server.level.ServerPlayer;

/**
 * F16 服务端事件接入：驱动 {@link RotationManager} 的过期/同步与玩家 tick 强制转向/限制钳制，
 * 在重生与切换维度时清空旋转状态。
 */
@NeedHumanReview
@PureAiGenerated
public final class RotationEventHandlers implements IEventHandler {

    private static final RotationEventHandlers INSTANCE = new RotationEventHandlers();

    private RotationEventHandlers() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void registerAll(IEventRegister register) {
        register.register(INSTANCE, EventType.SERVER_TICK_EVENT, EventPriority.NORMAL, false);
        register.register(INSTANCE, EventType.SERVER_PLAYER_TICK_EVENT, EventPriority.NORMAL, false);
        register.register(INSTANCE, EventType.PLAYER_RESPAWN_EVENT, EventPriority.NORMAL, false);
        register.register(INSTANCE, EventType.ENTITY_TRAVEL_DIMENSION_EVENT, EventPriority.NORMAL, false);
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public String getEventHandlerName() {
        return "cgcmoverrider-rotation";
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void handleEvent(EventType eventType, IEvent event) {
        switch (eventType) {
            case SERVER_TICK_EVENT -> RotationManager.onServerTick();
            case SERVER_PLAYER_TICK_EVENT -> {
                if (event instanceof IServerPlayerTickEvent tickEvent
                        && tickEvent.getPlayer() instanceof ServerPlayer player) {
                    RotationManager.onPlayerTick(player);
                }
            }
            case PLAYER_RESPAWN_EVENT -> {
                if (event instanceof IPlayerRespawnEvent respawnEvent
                        && respawnEvent.getEntity() instanceof ServerPlayer player) {
                    RotationManager.clear(player);
                }
            }
            case ENTITY_TRAVEL_DIMENSION_EVENT -> {
                if (event instanceof IEntityTravelDimensionEvent travelEvent
                        && travelEvent.getEntity() instanceof ServerPlayer player) {
                    RotationManager.clear(player);
                }
            }
            default -> {
            }
        }
    }
}
