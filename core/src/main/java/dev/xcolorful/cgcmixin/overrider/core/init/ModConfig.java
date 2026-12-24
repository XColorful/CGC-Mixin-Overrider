package dev.xcolorful.cgcmixin.overrider.core.init;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.config.ServerConfig;
import dev.xcolorful.cgcmixin.overrider.core.network.OverriderSyncService;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.core.api.config.IModConfigSpecBuilder;
import dev.xcolorful.customgun.core.api.config.ModConfigType;

/**
 * 本模组服务端配置的初始化入口，使用 CGC 配置构建器在模组构造阶段注册配置。
 */
@NeedHumanReview
@PureAiGenerated
public final class ModConfig {

    private ModConfig() {
    }

    public static void init() {
        IModConfigSpecBuilder builder = CustomGun.getModConfigSpecBuilder();
        ServerConfig.init(builder);
        builder.buildAndRegister(ModConfigType.SERVER);
    }

    /**
     * 仅逻辑服务端触发：配置加载或重载后向在线玩家重新下发 S2CConfig。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static final class Event {

        private static final Event INSTANCE = new Event();

        private Event() {
        }

        public static Event get() {
            return INSTANCE;
        }

        public void onLoadingConfig(ModConfigType configType) {
            if (configType == ModConfigType.SERVER) {
                OverriderSyncService.syncConfigToAllOnlinePlayers();
            }
        }

        public void onReloadingConfig(ModConfigType configType) {
            if (configType == ModConfigType.SERVER) {
                OverriderSyncService.syncConfigToAllOnlinePlayers();
            }
        }
    }
}
