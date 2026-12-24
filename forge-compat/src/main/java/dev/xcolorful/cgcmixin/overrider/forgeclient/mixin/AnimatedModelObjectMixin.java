package dev.xcolorful.cgcmixin.overrider.forgeclient.mixin;

import dev.xcolorful.cgcmixin.overrider.client.animation.ModelTranslateListenerOverride;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.api.animation.AnimationChannelType;
import dev.xcolorful.customgun.client.api.animation.listener.IAnimationListener;
import dev.xcolorful.customgun.client.model.AnimatedModelObject;
import dev.xcolorful.customgun.client.model.bedrock.BedrockPart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * F26 模型位移监听覆盖接入：把 CGC 默认 {@code ModelTranslateListener} 替换为
 * {@link ModelTranslateListenerOverride}，保留原有位移语义并开放变换钩子。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = AnimatedModelObject.class, remap = false)
public abstract class AnimatedModelObjectMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "supplyListeners", at = @At("RETURN"), cancellable = true, remap = false)
    private void cgcmoverrider$replaceTranslateListener(String nodeName,
                                                        AnimationChannelType type,
                                                        CallbackInfoReturnable<IAnimationListener> cir) {
        if (type != AnimationChannelType.TRANSLATION) {
            return;
        }
        if (!(cir.getReturnValue() instanceof dev.xcolorful.customgun.client.animation.listener.model.ModelTranslateListener)) {
            return;
        }
        AnimatedModelObject model = (AnimatedModelObject) (Object) this;
        BedrockPart node = model.getNode(nodeName);
        if (node == null) {
            return;
        }
        cir.setReturnValue(new ModelTranslateListenerOverride(model, node, nodeName));
    }
}
