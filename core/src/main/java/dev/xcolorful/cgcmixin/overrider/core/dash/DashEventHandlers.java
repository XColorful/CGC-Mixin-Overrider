package dev.xcolorful.cgcmixin.overrider.core.dash;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.event.EventType;
import dev.xcolorful.customgun.core.api.event.ICustomEventRegister;

/**
 * 注册冲刺相关的 CGC 事件处理器。
 */
@NeedHumanReview
@PureAiGenerated
public final class DashEventHandlers {

    private DashEventHandlers() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void registerAll(ICustomEventRegister register) {
        register.register(DashTickHandler.get(), EventType.SERVER_TICK_EVENT);
    }
}
