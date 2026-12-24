package dev.xcolorful.cgcmixin.overrider.core.compat.bukkit;

import dev.xcolorful.cgcmixin.overrider.CgcmOverrider;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import org.jetbrains.annotations.Nullable;

/**
 * Bukkit / Spigot 混合端探测入口（对应上游 BukkitHelper）。
 * 平台侧适配器由加载器入口注册；纯 Forge 环境下始终返回不可用，不抛异常。
 */
@NeedHumanReview
@PureAiGenerated
public final class BukkitHelper {

    private static volatile IBukkitPlatform platform;

    private BukkitHelper() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void init(IBukkitPlatform bukkitPlatform) {
        platform = bukkitPlatform;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean hasBukkit() {
        IBukkitPlatform current = platform;
        if (current == null) return false;
        try {
            return current.isBukkitAvailable();
        } catch (RuntimeException | LinkageError error) {
            CgcmOverrider.LOGGER.debug("Bukkit API availability probe failed", error);
            return false;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isPluginEnabled(@Nullable String pluginName) {
        if (pluginName == null || pluginName.isEmpty()) return false;
        IBukkitPlatform current = platform;
        if (current == null) return false;
        try {
            return current.isPluginEnabled(pluginName);
        } catch (RuntimeException | LinkageError error) {
            CgcmOverrider.LOGGER.debug("Bukkit plugin probe failed for {}", pluginName, error);
            return false;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @Nullable
    public static ClassLoader getPluginClassLoader(@Nullable String pluginName) {
        if (pluginName == null || pluginName.isEmpty()) return null;
        IBukkitPlatform current = platform;
        if (current == null) return null;
        try {
            return current.getPluginClassLoader(pluginName);
        } catch (RuntimeException | LinkageError error) {
            CgcmOverrider.LOGGER.debug("Bukkit plugin classloader probe failed for {}", pluginName, error);
            return null;
        }
    }
}
