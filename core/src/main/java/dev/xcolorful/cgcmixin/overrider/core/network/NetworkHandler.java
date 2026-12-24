package dev.xcolorful.cgcmixin.overrider.core.network;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.network.message.config.S2CMessageConfig;
import dev.xcolorful.cgcmixin.overrider.core.network.message.player.S2CMessageSyncPlayerStorage;
import dev.xcolorful.cgcmixin.overrider.core.network.message.player.S2CMessageActionLockState;
import dev.xcolorful.cgcmixin.overrider.core.network.message.gun.C2SMessageSwitchAmmo;
import dev.xcolorful.cgcmixin.overrider.core.network.message.gun.S2CMessageGunSwitchState;
import dev.xcolorful.cgcmixin.overrider.core.network.message.gun.C2SMessageSwitchUnderBarrel;
import dev.xcolorful.cgcmixin.overrider.core.network.message.gun.C2SMessageToggleFlashlight;
import dev.xcolorful.cgcmixin.overrider.core.network.message.gun.S2CMessageFlashlightState;
import dev.xcolorful.cgcmixin.overrider.core.network.message.camera.C2SMessageViewState;
import dev.xcolorful.cgcmixin.overrider.core.network.message.camera.S2CMessageCameraPath;
import dev.xcolorful.cgcmixin.overrider.core.network.message.camera.C2SMessageCameraControl;
import dev.xcolorful.cgcmixin.overrider.core.network.message.camera.S2CMessageRemoteCamera;
import dev.xcolorful.cgcmixin.overrider.core.network.message.camera.S2CMessageSurfaceCamera;
import dev.xcolorful.cgcmixin.overrider.core.network.message.rotation.S2CMessageRotationState;
import dev.xcolorful.cgcmixin.overrider.core.network.message.rotation.S2CMessageForceRotation;
import dev.xcolorful.cgcmixin.overrider.core.network.message.hud.S2CMessageAddHUD;
import dev.xcolorful.cgcmixin.overrider.core.network.message.hud.S2CMessageRemoveHUD;
import dev.xcolorful.cgcmixin.overrider.core.network.message.hud.S2CMessageFlash;
import dev.xcolorful.cgcmixin.overrider.core.network.message.hud.S2CMessageFrostbite;
import dev.xcolorful.cgcmixin.overrider.core.network.message.hud.S2CMessageTVOverlay;
import dev.xcolorful.cgcmixin.overrider.core.network.message.skill.C2SMessageGetVariable;
import dev.xcolorful.cgcmixin.overrider.core.network.message.skill.S2CMessageSendVariable;
import dev.xcolorful.cgcmixin.overrider.core.network.message.skill.S2CMessageAnimation;
import dev.xcolorful.cgcmixin.overrider.core.network.message.skill.S2CMessageSudoAction;
import dev.xcolorful.cgcmixin.overrider.core.network.message.sound.S2CMessageDynamicSound;
import dev.xcolorful.cgcmixin.overrider.core.network.message.projectile.S2CMessageMissileSync;
import dev.xcolorful.cgcmixin.overrider.core.network.message.projectile.C2SMessageMissileControl;
import dev.xcolorful.cgcmixin.overrider.core.network.message.hook.C2SMessageReleaseHook;
import dev.xcolorful.cgcmixin.overrider.core.network.message.hook.S2CMessageHook;
import dev.xcolorful.cgcmixin.overrider.core.network.message.paint.C2SMessagePaintUpdate;
import dev.xcolorful.cgcmixin.overrider.core.network.message.shake.S2CMessageShake;
import dev.xcolorful.cgcmixin.overrider.core.network.message.shake.S2CMessageStopShake;
import dev.xcolorful.customgun.core.api.network.INetworkAdapter;
import dev.xcolorful.customgun.core.api.network.MessageDirection;
import org.jetbrains.annotations.ApiStatus;

import java.util.concurrent.atomic.AtomicInteger;

@NeedHumanReview
@PureAiGenerated
public final class NetworkHandler extends dev.xcolorful.customgun.core.network.NetworkHandler {
    private static NetworkHandler INSTANCE;

    public static final int protocol_version = 5;
    private final AtomicInteger ID_COUNT = new AtomicInteger(0);

    private NetworkHandler(INetworkAdapter adapter) {
        super(adapter);
    }

    @ApiStatus.Internal
    public static void initialize(INetworkAdapter adapter) {
        INSTANCE = new NetworkHandler(adapter);
    }

    @ApiStatus.Internal
    public static NetworkHandler get() {
        return INSTANCE;
    }

    public void registerMessages() {
        adapter.registerMessage(ID_COUNT.getAndIncrement(), S2CMessageConfig.class, S2CMessageConfig::decode, MessageDirection.SERVER_TO_CLIENT);
        adapter.registerMessage(ID_COUNT.getAndIncrement(), S2CMessageSyncPlayerStorage.class, S2CMessageSyncPlayerStorage::decode, MessageDirection.SERVER_TO_CLIENT);
        adapter.registerMessage(ID_COUNT.getAndIncrement(), S2CMessageActionLockState.class, S2CMessageActionLockState::decode, MessageDirection.SERVER_TO_CLIENT);
        adapter.registerMessage(ID_COUNT.getAndIncrement(), C2SMessageSwitchAmmo.class, C2SMessageSwitchAmmo::decode, MessageDirection.CLIENT_TO_SERVER);
        adapter.registerMessage(ID_COUNT.getAndIncrement(), S2CMessageGunSwitchState.class, S2CMessageGunSwitchState::decode, MessageDirection.SERVER_TO_CLIENT);
        adapter.registerMessage(ID_COUNT.getAndIncrement(), C2SMessageSwitchUnderBarrel.class, C2SMessageSwitchUnderBarrel::decode, MessageDirection.CLIENT_TO_SERVER);
        adapter.registerMessage(ID_COUNT.getAndIncrement(), C2SMessageToggleFlashlight.class, C2SMessageToggleFlashlight::decode, MessageDirection.CLIENT_TO_SERVER);
        adapter.registerMessage(ID_COUNT.getAndIncrement(), S2CMessageFlashlightState.class, S2CMessageFlashlightState::decode, MessageDirection.SERVER_TO_CLIENT);
        adapter.registerMessage(ID_COUNT.getAndIncrement(), C2SMessageViewState.class, C2SMessageViewState::decode, MessageDirection.CLIENT_TO_SERVER);
        adapter.registerMessage(ID_COUNT.getAndIncrement(), S2CMessageCameraPath.class, S2CMessageCameraPath::decode, MessageDirection.SERVER_TO_CLIENT);
        adapter.registerMessage(ID_COUNT.getAndIncrement(), C2SMessageCameraControl.class, C2SMessageCameraControl::decode, MessageDirection.CLIENT_TO_SERVER);
        adapter.registerMessage(ID_COUNT.getAndIncrement(), S2CMessageRemoteCamera.class, S2CMessageRemoteCamera::decode, MessageDirection.SERVER_TO_CLIENT);
        adapter.registerMessage(ID_COUNT.getAndIncrement(), S2CMessageSurfaceCamera.class, S2CMessageSurfaceCamera::decode, MessageDirection.SERVER_TO_CLIENT);
        adapter.registerMessage(ID_COUNT.getAndIncrement(), S2CMessageRotationState.class, S2CMessageRotationState::decode, MessageDirection.SERVER_TO_CLIENT);
        adapter.registerMessage(ID_COUNT.getAndIncrement(), S2CMessageForceRotation.class, S2CMessageForceRotation::decode, MessageDirection.SERVER_TO_CLIENT);
        adapter.registerMessage(ID_COUNT.getAndIncrement(), S2CMessageAddHUD.class, S2CMessageAddHUD::decode, MessageDirection.SERVER_TO_CLIENT);
        adapter.registerMessage(ID_COUNT.getAndIncrement(), S2CMessageRemoveHUD.class, S2CMessageRemoveHUD::decode, MessageDirection.SERVER_TO_CLIENT);
        adapter.registerMessage(ID_COUNT.getAndIncrement(), S2CMessageFlash.class, S2CMessageFlash::decode, MessageDirection.SERVER_TO_CLIENT);
        adapter.registerMessage(ID_COUNT.getAndIncrement(), S2CMessageFrostbite.class, S2CMessageFrostbite::decode, MessageDirection.SERVER_TO_CLIENT);
        adapter.registerMessage(ID_COUNT.getAndIncrement(), S2CMessageTVOverlay.class, S2CMessageTVOverlay::decode, MessageDirection.SERVER_TO_CLIENT);
        adapter.registerMessage(ID_COUNT.getAndIncrement(), C2SMessageGetVariable.class, C2SMessageGetVariable::decode, MessageDirection.CLIENT_TO_SERVER);
        adapter.registerMessage(ID_COUNT.getAndIncrement(), S2CMessageSendVariable.class, S2CMessageSendVariable::decode, MessageDirection.SERVER_TO_CLIENT);
        adapter.registerMessage(ID_COUNT.getAndIncrement(), S2CMessageAnimation.class, S2CMessageAnimation::decode, MessageDirection.SERVER_TO_CLIENT);
        adapter.registerMessage(ID_COUNT.getAndIncrement(), S2CMessageSudoAction.class, S2CMessageSudoAction::decode, MessageDirection.SERVER_TO_CLIENT);
        adapter.registerMessage(ID_COUNT.getAndIncrement(), S2CMessageDynamicSound.class, S2CMessageDynamicSound::decode, MessageDirection.SERVER_TO_CLIENT);
        adapter.registerMessage(ID_COUNT.getAndIncrement(), S2CMessageMissileSync.class, S2CMessageMissileSync::decode, MessageDirection.SERVER_TO_CLIENT);
        adapter.registerMessage(ID_COUNT.getAndIncrement(), C2SMessageMissileControl.class, C2SMessageMissileControl::decode, MessageDirection.CLIENT_TO_SERVER);
        adapter.registerMessage(ID_COUNT.getAndIncrement(), C2SMessageReleaseHook.class, C2SMessageReleaseHook::decode, MessageDirection.CLIENT_TO_SERVER);
        adapter.registerMessage(ID_COUNT.getAndIncrement(), S2CMessageHook.class, S2CMessageHook::decode, MessageDirection.SERVER_TO_CLIENT);
        adapter.registerMessage(ID_COUNT.getAndIncrement(), C2SMessagePaintUpdate.class, C2SMessagePaintUpdate::decode, MessageDirection.CLIENT_TO_SERVER);
        adapter.registerMessage(ID_COUNT.getAndIncrement(), S2CMessageShake.class, S2CMessageShake::decode, MessageDirection.SERVER_TO_CLIENT);
        adapter.registerMessage(ID_COUNT.getAndIncrement(), S2CMessageStopShake.class, S2CMessageStopShake::decode, MessageDirection.SERVER_TO_CLIENT);
    }
}
