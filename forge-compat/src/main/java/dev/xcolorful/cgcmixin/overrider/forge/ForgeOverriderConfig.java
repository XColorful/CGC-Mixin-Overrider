package dev.xcolorful.cgcmixin.overrider.forge;

import dev.xcolorful.cgcmixin.overrider.client.config.ClientConfig;
import dev.xcolorful.cgcmixin.overrider.client.config.PaintUiConfig;
import dev.xcolorful.cgcmixin.overrider.client.config.PreLoadConfig;
import dev.xcolorful.cgcmixin.overrider.client.config.ScopeShaderConfig;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.config.ServerConfig;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.core.api.common.McSide;
import dev.xcolorful.customgun.core.api.config.IModConfigSpecBuilder;
import dev.xcolorful.customgun.core.api.config.ModConfigType;

/**
 * 使用 CGC 的配置构建器接口注册本模组服务端/客户端配置（Forge 会按 modid 生成
 * cgcmoverrider-server.toml 与 cgcmoverrider-client.toml）。
 */
@NeedHumanReview(todo = "注册方式跟CGC不一致")
@PureAiGenerated
public final class ForgeOverriderConfig {

    private ForgeOverriderConfig() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void register(McSide mcSide) {
        IModConfigSpecBuilder serverBuilder = CustomGun.getModConfigSpecBuilder();
        ServerConfig.init(serverBuilder);
        serverBuilder.buildAndRegister(ModConfigType.SERVER);

        if (mcSide.isClientSide()) {
            IModConfigSpecBuilder clientBuilder = CustomGun.getModConfigSpecBuilder();
            ClientConfig.init(clientBuilder);
            PreLoadConfig.init(clientBuilder);
            PaintUiConfig.init(clientBuilder);
            ScopeShaderConfig.init(clientBuilder);
            clientBuilder.buildAndRegister(ModConfigType.CLIENT);
        }
    }
}
