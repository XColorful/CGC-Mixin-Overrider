package dev.xcolorful.cgcmixin.overrider.core.skill;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;
import java.util.Set;

/**
 * 反向触发条件（对应上游 {@code ReverseTriggerCondition}）。
 */
@NeedHumanReview
@PureAiGenerated
public enum ReverseTriggerCondition {
    NEED_TRIGGER_ONCE(Set.of()),
    NEED_NO_FAIL(Set.of()),
    BYPASS_LEAVE(Set.of());

    private final Set<ReverseTriggerCondition> declaredConflicts;

    ReverseTriggerCondition(Set<ReverseTriggerCondition> declaredConflicts) {
        this.declaredConflicts = declaredConflicts;
    }

    @NeedHumanReview
    @PureAiGenerated
    public Set<ReverseTriggerCondition> getConflicts() {
        if (this == NEED_TRIGGER_ONCE) {
            return Set.of(NEED_NO_FAIL);
        }
        if (this == NEED_NO_FAIL) {
            return Set.of(NEED_TRIGGER_ONCE);
        }
        return Set.of();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean checkValid(Set<ReverseTriggerCondition> conditions) {
        for (ReverseTriggerCondition condition : conditions) {
            for (ReverseTriggerCondition conflict : condition.getConflicts()) {
                if (conditions.contains(conflict)) {
                    return false;
                }
            }
        }
        return true;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable ReverseTriggerCondition fromString(@Nullable String text) {
        if (text == null) {
            return null;
        }
        try {
            return valueOf(text.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }
}
