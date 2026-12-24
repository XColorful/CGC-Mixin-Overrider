package dev.xcolorful.cgcmixin.overrider.core.paint;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.event.EventPriority;
import dev.xcolorful.customgun.core.api.event.EventType;
import dev.xcolorful.customgun.core.api.event.IEvent;
import dev.xcolorful.customgun.core.api.event.IEventHandler;
import dev.xcolorful.customgun.core.api.event.IEventRegister;
import dev.xcolorful.customgun.core.api.event.IServerPlayerTickEvent;
import net.minecraft.server.level.ServerPlayer;

/**
 * F20 服务端玩家 tick 钩子：为当前主手枪械确保存在涂装目标 UUID
 * （对应上游 {@code PlayerListener} 中每 tick 的 {@code GunExtras.checkUUID}）。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F20 涂装系统：玩家 tick 维护主手枪械 UUID"})
public final class PaintServerEventHandlers implements IEventHandler {

    private static final PaintServerEventHandlers INSTANCE = new PaintServerEventHandlers();

    private PaintServerEventHandlers() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void registerAll(IEventRegister register) {
        register.register(INSTANCE, EventType.SERVER_PLAYER_TICK_EVENT, EventPriority.NORMAL, false);
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public String getEventHandlerName() {
        return "cgcmoverrider-paint-server";
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void handleEvent(EventType eventType, IEvent event) {
        if (eventType == EventType.SERVER_PLAYER_TICK_EVENT && event instanceof IServerPlayerTickEvent tickEvent) {
            ServerPlayer player = tickEvent.getServerPlayer();
            if (player != null && PaintUuidService.ensureGunUuid(player.getMainHandItem())) {
                player.getInventory().setChanged();
                player.containerMenu.broadcastChanges();
            }
        } else {
            onReceiveWrongEvent(eventType);
        }
    }
}
