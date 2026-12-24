package dev.xcolorful.cgcmixin.overrider.forge.init;

import dev.xcolorful.cgcmixin.overrider.CgcmOverrider;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.init.ModConfig;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.forge.config.ModConfigTypeHelper;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.config.ModConfigEvent;

/**
 * 配置加载/重载事件：服务端配置变化后向在线玩家重新下发 S2CConfig。
 */
@NeedHumanReview
@PureAiGenerated
@Mod.EventBusSubscriber(modid = CgcmOverrider.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ForgeModConfigEvent {

    public static final ModConfig.Event MOD_CONFIG_EVENT = ModConfig.Event.get();

    private ForgeModConfigEvent() {
    }

    @SubscribeEvent
    public static void onLoadingConfig(ModConfigEvent.Loading event) {
        var config = event.getConfig();
        if (!CgcmOverrider.MOD_ID.equals(config.getModId())) {
            return;
        }
        if (!CustomGun.getSideExecutor().getLogicalSide().isServer()) {
            return;
        }
        MOD_CONFIG_EVENT.onLoadingConfig(ModConfigTypeHelper.convert(config.getType()));
    }

    @SubscribeEvent
    public static void onReloadingConfig(ModConfigEvent.Reloading event) {
        var config = event.getConfig();
        if (!CgcmOverrider.MOD_ID.equals(config.getModId())) {
            return;
        }
        if (!CustomGun.getSideExecutor().getLogicalSide().isServer()) {
            return;
        }
        MOD_CONFIG_EVENT.onReloadingConfig(ModConfigTypeHelper.convert(config.getType()));
    }
}
