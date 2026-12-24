package dev.xcolorful.cgcmixin.overrider.core.hud;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.compat.placeholderapi.PlaceholderAPIForge;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

/**
 * F24 HUD 文本的 PlaceholderAPI 替换桥接（对应上游 {@code PapiManager} 的变量替换入口）。
 * <p>
 * 复用 F34 {@link PlaceholderAPIForge}，未安装插件或解析失败时返回原文本。
 * 注意 PlaceholderAPI 为 Bukkit 插件桥接，客户端独立运行时通常无法解析，此时保留原始占位符文本。
 */
@NeedHumanReview
@PureAiGenerated
public final class PapiManager {

    private PapiManager() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable String apply(@Nullable Player player, @Nullable String text) {
        if (text == null || text.isEmpty() || !text.contains("%") || player == null) {
            return text;
        }
        try {
            return PlaceholderAPIForge.setPlaceholders(player, text);
        } catch (RuntimeException error) {
            return text;
        }
    }
}
