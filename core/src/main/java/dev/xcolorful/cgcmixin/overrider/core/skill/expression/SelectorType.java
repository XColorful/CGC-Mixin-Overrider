package dev.xcolorful.cgcmixin.overrider.core.skill.expression;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;

/**
 * 表达式选择器类型（对应上游 {@code SelectorType}）。
 */
@NeedHumanReview
@PureAiGenerated
public enum SelectorType {
    SELF("self"),
    RAW_TARGET("raw_target"),
    TARGET("target"),
    BULLET("bullet"),
    BULLET_PREDICATE("bullet_predicate"),
    RAYCAST("raycast"),
    ENTITY("entity"),
    FIXED_POS("fixed_pos"),
    VANILLA("vanilla"),
    NULL("null"),
    LOCKING_TARGET("locking_target");

    private final String serializedName;

    SelectorType(String serializedName) {
        this.serializedName = serializedName;
    }

    @NeedHumanReview
    @PureAiGenerated
    public String getSerializedName() {
        return this.serializedName;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable SelectorType fromName(@Nullable String name) {
        if (name == null) {
            return null;
        }
        String normalized = name.trim().toLowerCase(Locale.ROOT);
        for (SelectorType type : values()) {
            if (type.serializedName.equals(normalized) || type.name().toLowerCase(Locale.ROOT).equals(normalized)) {
                return type;
            }
        }
        return null;
    }
}
