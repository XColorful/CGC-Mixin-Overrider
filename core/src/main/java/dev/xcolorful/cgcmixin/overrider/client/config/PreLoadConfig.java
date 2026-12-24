package dev.xcolorful.cgcmixin.overrider.client.config;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.config.ClientModConfigTag;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.config.IModConfigSpec;
import dev.xcolorful.customgun.core.api.config.IModConfigSpecBuilder;

/**
 * 预加载配置定义（对应上游 PreLoadConfig）。
 * <p>
 * 上游使用独立的预加载配置文件以便在默认枪包状态机替换前读取；CGC 配置构建器只提供
 * CLIENT/COMMON/SERVER 三类配置，这里合并注册到 CLIENT 配置的 PreLoad Settings 分组。
 * 消费逻辑见 {@code DefaultStateMachineReplacement}（F25）。
 */
@NeedHumanReview
@PureAiGenerated
public final class PreLoadConfig {

    public static IModConfigSpec<Boolean> ENABLE_DEFAULT_STATE_MACHINE_REPLACEMENT;

    private PreLoadConfig() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void init(IModConfigSpecBuilder builder) {
        builder.startBuild(ClientModConfigTag.preLoadSettings_path);

        builder.addComment(ClientModConfigTag.enableDefaultStateMachineReplacement_comment);
        ENABLE_DEFAULT_STATE_MACHINE_REPLACEMENT = builder.addConfig(ClientModConfigTag.enableDefaultStateMachineReplacement_path, false);

        builder.finishBuild();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isDefaultStateMachineReplacementEnabled() {
        if (ENABLE_DEFAULT_STATE_MACHINE_REPLACEMENT == null) {
            return false;
        }
        try {
            return ENABLE_DEFAULT_STATE_MACHINE_REPLACEMENT.get();
        } catch (IllegalStateException notLoaded) {
            return false;
        }
    }
}
