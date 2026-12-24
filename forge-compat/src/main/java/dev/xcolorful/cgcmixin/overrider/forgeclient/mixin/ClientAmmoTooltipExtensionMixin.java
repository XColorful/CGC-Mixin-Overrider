package dev.xcolorful.cgcmixin.overrider.forgeclient.mixin;

import dev.xcolorful.cgcmixin.overrider.client.gui.tooltip.TooltipExtensionHelper;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.api.item.ammo.AmmoTooltipMask;
import dev.xcolorful.customgun.client.gui.tooltip.ammo.ClientAmmoTooltip;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * F27 弹药 Tooltip 扩展行渲染：按 ENCHANTMENT_INFO 起始 Y 绘制扩展文本。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = ClientAmmoTooltip.class, remap = false)
public abstract class ClientAmmoTooltipExtensionMixin {

    @Shadow
    @Final
    private ClientAmmoTooltip.Context context;

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "renderText", at = @At("TAIL"), remap = false)
    private void cgcmoverrider$renderExtensionText(int startX, int startY, CallbackInfo ci) {
        if (!this.context.visibleParts.contains(AmmoTooltipMask.ENCHANTMENT_INFO)) {
            return;
        }
        int currentY = startY;
        for (AmmoTooltipMask mask : this.context.visibleParts) {
            if (mask == AmmoTooltipMask.ENCHANTMENT_INFO) {
                break;
            }
            currentY += mask.getTooltipPart().measureHeight(this.context);
        }
        TooltipExtensionHelper.renderAmmoEnchantmentInfo(this.context, startX, currentY);
    }
}
