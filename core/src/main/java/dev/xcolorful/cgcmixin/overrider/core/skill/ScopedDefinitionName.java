package dev.xcolorful.cgcmixin.overrider.core.skill;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;

/**
 * 带作用域的技能定义名称（对应上游 {@code ScopedDefinitionName}）。
 */
@NeedHumanReview
@PureAiGenerated
public record ScopedDefinitionName(String scope, String name) {

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public String toString() {
        return this.scope + ":" + this.name;
    }
}
