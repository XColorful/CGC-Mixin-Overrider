package dev.xcolorful.cgcmixin.overrider.core.compat.bukkit;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

/**
 * Bukkit 与 Forge 实体桥接入口（对应上游 BukkitForge）。
 * 具体反射实现由平台侧 {@link IBukkitBridge} 提供，core 只保留门面。
 */
@NeedHumanReview
@PureAiGenerated
public final class BukkitForge {

    private static volatile IBukkitBridge bridge;

    private BukkitForge() {
    }

    public static void setBridge(@Nullable IBukkitBridge newBridge) {
        bridge = newBridge;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Nullable
    public static Entity bukkitToForge(@Nullable Object bukkitEntity) {
        IBukkitBridge current = bridge;
        if (current == null || bukkitEntity == null || !BukkitHelper.hasBukkit()) return null;
        return current.bukkitToForge(bukkitEntity);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Nullable
    public static Object forgeToBukkit(@Nullable Entity forgeEntity) {
        IBukkitBridge current = bridge;
        if (current == null || forgeEntity == null || !BukkitHelper.hasBukkit()) return null;
        return current.forgeToBukkit(forgeEntity);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean hasPermission(@Nullable Player player, @Nullable String permission) {
        IBukkitBridge current = bridge;
        if (current == null || player == null || permission == null || !BukkitHelper.hasBukkit()) return false;
        return current.hasPermission(player, permission);
    }
}
