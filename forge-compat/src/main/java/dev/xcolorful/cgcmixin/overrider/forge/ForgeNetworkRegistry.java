package dev.xcolorful.cgcmixin.overrider.forge;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.network.message.C2SMessageCameraControl;
import dev.xcolorful.cgcmixin.overrider.core.network.message.C2SMessageGetVariable;
import dev.xcolorful.cgcmixin.overrider.core.network.message.C2SMessageMissileControl;
import dev.xcolorful.cgcmixin.overrider.core.network.message.C2SMessagePaintUpdate;
import dev.xcolorful.cgcmixin.overrider.core.network.message.C2SMessageReleaseHook;
import dev.xcolorful.cgcmixin.overrider.core.network.message.C2SMessageSwitchAmmo;
import dev.xcolorful.cgcmixin.overrider.core.network.message.C2SMessageSwitchUnderBarrel;
import dev.xcolorful.cgcmixin.overrider.core.network.message.C2SMessageToggleFlashlight;
import dev.xcolorful.cgcmixin.overrider.core.network.message.C2SMessageViewState;
import dev.xcolorful.cgcmixin.overrider.core.network.message.S2CMessageActionLockState;
import dev.xcolorful.cgcmixin.overrider.core.network.message.S2CMessageAnimation;
import dev.xcolorful.cgcmixin.overrider.core.network.message.S2CMessageAddHUD;
import dev.xcolorful.cgcmixin.overrider.core.network.message.S2CMessageCameraPath;
import dev.xcolorful.cgcmixin.overrider.core.network.message.S2CMessageConfig;
import dev.xcolorful.cgcmixin.overrider.core.network.message.S2CMessageDynamicSound;
import dev.xcolorful.cgcmixin.overrider.core.network.message.S2CMessageFlash;
import dev.xcolorful.cgcmixin.overrider.core.network.message.S2CMessageFlashlightState;
import dev.xcolorful.cgcmixin.overrider.core.network.message.S2CMessageForceRotation;
import dev.xcolorful.cgcmixin.overrider.core.network.message.S2CMessageFrostbite;
import dev.xcolorful.cgcmixin.overrider.core.network.message.S2CMessageMissileSync;
import dev.xcolorful.cgcmixin.overrider.core.network.message.S2CMessageGunSwitchState;
import dev.xcolorful.cgcmixin.overrider.core.network.message.S2CMessageHook;
import dev.xcolorful.cgcmixin.overrider.core.network.message.S2CMessageShake;
import dev.xcolorful.cgcmixin.overrider.core.network.message.S2CMessageRemoteCamera;
import dev.xcolorful.cgcmixin.overrider.core.network.message.S2CMessageRemoveHUD;
import dev.xcolorful.cgcmixin.overrider.core.network.message.S2CMessageRotationState;
import dev.xcolorful.cgcmixin.overrider.core.network.message.S2CMessageSendVariable;
import dev.xcolorful.cgcmixin.overrider.core.network.message.S2CMessageStopShake;
import dev.xcolorful.cgcmixin.overrider.core.network.message.S2CMessageSudoAction;
import dev.xcolorful.cgcmixin.overrider.core.network.message.S2CMessageSyncPlayerStorage;
import dev.xcolorful.cgcmixin.overrider.core.network.message.S2CMessageSurfaceCamera;
import dev.xcolorful.cgcmixin.overrider.core.network.message.S2CMessageTVOverlay;
import dev.xcolorful.customgun.core.api.network.INetworkAdapter;
import dev.xcolorful.customgun.core.api.network.MessageDirection;
import dev.xcolorful.customgun.forge.CustomGunForge;

/**
 * 复用 CGC 的 {@link INetworkAdapter} 与既有通道注册本模组的 S2C 消息。
 * <p>
 * CGC 当前未公开扩展模组消息注册入口，这里直接使用 CGC Forge 入口暴露的
 * networkAdapter 字段注册；消息 ID 使用 1000-1031（F18 复用原版实体同步未占用 ID，F09 新增 1023/1024，F25 新增 1025，F14 新增 1026/1027，F22 新增 1028/1029，F20 新增 1030，F21 新增 1031），避开 CGC 内部从 0 递增的 ID。
 * 待 CGC 提供公开注册 API 后应改为走官方入口。
 */
@NeedHumanReview
@PureAiGenerated
public final class ForgeNetworkRegistry {

    private static final int S2C_CONFIG_MESSAGE_ID = 1000;
    private static final int S2C_PLAYER_STORAGE_MESSAGE_ID = 1001;
    private static final int S2C_SHAKE_MESSAGE_ID = 1002;
    private static final int S2C_STOP_SHAKE_MESSAGE_ID = 1003;
    private static final int C2S_RELEASE_HOOK_MESSAGE_ID = 1004;
    private static final int S2C_HOOK_MESSAGE_ID = 1005;
    private static final int S2C_ACTION_LOCK_STATE_MESSAGE_ID = 1006;
    private static final int C2S_SWITCH_AMMO_MESSAGE_ID = 1007;
    private static final int S2C_GUN_SWITCH_STATE_MESSAGE_ID = 1008;
    private static final int C2S_SWITCH_UNDER_BARREL_MESSAGE_ID = 1009;
    private static final int S2C_ROTATION_STATE_MESSAGE_ID = 1010;
    private static final int S2C_FORCE_ROTATION_MESSAGE_ID = 1011;
    private static final int C2S_VIEW_STATE_MESSAGE_ID = 1012;
    private static final int S2C_CAMERA_PATH_MESSAGE_ID = 1013;
    private static final int C2S_CAMERA_CONTROL_MESSAGE_ID = 1014;
    private static final int S2C_REMOTE_CAMERA_MESSAGE_ID = 1015;
    private static final int S2C_ADD_HUD_MESSAGE_ID = 1016;
    private static final int S2C_REMOVE_HUD_MESSAGE_ID = 1017;
    private static final int C2S_GET_VARIABLE_MESSAGE_ID = 1018;
    private static final int S2C_SEND_VARIABLE_MESSAGE_ID = 1019;
    private static final int S2C_FLASH_MESSAGE_ID = 1020;
    private static final int S2C_FROSTBITE_MESSAGE_ID = 1021;
    private static final int S2C_TV_OVERLAY_MESSAGE_ID = 1022;
    private static final int S2C_MISSILE_SYNC_MESSAGE_ID = 1023;
    private static final int C2S_MISSILE_CONTROL_MESSAGE_ID = 1024;
    private static final int S2C_DYNAMIC_SOUND_MESSAGE_ID = 1025;
    private static final int S2C_ANIMATION_MESSAGE_ID = 1026;
    private static final int S2C_SUDO_ACTION_MESSAGE_ID = 1027;
    private static final int C2S_TOGGLE_FLASHLIGHT_MESSAGE_ID = 1028;
    private static final int S2C_FLASHLIGHT_STATE_MESSAGE_ID = 1029;
    private static final int C2S_PAINT_UPDATE_MESSAGE_ID = 1030;
    private static final int S2C_SURFACE_CAMERA_MESSAGE_ID = 1031;

    private static boolean registered;

    private ForgeNetworkRegistry() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void register() {
        if (registered) {
            return;
        }
        INetworkAdapter adapter = CustomGunForge.networkAdapter;
        if (adapter == null) {
            throw new IllegalStateException("CGC network adapter is not initialized");
        }
        adapter.registerMessage(S2C_CONFIG_MESSAGE_ID, S2CMessageConfig.class, S2CMessageConfig::decode, MessageDirection.SERVER_TO_CLIENT);
        adapter.registerMessage(S2C_PLAYER_STORAGE_MESSAGE_ID, S2CMessageSyncPlayerStorage.class, S2CMessageSyncPlayerStorage::decode, MessageDirection.SERVER_TO_CLIENT);
        adapter.registerMessage(S2C_SHAKE_MESSAGE_ID, S2CMessageShake.class, S2CMessageShake::decode, MessageDirection.SERVER_TO_CLIENT);
        adapter.registerMessage(S2C_STOP_SHAKE_MESSAGE_ID, S2CMessageStopShake.class, S2CMessageStopShake::decode, MessageDirection.SERVER_TO_CLIENT);
        adapter.registerMessage(C2S_RELEASE_HOOK_MESSAGE_ID, C2SMessageReleaseHook.class, C2SMessageReleaseHook::decode, MessageDirection.CLIENT_TO_SERVER);
        adapter.registerMessage(S2C_HOOK_MESSAGE_ID, S2CMessageHook.class, S2CMessageHook::decode, MessageDirection.SERVER_TO_CLIENT);
        adapter.registerMessage(S2C_ACTION_LOCK_STATE_MESSAGE_ID, S2CMessageActionLockState.class, S2CMessageActionLockState::decode, MessageDirection.SERVER_TO_CLIENT);
        adapter.registerMessage(C2S_SWITCH_AMMO_MESSAGE_ID, C2SMessageSwitchAmmo.class, C2SMessageSwitchAmmo::decode, MessageDirection.CLIENT_TO_SERVER);
        adapter.registerMessage(S2C_GUN_SWITCH_STATE_MESSAGE_ID, S2CMessageGunSwitchState.class, S2CMessageGunSwitchState::decode, MessageDirection.SERVER_TO_CLIENT);
        adapter.registerMessage(C2S_SWITCH_UNDER_BARREL_MESSAGE_ID, C2SMessageSwitchUnderBarrel.class, C2SMessageSwitchUnderBarrel::decode, MessageDirection.CLIENT_TO_SERVER);
        adapter.registerMessage(S2C_ROTATION_STATE_MESSAGE_ID, S2CMessageRotationState.class, S2CMessageRotationState::decode, MessageDirection.SERVER_TO_CLIENT);
        adapter.registerMessage(S2C_FORCE_ROTATION_MESSAGE_ID, S2CMessageForceRotation.class, S2CMessageForceRotation::decode, MessageDirection.SERVER_TO_CLIENT);
        adapter.registerMessage(C2S_VIEW_STATE_MESSAGE_ID, C2SMessageViewState.class, C2SMessageViewState::decode, MessageDirection.CLIENT_TO_SERVER);
        adapter.registerMessage(S2C_CAMERA_PATH_MESSAGE_ID, S2CMessageCameraPath.class, S2CMessageCameraPath::decode, MessageDirection.SERVER_TO_CLIENT);
        adapter.registerMessage(C2S_CAMERA_CONTROL_MESSAGE_ID, C2SMessageCameraControl.class, C2SMessageCameraControl::decode, MessageDirection.CLIENT_TO_SERVER);
        adapter.registerMessage(S2C_REMOTE_CAMERA_MESSAGE_ID, S2CMessageRemoteCamera.class, S2CMessageRemoteCamera::decode, MessageDirection.SERVER_TO_CLIENT);
        adapter.registerMessage(S2C_ADD_HUD_MESSAGE_ID, S2CMessageAddHUD.class, S2CMessageAddHUD::decode, MessageDirection.SERVER_TO_CLIENT);
        adapter.registerMessage(S2C_REMOVE_HUD_MESSAGE_ID, S2CMessageRemoveHUD.class, S2CMessageRemoveHUD::decode, MessageDirection.SERVER_TO_CLIENT);
        adapter.registerMessage(C2S_GET_VARIABLE_MESSAGE_ID, C2SMessageGetVariable.class, C2SMessageGetVariable::decode, MessageDirection.CLIENT_TO_SERVER);
        adapter.registerMessage(S2C_SEND_VARIABLE_MESSAGE_ID, S2CMessageSendVariable.class, S2CMessageSendVariable::decode, MessageDirection.SERVER_TO_CLIENT);
        adapter.registerMessage(S2C_FLASH_MESSAGE_ID, S2CMessageFlash.class, S2CMessageFlash::decode, MessageDirection.SERVER_TO_CLIENT);
        adapter.registerMessage(S2C_FROSTBITE_MESSAGE_ID, S2CMessageFrostbite.class, S2CMessageFrostbite::decode, MessageDirection.SERVER_TO_CLIENT);
        adapter.registerMessage(S2C_TV_OVERLAY_MESSAGE_ID, S2CMessageTVOverlay.class, S2CMessageTVOverlay::decode, MessageDirection.SERVER_TO_CLIENT);
        adapter.registerMessage(S2C_MISSILE_SYNC_MESSAGE_ID, S2CMessageMissileSync.class, S2CMessageMissileSync::decode, MessageDirection.SERVER_TO_CLIENT);
        adapter.registerMessage(C2S_MISSILE_CONTROL_MESSAGE_ID, C2SMessageMissileControl.class, C2SMessageMissileControl::decode, MessageDirection.CLIENT_TO_SERVER);
        adapter.registerMessage(S2C_DYNAMIC_SOUND_MESSAGE_ID, S2CMessageDynamicSound.class, S2CMessageDynamicSound::decode, MessageDirection.SERVER_TO_CLIENT);
        adapter.registerMessage(S2C_ANIMATION_MESSAGE_ID, S2CMessageAnimation.class, S2CMessageAnimation::decode, MessageDirection.SERVER_TO_CLIENT);
        adapter.registerMessage(S2C_SUDO_ACTION_MESSAGE_ID, S2CMessageSudoAction.class, S2CMessageSudoAction::decode, MessageDirection.SERVER_TO_CLIENT);
        adapter.registerMessage(C2S_TOGGLE_FLASHLIGHT_MESSAGE_ID, C2SMessageToggleFlashlight.class, C2SMessageToggleFlashlight::decode, MessageDirection.CLIENT_TO_SERVER);
        adapter.registerMessage(S2C_FLASHLIGHT_STATE_MESSAGE_ID, S2CMessageFlashlightState.class, S2CMessageFlashlightState::decode, MessageDirection.SERVER_TO_CLIENT);
        adapter.registerMessage(C2S_PAINT_UPDATE_MESSAGE_ID, C2SMessagePaintUpdate.class, C2SMessagePaintUpdate::decode, MessageDirection.CLIENT_TO_SERVER);
        adapter.registerMessage(S2C_SURFACE_CAMERA_MESSAGE_ID, S2CMessageSurfaceCamera.class, S2CMessageSurfaceCamera::decode, MessageDirection.SERVER_TO_CLIENT);
        registered = true;
    }
}
