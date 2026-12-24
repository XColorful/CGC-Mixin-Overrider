package dev.xcolorful.cgcmixin.overrider.core.durability;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.event.EventType;
import dev.xcolorful.customgun.core.api.event.IEvent;
import dev.xcolorful.customgun.core.api.event.IEventHandler;
import dev.xcolorful.customgun.core.api.event.IServerPlayerTickEvent;
import net.minecraft.server.level.ServerPlayer;

/**
 * 服务端 tick 处理器：推进延迟移除任务并在玩家 tick 检查主手枪械的至毁移除配置。
 */
@NeedHumanReview
@PureAiGenerated
public final class GunDurabilityTickHandler implements IEventHandler {

    private static final GunDurabilityTickHandler INSTANCE = new GunDurabilityTickHandler();

    private GunDurabilityTickHandler() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static GunDurabilityTickHandler get() {
        return INSTANCE;
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public String getEventHandlerName() {
        return "cgcmoverrider-durability-tick";
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void handleEvent(EventType eventType, IEvent event) {
        switch (eventType) {
            case SERVER_TICK_EVENT -> GunDurabilityManager.onServerTick();
            case SERVER_PLAYER_TICK_EVENT -> {
                if (event instanceof IServerPlayerTickEvent tickEvent
                        && tickEvent.getPlayer() instanceof ServerPlayer player) {
                    GunDurabilityManager.onPlayerTick(player);
                }
            }
            default -> onReceiveWrongEvent(eventType);
        }
    }
}
