package dev.xcolorful.cgcmixin.overrider.client.durability;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.api.text.tooltip.TooltipTag;
import dev.xcolorful.cgcmixin.overrider.core.extras.ExtrasLookup;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtraHolder;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtrasNbt;
import dev.xcolorful.customgun.client.api.event.IItemTooltipEvent;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.gun.IGunGetter;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/**
 * 为声明了 {@code extras.durability > 0} 的枪械物品追加剩余耐久 Tooltip。
 * <p>
 * 原版耐久条由客户端 {@code Item} Mixin 渲染，受 {@code show_vanilla_damage_bar} 控制；
 * 此处 Tooltip 只展示剩余耐久，不影响 CGC 既有枪械自定义 Tooltip。
 */
@NeedHumanReview
@PureAiGenerated
public final class DurabilityTooltipHandler {

    private DurabilityTooltipHandler() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void appendTooltip(IItemTooltipEvent event) {
        ItemStack gunItem = event.getItemStack();
        if (IGunGetter.fromItemStack(gunItem) == null) {
            return;
        }
        GunExtraHolder extras = ExtrasLookup.getGunExtras(gunItem);
        int maxDurability = extras.durability();
        if (maxDurability <= 0) {
            return;
        }
        int remaining = Math.max(0, maxDurability - GunExtrasNbt.getDurabilityDamage(gunItem));
        event.getToolTip().add(Component.translatable(TooltipTag.DURABILITY, remaining, maxDurability)
                .withStyle(ChatFormatting.GRAY));
    }
}
