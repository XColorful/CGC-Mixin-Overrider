package dev.xcolorful.cgcmixin.overrider.client.event;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtrasNbt;
import dev.xcolorful.customgun.client.api.entity.shooter.ILocalShooterGetter;
import dev.xcolorful.customgun.client.api.event.IMouseScrollingEvent;
import dev.xcolorful.customgun.core.api.event.EventPriority;
import dev.xcolorful.customgun.core.api.event.EventType;
import dev.xcolorful.customgun.core.api.event.IEvent;
import dev.xcolorful.customgun.core.api.event.IEventHandler;
import dev.xcolorful.customgun.core.api.event.IEventRegister;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

/**
 * F11 客户端行为开关事件处理：瞄准期间按枪械 {@code extras.disable_scroll_on_aim}
 * 拦截滚轮（防止同时切换倍镜/快捷栏）。
 */
@NeedHumanReview
@PureAiGenerated
public final class GunExtrasClientEventHandlers implements IEventHandler {

    private static final GunExtrasClientEventHandlers INSTANCE = new GunExtrasClientEventHandlers();

    private GunExtrasClientEventHandlers() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void registerAll(IEventRegister register) {
        register.register(INSTANCE, EventType.MOUSE_SCROLLING_EVENT, EventPriority.HIGHEST, false);
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public String getEventHandlerName() {
        return "cgcmoverrider-client-gun-extras";
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void handleEvent(EventType eventType, IEvent event) {
        if (eventType != EventType.MOUSE_SCROLLING_EVENT || !(event instanceof IMouseScrollingEvent scrollEvent)) {
            onReceiveWrongEvent(eventType);
            return;
        }
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null
                || !GunExtrasNbt.shouldDisableScrollOnAim(player.getMainHandItem())
                || !ILocalShooterGetter.fromLocalPlayer(player).cgc$isAim()) {
            return;
        }
        scrollEvent.setCanceled(true);
    }
}
