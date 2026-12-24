package dev.xcolorful.cgcmixin.overrider.client.config;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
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
        builder.startBuild("Scope Shader Settings");

        builder.addComments(
                "Keep separate shader histories for the main view and magnified scopes to reduce flickering.",
                "Uses additional VRAM. Disable this if you encounter visual glitches or freezes.",
                "Requires a full game restart."
        );
        FLICKER_FIX = builder.addConfig("enableScopeShaderFlickerFix", true);

        builder.addComments(
                "Preload scope shaders when entering a world or dimension to reduce stuttering when first aiming.",
                "May increase loading time and uses VRAM earlier. Disable this to defer loading until first use.",
                "Requires a full game restart."
        );
        PRELOAD = builder.addConfig("preloadScopeShaderResources", true);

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
