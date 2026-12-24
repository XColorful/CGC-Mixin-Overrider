package dev.xcolorful.cgcmixin.overrider.core.breakprogress;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.event.EventType;
import dev.xcolorful.customgun.core.api.event.IEvent;
import dev.xcolorful.customgun.core.api.event.IEventHandler;

/**
 * 服务端 tick 处理器：通过 CGC {@code IServerTickEvent} 推进方块破坏进度的超时清理。
 */
@NeedHumanReview
@PureAiGenerated
public final class BreakProgressTickHandler implements IEventHandler {

    private static final BreakProgressTickHandler INSTANCE = new BreakProgressTickHandler();

    private BreakProgressTickHandler() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static BreakProgressTickHandler get() {
        return INSTANCE;
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public String getEventHandlerName() {
        return "cgcmoverrider-break-progress";
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void handleEvent(EventType eventType, IEvent event) {
        if (eventType == EventType.SERVER_TICK_EVENT) {
            BreakProgressManager.onServerTick();
        } else {
            onReceiveWrongEvent(eventType);
        }
    }
}
