package dev.xcolorful.cgcmixin.overrider.core.compat.mythicmobs;

import dev.xcolorful.cgcmixin.overrider.CgcmOverrider;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.compat.bukkit.BukkitHelper;

/**
 * MythicMobs 插件可用性探测（对应上游 MythicMobsHelper）。
 * MythicMobs 是 Bukkit 插件而非 Forge 模组，因此通过 Bukkit 插件管理器检测，不依赖静态缓存。
 */
@NeedHumanReview
@PureAiGenerated
public final class MythicMobsHelper {

    public static final String PLUGIN_NAME = "MythicMobs";

    private MythicMobsHelper() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean hasMythicMobs() {
        try {
            return BukkitHelper.hasBukkit() && BukkitHelper.isPluginEnabled(PLUGIN_NAME);
        } catch (RuntimeException | LinkageError error) {
            CgcmOverrider.LOGGER.debug("MythicMobs availability probe failed", error);
            return false;
        }
    }
}
