package dev.xcolorful.cgcmixin.overrider.forgeclient.mixin;

import dev.xcolorful.cgcmixin.overrider.client.gui.tooltip.TooltipExtensionHelper;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.api.item.attachment.AttachmentTooltipMask;
import dev.xcolorful.customgun.client.gui.tooltip.attachment.ClientAttachmentTooltip;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * F27 配件 Tooltip 扩展行渲染：按 BASE_INFO 起始 Y 绘制扩展文本。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = ClientAttachmentTooltip.class, remap = false)
public abstract class ClientAttachmentTooltipExtensionMixin {

    @Shadow
    @Final
    private ClientAttachmentTooltip.Context context;

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "renderText", at = @At("TAIL"), remap = false)
    private void cgcmoverrider$renderExtensionText(int startX, int startY, CallbackInfo ci) {
        if (!this.context.visibleParts.contains(AttachmentTooltipMask.BASE_INFO)) {
            return;
        }
        int currentY = startY;
        for (AttachmentTooltipMask mask : this.context.visibleParts) {
            if (mask == AttachmentTooltipMask.BASE_INFO) {
                break;
            }
            currentY += mask.getTooltipPart().measureHeight(this.context);
        }
        TooltipExtensionHelper.renderAttachmentBaseInfo(this.context, startX, currentY);
    }
}
