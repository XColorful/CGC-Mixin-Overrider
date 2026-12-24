package dev.xcolorful.cgcmixin.overrider.core.compat.placeholderapi;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

@NeedHumanReview
@PureAiGenerated
public interface IPlaceholderAPIBackend {

    boolean isUsable();

    @Nullable
    String setPlaceholders(@Nullable Player player, @Nullable String message);
}
