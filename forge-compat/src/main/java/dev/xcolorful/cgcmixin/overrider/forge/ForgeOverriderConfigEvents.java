package dev.xcolorful.cgcmixin.overrider.forge;

import dev.xcolorful.cgcmixin.overrider.CgcmOverrider;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.network.OverriderSyncService;
import dev.xcolorful.customgun.CustomGun;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.config.ModConfigEvent;

/**
 * 配置加载/重载事件：服务端配置变化后向在线玩家重新下发 S2CConfig。
 */
@NeedHumanReview
@PureAiGenerated
@Mod.EventBusSubscriber(modid = CgcmOverrider.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ForgeOverriderConfigEvents {

    private ForgeOverriderConfigEvents() {
    }

    @NeedHumanReview
    @PureAiGenerated
    @SubscribeEvent
    public static void onLoadingConfig(ModConfigEvent.Loading event) {
        handle(event);
    }

    @NeedHumanReview
    @PureAiGenerated
    @SubscribeEvent
    public static void onReloadingConfig(ModConfigEvent.Reloading event) {
        handle(event);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void handle(ModConfigEvent event) {
        ModConfig config = event.getConfig();
        if (!CgcmOverrider.MOD_ID.equals(config.getModId())) {
            return;
        }
        if (config.getType() != ModConfig.Type.SERVER) {
            return;
        }
        if (!CustomGun.getSideExecutor().getLogicalSide().isServer()) {
            return;
        }
        OverriderSyncService.syncConfigToAllOnlinePlayers();
    }
}
