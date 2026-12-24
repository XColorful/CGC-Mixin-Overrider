package dev.xcolorful.cgcmixin.overrider.core.compat.placeholderapi;

import dev.xcolorful.cgcmixin.overrider.CgcmOverrider;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.compat.bukkit.BukkitHelper;

/**
 * PlaceholderAPI 插件可用性探测（对应上游 PlaceholderAPIHelper）。
 * PlaceholderAPI 是 Bukkit 插件而非 Forge 模组，因此通过 Bukkit 插件管理器检测，不依赖静态缓存。
 */
@NeedHumanReview
@PureAiGenerated
public final class PlaceholderAPIHelper {

    public static final String PLUGIN_NAME = "PlaceholderAPI";

    private PlaceholderAPIHelper() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean hasPlaceholderAPI() {
        try {
            return BukkitHelper.hasBukkit() && BukkitHelper.isPluginEnabled(PLUGIN_NAME);
        } catch (RuntimeException | LinkageError error) {
            CgcmOverrider.LOGGER.debug("PlaceholderAPI availability probe failed", error);
            return false;
        }
    }
}
