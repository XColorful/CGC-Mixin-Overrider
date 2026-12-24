package dev.xcolorful.cgcmixin.overrider.forgeclient.mixin;

import dev.xcolorful.cgcmixin.overrider.client.gui.tooltip.TooltipExtensionHelper;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.api.item.attachment.AttachmentTooltipMask;
import dev.xcolorful.customgun.client.gui.tooltip.attachment.AttachmentBaseInfoPart;
import dev.xcolorful.customgun.client.gui.tooltip.attachment.ClientAttachmentTooltip;
import net.minecraft.client.gui.Font;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * F27 配件 Tooltip 基础信息扩展：显示 {@code extras.ammo_types} 与 {@code switch_ammo_condition}。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = AttachmentBaseInfoPart.class, remap = false)
public abstract class AttachmentBaseInfoPartMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "build(Ldev/xcolorful/customgun/client/gui/tooltip/attachment/ClientAttachmentTooltip$Context;Lnet/minecraft/client/gui/Font;)V",
            at = @At("TAIL"), remap = false)
    private void cgcmoverrider$buildBaseInfo(ClientAttachmentTooltip.Context context, Font font,
                                             CallbackInfo ci) {
        TooltipExtensionHelper.buildAttachmentBaseInfo(context, font);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "measureHeight(Ldev/xcolorful/customgun/client/gui/tooltip/attachment/ClientAttachmentTooltip$Context;)I",
            at = @At("RETURN"), cancellable = true, remap = false)
    private void cgcmoverrider$measureBaseInfo(ClientAttachmentTooltip.Context context,
                                               CallbackInfoReturnable<Integer> cir) {
        if (!context.visibleParts.contains(AttachmentTooltipMask.BASE_INFO)) {
            return;
        }
        int extra = TooltipExtensionHelper.getHeight(context, context);
        if (extra > 0) {
            cir.setReturnValue(cir.getReturnValue() + extra);
        }
    }
}
