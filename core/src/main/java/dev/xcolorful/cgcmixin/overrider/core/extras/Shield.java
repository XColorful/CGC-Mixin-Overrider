package dev.xcolorful.cgcmixin.overrider.core.extras;

import com.google.gson.JsonObject;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import org.jetbrains.annotations.Nullable;

/**
 * 对应扩展数据 {@code shield}。
 */
@NeedHumanReview
@PureAiGenerated
public record Shield(
        float blockingAngle,
        ShieldBlockCondition blockingCondition,
        boolean canBeDisabledByAxes,
        float blockingPower,
        int cooldown,
        int baseDurabilityDamage,
        int extraDurabilityDamageOnBlocked
) {

    @NeedHumanReview
    @PureAiGenerated
    public static Shield parse(@Nullable JsonObject raw, String context) {
        JsonObject object = raw == null ? new JsonObject() : raw;
        return new Shield(
                ExtrasJson.getFloat(object, "blocking_angle", 90.0f, context),
                ExtrasJson.getEnum(object, "blocking_condition", ShieldBlockCondition.WHEN_AIMING,
                        ShieldBlockCondition::fromString, context),
                ExtrasJson.getBoolean(object, "can_be_disabled_by_axes", true, context),
                ExtrasJson.getFloat(object, "blocking_power", 1.0f, context),
                ExtrasJson.getInt(object, "cooldown", 100, context),
                ExtrasJson.getInt(object, "base_durability_damage", 1, context),
                ExtrasJson.getInt(object, "extra_durability_damage_on_blocked", 1, context)
        );
    }
}
