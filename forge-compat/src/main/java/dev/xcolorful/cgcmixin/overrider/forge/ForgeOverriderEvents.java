package dev.xcolorful.cgcmixin.overrider.forge;

import dev.xcolorful.cgcmixin.overrider.CgcmOverrider;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.action.ActionLockManager;
import dev.xcolorful.cgcmixin.overrider.core.blind.BlindManager;
import dev.xcolorful.cgcmixin.overrider.core.breakprogress.BreakProgressManager;
import dev.xcolorful.cgcmixin.overrider.core.bullet.BulletRuntimeStates;
import dev.xcolorful.cgcmixin.overrider.core.camera.CameraViewStateManager;
import dev.xcolorful.cgcmixin.overrider.core.dash.DashManager;
import dev.xcolorful.cgcmixin.overrider.core.display.CustomDisplayManager;
import dev.xcolorful.cgcmixin.overrider.core.durability.GunDurabilityManager;
import dev.xcolorful.cgcmixin.overrider.core.hook.HookManager;
import dev.xcolorful.cgcmixin.overrider.core.hud.HudManager;
import dev.xcolorful.cgcmixin.overrider.core.missile.MissileJammingRules;
import dev.xcolorful.cgcmixin.overrider.core.missile.MissileManager;
import dev.xcolorful.cgcmixin.overrider.core.network.OverriderSyncService;
import dev.xcolorful.cgcmixin.overrider.core.rotation.RotationManager;
import dev.xcolorful.cgcmixin.overrider.core.signal.SignalManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 服务端平台生命周期事件：登录时下发配置与玩家扩展数据；服务端停止时清理全局信号状态。
 * 重生与切换维度使用 CGC 事件（见 OverriderEventHandlers）；登出后的持久化 DataStorage 与上游一致保留，
 * 客户端缓存由 forgeclient 在断开世界时清理。
 */
@NeedHumanReview
@PureAiGenerated
@Mod.EventBusSubscriber(modid = CgcmOverrider.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ForgeOverriderEvents {

    private ForgeOverriderEvents() {
    }

    @NeedHumanReview
    @PureAiGenerated
    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ActionLockManager.initialize(player);
            OverriderSyncService.syncPlayer(player);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ActionLockManager.discardPlayerInstance(player);
            RotationManager.discardPlayer(player);
            CameraViewStateManager.discardPlayer(player);
            GunDurabilityManager.onPlayerLoggedOut(player);
            HookManager.release(player);
            DashManager.onPlayerLoggedOut(player);
            HudManager.discardPlayer(player);
            MissileManager.discardPlayer(player);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        SignalManager.clear();
        GunDurabilityManager.clearPending();
        BreakProgressManager.clear();
        BulletRuntimeStates.clear();
        HookManager.clear();
        DashManager.clear();
        BlindManager.clear();
        ActionLockManager.clear();
        RotationManager.clearAll();
        CameraViewStateManager.clearAll();
        CustomDisplayManager.clear();
        HudManager.clear();
        MissileManager.clear();
        MissileJammingRules.clearCaches();
    }
}
