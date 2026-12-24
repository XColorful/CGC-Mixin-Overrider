package dev.xcolorful.cgcmixin.overrider.core.underbarrel;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * F04 主枪/下挂枪切换成功事件，供后续渲染/动画/技能扩展订阅。
 */
@NeedHumanReview
@PureAiGenerated
public record UnderBarrelSwitchEvent(
        ServerPlayer player,
        ItemStack gunItem,
        boolean usingUnderBarrel,
        @Nullable ResourceLocation underBarrelGunLocation
) {
}
