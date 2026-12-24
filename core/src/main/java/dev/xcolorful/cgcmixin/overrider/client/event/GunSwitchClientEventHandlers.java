package dev.xcolorful.cgcmixin.overrider.client.event;

import dev.xcolorful.cgcmixin.overrider.client.gui.SelectAmmoScreen;
import dev.xcolorful.cgcmixin.overrider.client.input.ClientGunSwitchState;
import dev.xcolorful.cgcmixin.overrider.client.input.OverriderKeyMappings;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtraAmmoResolver;
import dev.xcolorful.cgcmixin.overrider.core.network.message.C2SMessageSwitchUnderBarrel;
import dev.xcolorful.cgcmixin.overrider.core.network.message.C2SMessageToggleFlashlight;
import dev.xcolorful.cgcmixin.overrider.core.underbarrel.GunUnderBarrelResolver;
import dev.xcolorful.customgun.client.api.entity.shooter.ILocalShooterGetter;
import dev.xcolorful.customgun.client.api.event.IClientTickEvent;
import dev.xcolorful.customgun.client.api.event.IInputKeyEvent;
import dev.xcolorful.customgun.client.api.input.IKeyMapping;
import dev.xcolorful.customgun.client.api.input.InputAction;
import dev.xcolorful.customgun.client.util.ClientInputUtils;
import dev.xcolorful.customgun.core.api.event.EventPriority;
import dev.xcolorful.customgun.core.api.item.gun.IGunGetter;
import dev.xcolorful.customgun.core.api.event.EventType;
import dev.xcolorful.customgun.core.api.event.IEvent;
import dev.xcolorful.customgun.core.api.event.IEventHandler;
import dev.xcolorful.customgun.core.api.event.IEventRegister;
import dev.xcolorful.customgun.core.util.SendUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * F03/F04 客户端按键与 tick 处理：
 * <ul>
 *     <li>K 打开选弹界面，松开 K 或左键确认（松开时若界面已打开则按当前悬停弹种提交）；</li>
 *     <li>F04 的 I 键切换主枪/下挂枪（F04 接入）；</li>
 *     <li>客户端 tick 驱动切弹后的重切枪与下挂动画锁定计时。</li>
 * </ul>
 * 不取消事件、不干预 F15 动作锁与 F11 滚轮处理；界面打开时不处理游戏内按键。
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
        register.register(INSTANCE, EventType.INPUT_KEY_EVENT, EventPriority.NORMAL, false);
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
            case INPUT_KEY_EVENT -> {
                if (event instanceof IInputKeyEvent keyEvent) {
                    onKeyInput(keyEvent);
                }
            }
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
    private static void onKeyInput(IInputKeyEvent event) {
        InputAction action;
        try {
            action = InputAction.of(event.getAction());
        } catch (IllegalArgumentException ignored) {
            return;
        }
        IKeyMapping switchAmmo = OverriderKeyMappings.getSwitchAmmo();
        if (switchAmmo == null) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof SelectAmmoScreen selectAmmoScreen) {
            if (action == InputAction.RELEASE && switchAmmo.matches(event.getKeyEvent())) {
                selectAmmoScreen.confirmSelection();
            }
            return;
        }
        if (action != InputAction.PRESS || !ClientInputUtils.isGameplayFocused()) {
            return;
        }
        LocalPlayer player = mc.player;
        if (player == null || player.isSpectator()) {
            return;
        }
        ItemStack mainHand = player.getMainHandItem();
        if (switchAmmo.matches(event.getKeyEvent())) {
            List<ResourceLocation> selectableAmmo = GunExtraAmmoResolver.getSelectableAmmoIds(mainHand);
            if (selectableAmmo.size() > 1 && !ClientGunSwitchState.isLocked()) {
                mc.setScreen(new SelectAmmoScreen(selectableAmmo));
            }
            return;
        }
        IKeyMapping switchUnderBarrel = OverriderKeyMappings.getSwitchUnderBarrel();
        if (switchUnderBarrel != null && switchUnderBarrel.matches(event.getKeyEvent())) {
            if (!ClientGunSwitchState.isLocked()
                    && IGunGetter.fromMainHand(player) != null
                    && GunUnderBarrelResolver.getValidUnderBarrel(mainHand) != null) {
                SendUtils.sendMessageToServer(new C2SMessageSwitchUnderBarrel());
            }
            return;
        }
        IKeyMapping toggleFlashlight = OverriderKeyMappings.getToggleFlashlight();
        if (toggleFlashlight != null && toggleFlashlight.matches(event.getKeyEvent())) {
            if (!ClientGunSwitchState.isLocked() && IGunGetter.fromMainHand(player) != null) {
                SendUtils.sendMessageToServer(new C2SMessageToggleFlashlight());
            }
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
