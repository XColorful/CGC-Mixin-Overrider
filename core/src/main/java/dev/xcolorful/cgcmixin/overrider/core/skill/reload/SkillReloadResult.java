package dev.xcolorful.cgcmixin.overrider.core.skill.reload;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;

@NeedHumanReview
@PureAiGenerated
public final class SkillReloadResult {

    private final int serverSkills;
    private final int packSkills;
    private final SkillReloadSourceStatus serverStatus;
    private final SkillReloadSourceStatus hybridStatus;

    public SkillReloadResult(int serverSkills, int packSkills, SkillReloadSourceStatus serverStatus,
                             SkillReloadSourceStatus hybridStatus) {
        this.serverSkills = serverSkills;
        this.packSkills = packSkills;
        this.serverStatus = serverStatus;
        this.hybridStatus = hybridStatus;
    }

    public SkillReloadResult(int serverSkills, int packSkills, boolean success) {
        this(serverSkills, packSkills,
                success ? SkillReloadSourceStatus.SUCCESS : SkillReloadSourceStatus.FAILED,
                SkillReloadSourceStatus.UNSUPPORTED);
    }

    @NeedHumanReview
    @PureAiGenerated
    public int getServerSkills() {
        return this.serverSkills;
    }

    @NeedHumanReview
    @PureAiGenerated
    public int getPackSkills() {
        return this.packSkills;
    }

    @NeedHumanReview
    @PureAiGenerated
    public SkillReloadSourceStatus getServerStatus() {
        return this.serverStatus;
    }

    @NeedHumanReview
    @PureAiGenerated
    public SkillReloadSourceStatus getHybridStatus() {
        return this.hybridStatus;
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean isSuccess() {
        return this.serverStatus != SkillReloadSourceStatus.FAILED
                && this.hybridStatus != SkillReloadSourceStatus.FAILED;
    }
}
