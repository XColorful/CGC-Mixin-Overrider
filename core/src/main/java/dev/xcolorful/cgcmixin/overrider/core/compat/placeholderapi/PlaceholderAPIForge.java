package dev.xcolorful.cgcmixin.overrider.core.compat.placeholderapi;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

/**
 * PlaceholderAPI 占位符解析桥接（对应上游 PlaceholderAPIForge）。
 * 反射实现位于平台侧 {@link IPlaceholderAPIBackend}，core 只保留门面。
 */
@NeedHumanReview
@PureAiGenerated
public final class PlaceholderAPIForge {

    private static volatile IPlaceholderAPIBackend backend;

    private PlaceholderAPIForge() {
    }

    public static void setBackend(@Nullable IPlaceholderAPIBackend newBackend) {
        backend = newBackend;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isUsable() {
        IPlaceholderAPIBackend current = backend;
        return current != null && current.isUsable();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Nullable
    public static String setPlaceholders(@Nullable Player player, @Nullable String message) {
        IPlaceholderAPIBackend current = backend;
        if (current == null || message == null || message.isEmpty() || player == null) {
            return message;
        }
        return current.setPlaceholders(player, message);
    }
}
