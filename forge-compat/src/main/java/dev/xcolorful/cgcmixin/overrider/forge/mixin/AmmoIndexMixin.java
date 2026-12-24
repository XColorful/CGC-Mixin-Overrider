package dev.xcolorful.cgcmixin.overrider.forge.mixin;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.extras.ExtrasCapture;
import dev.xcolorful.cgcmixin.overrider.core.extras.ExtrasKind;
import dev.xcolorful.customgun.core.resource.data.index.AmmoIndex;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 为 CGC {@code AmmoIndex} 解析/复制扩展元数据字段（preview 等，默认预览缩放 30）。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = AmmoIndex.class, remap = false)
public abstract class AmmoIndexMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "fromJsonReader", at = @At("HEAD"), remap = false)
    private void cgcmoverrider$pushFrame(CallbackInfo ci) {
        ExtrasCapture.push(ExtrasKind.AMMO_INDEX);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "fromJsonReader", at = @At("RETURN"), remap = false)
    private void cgcmoverrider$completeFrame(CallbackInfoReturnable<AmmoIndex> cir) {
        ExtrasCapture.completeIndex(cir.getReturnValue(), 30.0f, "ammo_index");
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "copyTo", at = @At("RETURN"), remap = false)
    private void cgcmoverrider$copyExtras(CallbackInfoReturnable<AmmoIndex> cir) {
        ExtrasCapture.copyExtras(this, cir.getReturnValue());
    }
}
