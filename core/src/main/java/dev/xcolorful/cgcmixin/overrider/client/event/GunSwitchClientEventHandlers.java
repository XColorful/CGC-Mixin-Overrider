package dev.xcolorful.cgcmixin.overrider.client.event;

import dev.xcolorful.cgcmixin.overrider.client.input.ClientGunSwitchState;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.api.entity.shooter.ILocalShooterGetter;
import dev.xcolorful.customgun.client.api.event.IClientTickEvent;
import dev.xcolorful.customgun.core.api.event.EventPriority;
import dev.xcolorful.customgun.core.api.event.EventType;
import dev.xcolorful.customgun.core.api.event.IEvent;
import dev.xcolorful.customgun.core.api.event.IEventHandler;
import dev.xcolorful.customgun.core.api.event.IEventRegister;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

/**
 * F03/F04 客户端 tick 处理：驱动切弹后的重切枪与下挂动画锁定计时。
 * <p>
 * 按键输入由 {@code client.input.gun.*Key}（CGC {@code InputKey}）处理；
 * 这里只负责 tick 状态推进，不取消事件、不干预 F15 动作锁与 F11 滚轮处理。
 */
@NeedHumanReview
@PureAiGenerated
public final class GunSwitchClientEventHandlers implements IEventHandler {

    private static final GunSwitchClientEventHandlers INSTANCE = new GunSwitchClientEventHandlers();

    private GunSwitchClientEventHandlers() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void registerAll(IEventRegister register) {
        register.register(INSTANCE, EventType.CLIENT_TICK_EVENT, EventPriority.NORMAL, false);
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public String getEventHandlerName() {
        return "cgcmoverrider-client-gun-switch";
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void handleEvent(EventType eventType, IEvent event) {
        switch (eventType) {
            case CLIENT_TICK_EVENT -> {
                if (event instanceof IClientTickEvent) {
                    onClientTick();
                }
            }
            default -> onReceiveWrongEvent(eventType);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void onClientTick() {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        ClientGunSwitchState.tick(player);
        if (player != null && ClientGunSwitchState.isLocked()
                && ILocalShooterGetter.fromLocalPlayer(player).cgc$isAim()) {
            ILocalShooterGetter.fromLocalPlayer(player).cgc$aim(false);
        }
    }
}
