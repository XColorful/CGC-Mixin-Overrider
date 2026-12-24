package dev.xcolorful.cgcmixin.overrider.forge.mixin;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.extras.ExtrasCapture;
import dev.xcolorful.cgcmixin.overrider.core.extras.ExtrasKind;
import dev.xcolorful.customgun.core.resource.data.index.AttachmentIndex;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 为 CGC {@code AttachmentIndex} 解析/复制扩展元数据字段（misc 等）。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = AttachmentIndex.class, remap = false)
public abstract class AttachmentIndexMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "fromJsonReader", at = @At("HEAD"), remap = false)
    private void cgcmoverrider$pushFrame(CallbackInfo ci) {
        ExtrasCapture.push(ExtrasKind.ATTACHMENT_INDEX);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "fromJsonReader", at = @At("RETURN"), remap = false)
    private void cgcmoverrider$completeFrame(CallbackInfoReturnable<AttachmentIndex> cir) {
        ExtrasCapture.completeIndex(cir.getReturnValue(), 40.0f, "attachment_index");
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "copyTo", at = @At("RETURN"), remap = false)
    private void cgcmoverrider$copyExtras(CallbackInfoReturnable<AttachmentIndex> cir) {
        ExtrasCapture.copyExtras(this, cir.getReturnValue());
    }
}
