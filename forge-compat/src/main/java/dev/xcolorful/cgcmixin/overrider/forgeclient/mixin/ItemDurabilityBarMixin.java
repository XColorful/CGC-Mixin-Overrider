package dev.xcolorful.cgcmixin.overrider.forgeclient.mixin;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.durability.GunDurabilityManager;
import dev.xcolorful.customgun.core.api.item.IGun;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 通过原版 {@link Item} 耐久条钩子为 CGC 枪械渲染 {@code extras.durability} 耐久条
 * （对应上游 {@code MixinAbstractGunItem#isBarVisible/getBarWidth/getBarColor}）。
 * <p>
 * 仅拦截实现 {@link IGun} 的物品，不影响其他物品的原版/模组耐久条。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(Item.class)
public abstract class ItemDurabilityBarMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "isBarVisible", at = @At("HEAD"), cancellable = true)
    private void cgcmoverrider$isBarVisible(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (stack.getItem() instanceof IGun) {
            cir.setReturnValue(GunDurabilityManager.isBarVisible(stack));
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "getBarWidth", at = @At("HEAD"), cancellable = true)
    private void cgcmoverrider$getBarWidth(ItemStack stack, CallbackInfoReturnable<Integer> cir) {
        if (stack.getItem() instanceof IGun) {
            cir.setReturnValue(GunDurabilityManager.getBarWidth(stack));
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "getBarColor", at = @At("HEAD"), cancellable = true)
    private void cgcmoverrider$getBarColor(ItemStack stack, CallbackInfoReturnable<Integer> cir) {
        if (stack.getItem() instanceof IGun) {
            cir.setReturnValue(GunDurabilityManager.getBarColor(stack));
        }
    }
}
