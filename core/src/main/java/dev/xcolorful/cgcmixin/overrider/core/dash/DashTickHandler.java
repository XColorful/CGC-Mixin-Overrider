package dev.xcolorful.cgcmixin.overrider.core.dash;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.event.EventType;
import dev.xcolorful.customgun.core.api.event.IEvent;
import dev.xcolorful.customgun.core.api.event.IEventHandler;

/**
 * 服务端 tick 处理器：通过 CGC {@code IServerTickEvent} 推进冲刺与冷却。
 */
@NeedHumanReview
@PureAiGenerated
public final class DashTickHandler implements IEventHandler {

    private static final DashTickHandler INSTANCE = new DashTickHandler();

    private DashTickHandler() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static DashTickHandler get() {
        return INSTANCE;
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public String getEventHandlerName() {
        return "cgcmoverrider-dash";
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void handleEvent(EventType eventType, IEvent event) {
        if (eventType == EventType.SERVER_TICK_EVENT) {
            DashManager.onServerTick();
        } else {
            onReceiveWrongEvent(eventType);
        }
    }
}
