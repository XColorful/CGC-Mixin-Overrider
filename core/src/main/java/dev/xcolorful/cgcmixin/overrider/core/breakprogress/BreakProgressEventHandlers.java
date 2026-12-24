package dev.xcolorful.cgcmixin.overrider.core.breakprogress;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.event.EventType;
import dev.xcolorful.customgun.core.api.event.ICustomEventRegister;

/**
 * 注册方块破坏进度相关的 CGC 事件处理器。
 */
@NeedHumanReview
@PureAiGenerated
public final class BreakProgressEventHandlers {

    private BreakProgressEventHandlers() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void registerAll(ICustomEventRegister register) {
        register.register(BreakProgressTickHandler.get(), EventType.SERVER_TICK_EVENT);
    }
}
