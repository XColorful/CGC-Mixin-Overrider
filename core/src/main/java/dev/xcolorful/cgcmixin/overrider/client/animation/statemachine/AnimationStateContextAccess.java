package dev.xcolorful.cgcmixin.overrider.client.animation.statemachine;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;

import java.util.ArrayList;

/**
 * F25 动画状态上下文扩展接口（对应上游 {@code IAccessorAnimationStateContext}），
 * 为技能/扩展动画预留额外轨道列表，由客户端 Mixin 注入 {@code AnimStateContext} 实现。
 */
@NeedHumanReview
@PureAiGenerated
public interface AnimationStateContextAccess {

    @NeedHumanReview
    @PureAiGenerated
    ArrayList<Integer> cgcmoverrider$getExtraTracks();
}
