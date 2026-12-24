package dev.xcolorful.cgcmixin.overrider.forgeclient;

import dev.xcolorful.cgcmixin.overrider.CgcmOverrider;
import dev.xcolorful.cgcmixin.overrider.client.camera.CameraManager;
import dev.xcolorful.cgcmixin.overrider.client.camera.MissileCameraController;
import dev.xcolorful.cgcmixin.overrider.client.camera.RemoteCameraSession;
import dev.xcolorful.cgcmixin.overrider.client.camera.ViewStateManager;
import dev.xcolorful.cgcmixin.overrider.client.config.RuntimeConfig;
import dev.xcolorful.cgcmixin.overrider.client.display.CustomDisplayClientManager;
import dev.xcolorful.cgcmixin.overrider.client.gui.CustomHUDOverlay;
import dev.xcolorful.cgcmixin.overrider.client.gui.FlashOverlay;
import dev.xcolorful.cgcmixin.overrider.client.gui.FrostbiteOverlay;
import dev.xcolorful.cgcmixin.overrider.client.gui.GunContextManager;
import dev.xcolorful.cgcmixin.overrider.client.gui.TVOverlay;
import dev.xcolorful.cgcmixin.overrider.client.gui.VariableManager;
import dev.xcolorful.cgcmixin.overrider.client.hook.ClientHookManager;
import dev.xcolorful.cgcmixin.overrider.client.input.ClientActionLockState;
import dev.xcolorful.cgcmixin.overrider.client.input.ClientGunSwitchState;
import dev.xcolorful.cgcmixin.overrider.client.rotation.RotationController;
import dev.xcolorful.cgcmixin.overrider.client.shake.ShakeManager;
import dev.xcolorful.cgcmixin.overrider.client.storage.PlayerExtrasClient;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 客户端平台生命周期事件：退出世界/断开连接时清理运行时配置与玩家扩展数据缓存。
 */
@NeedHumanReview
@PureAiGenerated
@Mod.EventBusSubscriber(modid = CgcmOverrider.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class ForgeClientOverriderEvents {

    private ForgeClientOverriderEvents() {
    }

    @NeedHumanReview
    @PureAiGenerated
    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        PlayerExtrasClient.reset();
        RuntimeConfig.reset();
        ShakeManager.reset();
        ClientHookManager.reset();
        ClientActionLockState.reset();
        ClientGunSwitchState.reset();
        RotationController.reset();
        CameraManager.reset(false);
        RemoteCameraSession.reset();
        MissileCameraController.reset();
        ViewStateManager.reset();
        CustomDisplayClientManager.reset();
        CustomHUDOverlay.reset();
        FlashOverlay.reset();
        FrostbiteOverlay.reset();
        TVOverlay.reset();
        VariableManager.reset();
        GunContextManager.reset();
    }
}
