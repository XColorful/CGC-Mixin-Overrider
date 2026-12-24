package dev.xcolorful.cgcmixin.overrider.forgeclient.mixin;

import dev.xcolorful.cgcmixin.overrider.client.animation.AnimationHooks;
import dev.xcolorful.cgcmixin.overrider.client.animation.statemachine.AnimationStateContextAccess;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.animation.ObjectAnimationRunner;
import dev.xcolorful.customgun.client.animation.controller.AnimController;
import dev.xcolorful.customgun.client.animation.statemachine.GunAnimStateContext;
import dev.xcolorful.customgun.client.api.animation.AnimationPlayType;
import dev.xcolorful.customgun.client.api.animation.statemachine.AnimStateContext;
import dev.xcolorful.customgun.client.api.animation.statemachine.AnimStateMachine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;

/**
 * F25 动画状态上下文扩展（对应上游 {@code MixinAnimationStateContext}）：
 * <ul>
 *     <li>动画重定向（{@code GunContextManager}）与下挂枪 {@code sub_} 前缀；</li>
 *     <li>按动画名应用换弹/瞄准/拉栓/切枪时间修饰；</li>
 *     <li>提供给技能/扩展动画使用的额外轨道列表。</li>
 * </ul>
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = AnimStateContext.class, remap = false)
public abstract class AnimationStateContextMixin implements AnimationStateContextAccess {

    @Unique
    private final ArrayList<Integer> cgcmoverrider$extraTracks = new ArrayList<>();

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public ArrayList<Integer> cgcmoverrider$getExtraTracks() {
        return this.cgcmoverrider$extraTracks;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Redirect(method = "runAnimation",
            at = @At(value = "INVOKE",
                    target = "Ldev/xcolorful/customgun/client/animation/controller/AnimController;runAnimation(ILjava/lang/String;Ldev/xcolorful/customgun/client/api/animation/AnimationPlayType;F)V"),
            remap = false)
    private void cgcmoverrider$redirectRunAnimation(AnimController controller, int track, String animationName,
                                                    AnimationPlayType playType, float transitionTimeS) {
        String resolved = AnimationHooks.resolveAnimationName(animationName, (AnimStateContext) (Object) this);
        controller.runAnimation(track, resolved, playType, transitionTimeS);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "runAnimation", at = @At("TAIL"), remap = false)
    private void cgcmoverrider$applyTimeModifier(String name, int track, boolean blending, int playType,
                                                 float transitionTime, CallbackInfo ci) {
        if (!((Object) this instanceof GunAnimStateContext gunContext)) {
            return;
        }
        if (!AnimationHooks.isTimeModifiedAnimation(name)) {
            return;
        }
        AnimStateMachine<?> stateMachine = ((AnimStateContext) (Object) this).getStateMachine();
        if (stateMachine == null) {
            return;
        }
        ObjectAnimationRunner runner = stateMachine.getAnimationController().getAnimation(track);
        if (runner == null) {
            return;
        }
        float modifier = AnimationHooks.getTimeModifier(gunContext, name);
        AnimationHooks.applyTimeModifier(runner, modifier);
    }
}
