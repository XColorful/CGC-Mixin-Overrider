package dev.xcolorful.cgcmixin.overrider.core.flashlight;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/**
 * F22 手电筒开关切换成功事件，供技能/动画/渲染扩展订阅。
 */
@NeedHumanReview
@PureAiGenerated
public record FlashlightSwitchEvent(
        ServerPlayer player,
        ItemStack gunItem,
        boolean enabled
) {
}
