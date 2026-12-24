package dev.xcolorful.cgcmixin.overrider.client.animation;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;

/**
 * F25 动画运行器速度访问接口，由客户端 Mixin 注入 {@code ObjectAnimationRunner} 实现。
 */
@NeedHumanReview
@PureAiGenerated
public interface AnimationSpeedAccess {

    @NeedHumanReview
    @PureAiGenerated
    void cgcmoverrider$setAnimationSpeed(float speed);

    @NeedHumanReview
    @PureAiGenerated
    float cgcmoverrider$getAnimationSpeed();
}
