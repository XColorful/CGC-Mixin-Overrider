package dev.xcolorful.cgcmixin.overrider.forgeclient;

import dev.xcolorful.cgcmixin.overrider.CgcmOverrider;
import dev.xcolorful.cgcmixin.overrider.client.camera.CameraManager;
import dev.xcolorful.cgcmixin.overrider.client.camera.MissileCameraController;
import dev.xcolorful.cgcmixin.overrider.client.camera.RemoteCameraSession;
import dev.xcolorful.cgcmixin.overrider.client.camera.ViewStateManager;
import dev.xcolorful.cgcmixin.overrider.client.config.ClientConfig;
import dev.xcolorful.cgcmixin.overrider.client.config.RuntimeConfig;
import dev.xcolorful.cgcmixin.overrider.client.display.CustomDisplayClientManager;
import dev.xcolorful.cgcmixin.overrider.client.gui.CustomHUDOverlay;
import dev.xcolorful.cgcmixin.overrider.client.gui.FlashOverlay;
import dev.xcolorful.cgcmixin.overrider.client.gui.FrostbiteOverlay;
import dev.xcolorful.cgcmixin.overrider.client.gui.GunContextManager;
import dev.xcolorful.cgcmixin.overrider.client.gui.ItemPreviewManager;
import dev.xcolorful.cgcmixin.overrider.client.gui.TVOverlay;
import dev.xcolorful.cgcmixin.overrider.client.gui.VariableManager;
import dev.xcolorful.cgcmixin.overrider.client.gui.refit.PaintInteractionGuard;
import dev.xcolorful.cgcmixin.overrider.client.gui.tooltip.TooltipExtensionHelper;
import dev.xcolorful.cgcmixin.overrider.client.hook.ClientHookManager;
import dev.xcolorful.cgcmixin.overrider.client.input.ClientActionLockState;
import dev.xcolorful.cgcmixin.overrider.client.model.CoplanarFaceSeparation;
import dev.xcolorful.cgcmixin.overrider.client.paint.PaintClient;
import dev.xcolorful.cgcmixin.overrider.client.render.BeamRendererOverride;
import dev.xcolorful.cgcmixin.overrider.client.render.flashlight.FlashlightClientState;
import dev.xcolorful.cgcmixin.overrider.client.render.flashlight.FlashlightGlareOverlay;
import dev.xcolorful.cgcmixin.overrider.client.render.flashlight.FlashlightLodRenderer;
import dev.xcolorful.cgcmixin.overrider.client.render.surface.SurfaceClient;
import dev.xcolorful.cgcmixin.overrider.client.render.surface.SurfaceCommand;
import dev.xcolorful.cgcmixin.overrider.client.scope.ScopeLensComposition;
import dev.xcolorful.cgcmixin.overrider.client.scope.ScopeManager;
import dev.xcolorful.cgcmixin.overrider.client.scope.ScopeShaderSupport;
import dev.xcolorful.cgcmixin.overrider.client.input.ClientGunSwitchState;
import dev.xcolorful.cgcmixin.overrider.client.rotation.RotationController;
import dev.xcolorful.cgcmixin.overrider.client.shake.ShakeManager;
import dev.xcolorful.cgcmixin.overrider.client.sound.DynamicSoundManager;
import dev.xcolorful.cgcmixin.overrider.client.storage.PlayerExtrasClient;
import dev.xcolorful.cgcmixin.overrider.client.texture.TextureOverrideResolver;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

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
        DynamicSoundManager.reset();
        TextureOverrideResolver.clearCache();
        CoplanarFaceSeparation.clearCache();
        BeamRendererOverride.reset();
        FlashlightClientState.reset();
        FlashlightGlareOverlay.reset();
        FlashlightLodRenderer.clearCache();
        ScopeManager.reset();
        ScopeLensComposition.reset();
        ScopeShaderSupport.reset();
        TooltipExtensionHelper.clearCache();
        PaintInteractionGuard.reset();
        PaintClient.onLogout();
        SurfaceClient.onLogout();
    }

    @NeedHumanReview
    @PureAiGenerated
    @SubscribeEvent
    public static void onRegisterClientCommands(RegisterClientCommandsEvent event) {
        SurfaceCommand.register(event.getDispatcher());
    }

    @NeedHumanReview
    @PureAiGenerated
    @SubscribeEvent
    public static void onScreenRenderPost(ScreenEvent.Render.Post event) {
        ItemPreviewManager.onScreenRenderPost(event.getScreen(), event.getGuiGraphics());
    }

    @NeedHumanReview
    @PureAiGenerated
    @SubscribeEvent
    public static void onScreenOpening(ScreenEvent.Opening event) {
        if (event.getNewScreen() instanceof InventoryScreen
                && PaintInteractionGuard.shouldBlockInventoryScreen()) {
            event.setNewScreen(null);
        }
    }

    /**
     * F25 登录提示（对应上游 {@code TACZExpandsClient.onJoinServer}）：
     * {@code enableRenderFunc} 关闭时提示进阶渲染不可用；开启 {@code enableModsCompatibilityCheck}
     * 时检测已知不兼容的 TaCZ Tweaks v3（CGC 无上游版本探测工具，按 modid + 主版本号判断）。
     */
    @NeedHumanReview
    @PureAiGenerated
    @SubscribeEvent
    public static void onLoggingIn(ClientPlayerNetworkEvent.LoggingIn event) {
        LocalPlayer player = event.getPlayer();
        if (player == null) {
            return;
        }
        PaintClient.onLogin();
        SurfaceClient.onLogin();
        if (!ClientConfig.getEnableRenderFunc()) {
            player.sendSystemMessage(Component.translatable("message.cgcmoverrider.advanced_rendering_notify"));
        }
        if (ClientConfig.getEnableModsCompatibilityCheck() && isTacztweaksV3OrNewer()) {
            player.sendSystemMessage(Component.translatable(
                    "message.cgcmoverrider.incompatible.downgrade", "tacztweaks", "< 3.0"));
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean isTacztweaksV3OrNewer() {
        return ModList.get().getModContainerById("tacztweaks")
                .map(container -> container.getModInfo().getVersion().toString())
                .map(ForgeClientOverriderEvents::parseMajorVersion)
                .map(major -> major >= 3)
                .orElse(false);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int parseMajorVersion(String version) {
        Matcher matcher = Pattern.compile("(\\d+)").matcher(version);
        if (!matcher.find()) {
            return -1;
        }
        try {
            return Integer.parseInt(matcher.group(1));
        } catch (NumberFormatException error) {
            return -1;
        }
    }
}
