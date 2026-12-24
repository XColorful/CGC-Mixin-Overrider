package dev.xcolorful.cgcmixin.overrider.forgeclient.mixin;

import dev.xcolorful.cgcmixin.overrider.client.gui.tooltip.TooltipExtensionHelper;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.api.item.gun.GunTooltipMask;
import dev.xcolorful.customgun.client.gui.tooltip.gun.ClientGunTooltip;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * F27 枪械 Tooltip 扩展行渲染：在 CGC 的 {@code renderText} 末尾按 BASE_INFO 的起始 Y
 * 绘制 {@link TooltipExtensionHelper} 生成的自定义子弹数据行。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = ClientGunTooltip.class, remap = false)
public abstract class ClientGunTooltipExtensionMixin {

    @Shadow
    @Final
    private ClientGunTooltip.Context context;

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "renderText", at = @At("TAIL"), remap = false)
    private void cgcmoverrider$renderExtensionText(int startX, int startY, CallbackInfo ci) {
        if (!this.context.visibleParts.contains(GunTooltipMask.BASE_INFO)) {
            return;
        }
        int currentY = startY;
        for (GunTooltipMask mask : this.context.visibleParts) {
            if (mask == GunTooltipMask.BASE_INFO) {
                break;
            }
            currentY += mask.getTooltipPart().measureHeight(this.context);
        }
        TooltipExtensionHelper.renderGunBaseInfo(this.context, startX, currentY);
    }
}
