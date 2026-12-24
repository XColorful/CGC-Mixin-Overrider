package dev.xcolorful.cgcmixin.overrider.core.compat.bukkit;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

@NeedHumanReview
@PureAiGenerated
public interface IBukkitBridge {

    @Nullable
    Entity bukkitToForge(@Nullable Object bukkitEntity);

    @Nullable
    Object forgeToBukkit(@Nullable Entity forgeEntity);

    boolean hasPermission(@Nullable Player player, @Nullable String permission);
}
