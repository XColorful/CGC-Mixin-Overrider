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
import dev.xcolorful.cgcmixin.overrider.core.paint.PaintUuidService;
import dev.xcolorful.cgcmixin.overrider.core.rotation.RotationManager;
import dev.xcolorful.cgcmixin.overrider.core.signal.SignalManager;
import dev.xcolorful.cgcmixin.overrider.core.skill.SkillManager;
import dev.xcolorful.cgcmixin.overrider.core.skill.action.HurtCooldownManager;
import dev.xcolorful.cgcmixin.overrider.core.skill.action.IgniteManager;
import dev.xcolorful.cgcmixin.overrider.core.skill.action.SummonOwnerManager;
import dev.xcolorful.cgcmixin.overrider.core.skill.SkillPlayerTracker;
import dev.xcolorful.cgcmixin.overrider.core.skill.reload.SkillReloadCoordinator;
import dev.xcolorful.cgcmixin.overrider.core.surface.SurfaceCameraService;
import dev.xcolorful.cgcmixin.overrider.core.skill.reload.SkillReloadResult;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 服务端平台生命周期事件：服务端启动时首次加载技能定义；登录时下发配置、初始化技能触发跟踪并触发进服技能；
 * 登出时执行反向动作与清理；服务端停止时清理全局信号与技能状态。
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
    public static void onServerStarted(ServerStartedEvent event) {
        SkillReloadResult result = SkillReloadCoordinator.onServerStarted();
        CgcmOverrider.LOGGER.info("[cgcmoverrider] Initial skill reload: success={} local={} pack={}",
                result.isSuccess(), result.getServerSkills(), result.getPackSkills());
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ActionLockManager.initialize(player);
            OverriderSyncService.syncPlayer(player);
            if (PaintUuidService.ensureGunUuid(player.getMainHandItem())) {
                player.getInventory().setChanged();
                player.containerMenu.broadcastChanges();
            }
            SkillPlayerTracker.onPlayerLoggedIn(player);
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
            SkillPlayerTracker.onPlayerLoggedOut(player);
            SurfaceCameraService.discardPlayer(player);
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
        HurtCooldownManager.clearAll();
        IgniteManager.clearAll();
        SummonOwnerManager.clearAll();
        ActionLockManager.clear();
        RotationManager.clearAll();
        CameraViewStateManager.clearAll();
        SurfaceCameraService.clearAll();
        CustomDisplayManager.clear();
        HudManager.clear();
        MissileManager.clear();
        MissileJammingRules.clearCaches();
        SkillReloadCoordinator.onServerStopping();
        SkillPlayerTracker.clear();
        SkillManager.clear();
    }
}
