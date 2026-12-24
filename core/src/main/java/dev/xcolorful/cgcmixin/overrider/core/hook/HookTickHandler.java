package dev.xcolorful.cgcmixin.overrider.core.hook;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.event.EventType;
import dev.xcolorful.customgun.core.api.event.IEvent;
import dev.xcolorful.customgun.core.api.event.IEventHandler;

/**
 * 服务端 tick 处理器：通过 CGC {@code IServerTickEvent} 推进 {@link HookManager} 的钩爪拉拽与断开。
 */
@NeedHumanReview
@PureAiGenerated
public final class HookTickHandler implements IEventHandler {

    private static final HookTickHandler INSTANCE = new HookTickHandler();

    private HookTickHandler() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static HookTickHandler get() {
        return INSTANCE;
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public String getEventHandlerName() {
        return "cgcmoverrider-hook-tick";
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void handleEvent(EventType eventType, IEvent event) {
        if (eventType == EventType.SERVER_TICK_EVENT) {
            HookManager.onServerTick();
        } else {
            onReceiveWrongEvent(eventType);
        }
    }
}
