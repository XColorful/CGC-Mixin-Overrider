package dev.xcolorful.cgcmixin.overrider.core.camera;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.event.EventPriority;
import dev.xcolorful.customgun.core.api.event.EventType;
import dev.xcolorful.customgun.core.api.event.IEntityTravelDimensionEvent;
import dev.xcolorful.customgun.core.api.event.IEvent;
import dev.xcolorful.customgun.core.api.event.IEventHandler;
import dev.xcolorful.customgun.core.api.event.IEventRegister;
import dev.xcolorful.customgun.core.api.event.IPlayerRespawnEvent;
import net.minecraft.server.level.ServerPlayer;

/**
 * F17 服务端事件接入：驱动 {@link CameraViewStateManager} 的会话过期/实体校验与重生/切维度清理。
 */
@NeedHumanReview
@PureAiGenerated
public final class CameraEventHandlers implements IEventHandler {

    private static final CameraEventHandlers INSTANCE = new CameraEventHandlers();

    private CameraEventHandlers() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void registerAll(IEventRegister register) {
        register.register(INSTANCE, EventType.SERVER_TICK_EVENT, EventPriority.NORMAL, false);
        register.register(INSTANCE, EventType.PLAYER_RESPAWN_EVENT, EventPriority.NORMAL, false);
        register.register(INSTANCE, EventType.ENTITY_TRAVEL_DIMENSION_EVENT, EventPriority.NORMAL, false);
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public String getEventHandlerName() {
        return "cgcmoverrider-camera";
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void handleEvent(EventType eventType, IEvent event) {
        switch (eventType) {
            case SERVER_TICK_EVENT -> CameraViewStateManager.onServerTick();
            case PLAYER_RESPAWN_EVENT -> {
                if (event instanceof IPlayerRespawnEvent respawnEvent
                        && respawnEvent.getEntity() instanceof ServerPlayer player) {
                    CameraViewStateManager.clear(player);
                }
            }
            case ENTITY_TRAVEL_DIMENSION_EVENT -> {
                if (event instanceof IEntityTravelDimensionEvent travelEvent
                        && travelEvent.getEntity() instanceof ServerPlayer player) {
                    CameraViewStateManager.clear(player);
                }
            }
            default -> {
            }
        }
    }
}
