package dev.xcolorful.cgcmixin.overrider.forge.mixin;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.extras.ExtrasCapture;
import dev.xcolorful.cgcmixin.overrider.core.extras.ExtrasKind;
import dev.xcolorful.customgun.core.resource.data.data.AttachmentData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 为 CGC {@code AttachmentData} 的解析/复制补充 {@code extras} 挂载与复制。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = AttachmentData.class, remap = false)
public abstract class AttachmentDataMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "fromJsonReader", at = @At("HEAD"), remap = false)
    private void cgcmoverrider$pushFrame(CallbackInfo ci) {
        ExtrasCapture.push(ExtrasKind.ATTACHMENT);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "fromJsonReader", at = @At("RETURN"), remap = false)
    private void cgcmoverrider$completeFrame(CallbackInfoReturnable<AttachmentData> cir) {
        ExtrasCapture.completeAttachment(cir.getReturnValue());
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "copyTo", at = @At("RETURN"), remap = false)
    private void cgcmoverrider$copyExtras(CallbackInfoReturnable<AttachmentData> cir) {
        ExtrasCapture.copyExtras(this, cir.getReturnValue());
    }
}
