package dev.xcolorful.cgcmixin.overrider.core.skill.action;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.skill.Skill;
import dev.xcolorful.cgcmixin.overrider.core.skill.SkillScheduler;
import dev.xcolorful.cgcmixin.overrider.core.skill.context.SkillContext;
import dev.xcolorful.cgcmixin.overrider.core.skill.expression.CameraTraceEvaluation;
import org.jetbrains.annotations.Nullable;

/**
 * 技能动作接口（对应上游 {@code Action}）。F14 将扩展完整动作库；当前 F12 提供接口、注册表与可执行子集。
 */
@NeedHumanReview
@PureAiGenerated
public interface Action {

    @NeedHumanReview
    @PureAiGenerated
    default int getDelay() {
        return 0;
    }

    @NeedHumanReview
    @PureAiGenerated
    void execute(Skill skill, SkillContext context) throws Exception;

    @NeedHumanReview
    @PureAiGenerated
    default void perform(Skill skill, SkillContext context) {
        if (!skill.isActive()) {
            return;
        }
        int delay = this.getDelay();
        Runnable runnable = () -> {
            if (!skill.isActive()) {
                return;
            }
            try {
                CameraTraceEvaluation.withFreshScope(context, () -> {
                    try {
                        this.execute(skill, context);
                    } catch (Exception exception) {
                        skill.reportExecutionError(exception);
                    }
                });
            } catch (RuntimeException exception) {
                skill.reportExecutionError(exception);
            }
        };
        if (delay <= 0) {
            runnable.run();
        } else {
            @Nullable SkillContext safeContext = context;
            SkillScheduler.schedule(skill, context.getSelf(), delay, runnable);
        }
    }
}
