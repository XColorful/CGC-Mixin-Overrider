package dev.xcolorful.cgcmixin.overrider.core.skill.condition;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.skill.context.SkillContext;

/**
 * 技能条件（对应上游 {@code Condition}）。
 */
@NeedHumanReview
@PureAiGenerated
public interface SkillCondition {

    @NeedHumanReview
    @PureAiGenerated
    boolean check(SkillContext context);
}
