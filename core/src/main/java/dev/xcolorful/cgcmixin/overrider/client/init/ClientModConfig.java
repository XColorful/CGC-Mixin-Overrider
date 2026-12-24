package dev.xcolorful.cgcmixin.overrider.client.init;

import dev.xcolorful.cgcmixin.overrider.client.config.ClientConfig;
import dev.xcolorful.cgcmixin.overrider.client.config.PaintUiConfig;
import dev.xcolorful.cgcmixin.overrider.client.config.PreLoadConfig;
import dev.xcolorful.cgcmixin.overrider.client.config.ScopeShaderConfig;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.core.api.config.IModConfigSpecBuilder;
import dev.xcolorful.customgun.core.api.config.ModConfigType;

/**
 * 本模组客户端配置的初始化入口，使用 CGC 配置构建器在模组构造阶段注册配置。
 */
@NeedHumanReview
@PureAiGenerated
public final class ClientModConfig {

    private ClientModConfig() {
    }

    public static void init() {
        IModConfigSpecBuilder builder = CustomGun.getModConfigSpecBuilder();
        ClientConfig.init(builder);
        PreLoadConfig.init(builder);
        PaintUiConfig.init(builder);
        ScopeShaderConfig.init(builder);
        builder.buildAndRegister(ModConfigType.CLIENT);
    }
}
