package dev.xcolorful.cgcmixin.overrider.forgeclient.mixin;

import dev.xcolorful.cgcmixin.overrider.client.gui.tooltip.TooltipExtensionHelper;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.api.item.ammo.AmmoTooltipMask;
import dev.xcolorful.customgun.client.gui.tooltip.ammo.AmmoEnchantmentInfoPart;
import dev.xcolorful.customgun.client.gui.tooltip.ammo.ClientAmmoTooltip;
import net.minecraft.client.gui.Font;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * F27 弹药 Tooltip 增强：显示弹药数量/等级/最大堆叠，以及无限供弹与全类型弹药状态。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = AmmoEnchantmentInfoPart.class, remap = false)
public abstract class AmmoEnchantmentInfoPartMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "build(Ldev/xcolorful/customgun/client/gui/tooltip/ammo/ClientAmmoTooltip$Context;Lnet/minecraft/client/gui/Font;)V",
            at = @At("TAIL"), remap = false)
    private void cgcmoverrider$buildAmmoInfo(ClientAmmoTooltip.Context context, Font font, CallbackInfo ci) {
        TooltipExtensionHelper.buildAmmoEnchantmentInfo(context, font);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "measureHeight(Ldev/xcolorful/customgun/client/gui/tooltip/ammo/ClientAmmoTooltip$Context;)I",
            at = @At("RETURN"), cancellable = true, remap = false)
    private void cgcmoverrider$measureAmmoInfo(ClientAmmoTooltip.Context context,
                                               CallbackInfoReturnable<Integer> cir) {
        if (!context.visibleParts.contains(AmmoTooltipMask.ENCHANTMENT_INFO)) {
            return;
        }
        int extra = TooltipExtensionHelper.getHeight(context, context);
        if (extra > 0) {
            cir.setReturnValue(cir.getReturnValue() + extra);
        }
    }
}
