package dev.xcolorful.cgcmixin.overrider.core.network;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.config.ServerConfig;
import dev.xcolorful.cgcmixin.overrider.core.hud.HudManager;
import dev.xcolorful.cgcmixin.overrider.core.network.message.config.S2CMessageConfig;
import dev.xcolorful.cgcmixin.overrider.core.storage.PlayerExtrasServer;
import dev.xcolorful.cgcmixin.overrider.core.surface.SurfaceCameraService;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.cgcmixin.overrider.core.util.SendUtils;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

/**
 * F30 配置与玩家数据下发入口，所有消息通过 CGC 的 {@link SendUtils} 发送。
 */
@NeedHumanReview
@PureAiGenerated
public final class OverriderSyncService {

    private OverriderSyncService() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void syncConfig(ServerPlayer player) {
        SendUtils.sendMessageToPlayer(player, new S2CMessageConfig(
                ServerConfig.getDefaultBlockAimWhileReloading(),
                ServerConfig.getEnablePaintSystem(),
                ServerConfig.getEnableSurfaceSystem()));
    }

    /**
     * 玩家登录、重生、切换维度后重新下发服务端配置与已有玩家扩展数据。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void syncPlayer(ServerPlayer player) {
        syncConfig(player);
        PlayerExtrasServer.notify(player);
        HudManager.syncPlayer(player);
        SurfaceCameraService.syncPlayer(player);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void syncConfigToAllOnlinePlayers() {
        MinecraftServer server = CustomGun.getMinecraftServer();
        if (server == null) {
            return;
        }
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            syncConfig(player);
        }
    }
}
