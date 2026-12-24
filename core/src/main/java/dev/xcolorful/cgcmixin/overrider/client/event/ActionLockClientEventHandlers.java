package dev.xcolorful.cgcmixin.overrider.client.event;

import dev.xcolorful.cgcmixin.overrider.client.input.ClientActionLockState;
import dev.xcolorful.cgcmixin.overrider.core.action.ActionLockAction;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.CustomGunClient;
import dev.xcolorful.customgun.client.api.entity.shooter.ILocalShooterGetter;
import dev.xcolorful.customgun.client.api.event.IClientTickEvent;
import dev.xcolorful.customgun.client.api.event.IInputKeyEvent;
import dev.xcolorful.customgun.client.api.event.IMouseButtonEvent;
import dev.xcolorful.customgun.client.api.event.IMouseScrollingEvent;
import dev.xcolorful.customgun.client.api.input.IInputKeyManager;
import dev.xcolorful.customgun.client.api.input.IInputKeySubManager;
import dev.xcolorful.customgun.client.api.input.InputAction;
import dev.xcolorful.customgun.client.api.minecraft.input.CustomInputKey;
import dev.xcolorful.customgun.client.api.minecraft.input.ICustomInputKey;
import dev.xcolorful.customgun.client.input.InputKey;
import dev.xcolorful.customgun.core.api.event.EventPriority;
import dev.xcolorful.customgun.core.api.event.EventType;
import dev.xcolorful.customgun.core.api.event.IEvent;
import dev.xcolorful.customgun.core.api.event.IEventHandler;
import dev.xcolorful.customgun.core.api.event.IEventRegister;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

/**
 * F15 客户端锁状态执行：
 * <ul>
 *     <li>每 tick 根据 {@link ClientActionLockState} 强制退出疾跑/瞄准（{@code ICClientTickEvent}）；</li>
 *     <li>通过 CGC {@code client/api/input} 的事件接口取消被锁定的按键/鼠标/滚轮输入；</li>
 *     <li>锁定 {@code ZOOM}/{@code INVENTORY} 时拦截滚轮。</li>
 * </ul>
 * CGC 当前输入管理器不检查事件取消状态，真正的本地操作拦截由 {@code LocalShooter*LockMixin} 与
 * 原版输入 Mixin 双保险完成；这里同时取消事件以便其它监听者感知。
 */
@NeedHumanReview
@PureAiGenerated
public final class ActionLockClientEventHandlers implements IEventHandler {

    private static final ActionLockClientEventHandlers INSTANCE = new ActionLockClientEventHandlers();

    private ActionLockClientEventHandlers() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void registerAll(IEventRegister register) {
        register.register(INSTANCE, EventType.CLIENT_TICK_EVENT, EventPriority.NORMAL, false);
        register.register(INSTANCE, EventType.INPUT_KEY_EVENT, EventPriority.HIGHEST, false);
        register.register(INSTANCE, EventType.MOUSE_BUTTON_EVENT, EventPriority.HIGHEST, false);
        register.register(INSTANCE, EventType.MOUSE_SCROLLING_EVENT, EventPriority.HIGHEST, false);
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public String getEventHandlerName() {
        return "cgcmoverrider-client-action-lock";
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
            case INPUT_KEY_EVENT -> {
                if (event instanceof IInputKeyEvent keyEvent) {
                    onKeyInput(keyEvent);
                }
            }
            case MOUSE_BUTTON_EVENT -> {
                if (event instanceof IMouseButtonEvent mouseEvent) {
                    onMouseInput(mouseEvent);
                }
            }
            case MOUSE_SCROLLING_EVENT -> {
                if (event instanceof IMouseScrollingEvent scrollEvent) {
                    onMouseScrolling(scrollEvent);
                }
            }
            default -> onReceiveWrongEvent(eventType);
        }
    }

    private static void onClientTick() {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null) {
            return;
        }
        if (ClientActionLockState.isLocked(ActionLockAction.SPRINT)) {
            mc.options.keySprint.setDown(false);
            if (player.isSprinting()) {
                player.setSprinting(false);
            }
        }
        if (ClientActionLockState.isLocked(ActionLockAction.AIM)
                && ILocalShooterGetter.fromLocalPlayer(player).cgc$isAim()) {
            ILocalShooterGetter.fromLocalPlayer(player).cgc$aim(false);
        }
    }

    private static void onKeyInput(IInputKeyEvent event) {
        if (!isPressOrRepeat(event.getAction())) {
            return;
        }
        IInputKeyManager manager = CustomGunClient.getInputKeyManager();
        if (manager == null) {
            return;
        }
        for (IInputKeySubManager subManager : manager.getSubManagers()) {
            if (!(subManager instanceof InputKey inputKey)) {
                continue;
            }
            if (!isLockedFor(inputKey.getKey())) {
                continue;
            }
            if (subManager.getKeyMapping().matches(event.getKeyEvent())) {
                event.setCanceled(true);
                return;
            }
        }
    }

    private static void onMouseInput(IMouseButtonEvent event) {
        if (!isPressOrRepeat(event.getAction())) {
            return;
        }
        IInputKeyManager manager = CustomGunClient.getInputKeyManager();
        if (manager == null) {
            return;
        }
        for (IInputKeySubManager subManager : manager.getSubManagers()) {
            if (!(subManager instanceof InputKey inputKey)) {
                continue;
            }
            if (!isLockedFor(inputKey.getKey())) {
                continue;
            }
            if (subManager.getKeyMapping().matchesMouse(event.getMouseButtonEvent())) {
                event.setCanceled(true);
                return;
            }
        }
    }

    private static void onMouseScrolling(IMouseScrollingEvent event) {
        if (ClientActionLockState.isLocked(ActionLockAction.ZOOM)
                || ClientActionLockState.isLocked(ActionLockAction.INVENTORY)) {
            event.setCanceled(true);
        }
    }

    private static boolean isLockedFor(ICustomInputKey key) {
        if (!(key instanceof CustomInputKey customKey)) {
            return false;
        }
        return switch (customKey) {
            case SHOOT -> ClientActionLockState.isLocked(ActionLockAction.FIRE)
                    || ClientActionLockState.isLocked(ActionLockAction.SHOOT_KEY);
            case AIM -> ClientActionLockState.isLocked(ActionLockAction.AIM);
            case RELOAD -> ClientActionLockState.isLocked(ActionLockAction.RELOAD);
            case INSPECT -> ClientActionLockState.isLocked(ActionLockAction.INSPECT);
            case ZOOM -> ClientActionLockState.isLocked(ActionLockAction.ZOOM);
            case INTERACT, REFIT -> ClientActionLockState.isLocked(ActionLockAction.INVENTORY);
            default -> false;
        };
    }

    private static boolean isPressOrRepeat(int action) {
        try {
            InputAction inputAction = InputAction.of(action);
            return inputAction == InputAction.PRESS || inputAction == InputAction.REPEAT;
        } catch (IllegalArgumentException ignored) {
            return false;
        }
    }
}
