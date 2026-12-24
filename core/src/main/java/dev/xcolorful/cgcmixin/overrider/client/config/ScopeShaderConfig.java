package dev.xcolorful.cgcmixin.overrider.client.config;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.config.ClientModConfigTag;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.config.IModConfigSpec;
import dev.xcolorful.customgun.core.api.config.IModConfigSpecBuilder;

/**
 * 瞄具后处理 shader 配置定义（对应上游 ScopeShaderConfig），消费逻辑随 F23 接入。
 * <p>
 * CGC 配置构建器未暴露 worldRestart() 标记，这里在注释中保留需要重启生效的说明。
 */
@NeedHumanReview
@PureAiGenerated
public final class ScopeShaderConfig {

    private static IModConfigSpec<Boolean> FLICKER_FIX;
    private static IModConfigSpec<Boolean> PRELOAD;

    public final boolean enabled;
    public final boolean prewarm;

    private ScopeShaderConfig(boolean enabled, boolean prewarm) {
        this.enabled = enabled;
        this.prewarm = prewarm;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void init(IModConfigSpecBuilder builder) {
        if (FLICKER_FIX != null) {
            throw new IllegalStateException("Scope settings registered twice");
        }
        builder.startBuild(ClientModConfigTag.scopeShaderSettings_path);

        builder.addComments(ClientModConfigTag.enableScopeShaderFlickerFix_comment);
        FLICKER_FIX = builder.addConfig(ClientModConfigTag.enableScopeShaderFlickerFix_path, true);

        builder.addComments(ClientModConfigTag.preloadScopeShaderResources_comment);
        PRELOAD = builder.addConfig(ClientModConfigTag.preloadScopeShaderResources_path, true);

        builder.finishBuild();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static ScopeShaderConfig current() {
        return new ScopeShaderConfig(getOrDefault(FLICKER_FIX), getOrDefault(PRELOAD));
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean getOrDefault(IModConfigSpec<Boolean> spec) {
        if (spec == null) {
            return true;
        }
        try {
            return spec.get();
        } catch (IllegalStateException notLoaded) {
            return true;
        }
    }
}
