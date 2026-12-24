package dev.xcolorful.cgcmixin.overrider.core.skill.reload;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;

@NeedHumanReview
@PureAiGenerated
public enum PlainSkillDefinitionType {
    SKILL(0, "skills"),
    CONDITION(1, "conditions"),
    ACTION(2, "actions");

    private final int dataType;
    private final String directory;

    PlainSkillDefinitionType(int dataType, String directory) {
        this.dataType = dataType;
        this.directory = directory;
    }

    @NeedHumanReview
    @PureAiGenerated
    public int getDataType() {
        return this.dataType;
    }

    @NeedHumanReview
    @PureAiGenerated
    public String getDirectory() {
        return this.directory;
    }
}
