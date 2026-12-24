package dev.xcolorful.cgcmixin.overrider.core.compat.bukkit;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import org.jetbrains.annotations.Nullable;

/**
 * 平台侧 Bukkit 环境探测接口，由加载器适配层注册；core 只通过该接口访问探测能力，不引用 Bukkit 类型。
 */
@NeedHumanReview
@PureAiGenerated
public interface IBukkitPlatform {

    @NeedHumanReview
    @PureAiGenerated
    boolean isBukkitAvailable();

    @NeedHumanReview
    @PureAiGenerated
    boolean isPluginEnabled(String pluginName);

    @NeedHumanReview
    @PureAiGenerated
    @Nullable
    ClassLoader getPluginClassLoader(String pluginName);
}
