package dev.xcolorful.cgcmixin.overrider.core.extras;

import com.google.gson.JsonObject;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import org.jetbrains.annotations.Nullable;

/**
 * 对应扩展数据 {@code aim_shake}。
 */
@NeedHumanReview
@PureAiGenerated
public record AimShake(
        long delay,
        float amplitudeYRot,
        float amplitudeXRot,
        float frequencyHz,
        float randomness,
        boolean dynamicPhaseOffset,
        @Nullable Float phaseOffsetYRot,
        @Nullable Float phaseOffsetXRot
) {

    @NeedHumanReview
    @PureAiGenerated
    public static AimShake parse(@Nullable JsonObject raw, String context) {
        JsonObject object = raw == null ? new JsonObject() : raw;
        return new AimShake(
                ExtrasJson.getLong(object, "delay", 0L, context),
                ExtrasJson.getFloat(object, "amplitude_y_rot", 0.0f, context),
                ExtrasJson.getFloat(object, "amplitude_x_rot", 0.0f, context),
                ExtrasJson.getFloat(object, "frequency_hz", 0.5f, context),
                ExtrasJson.getFloat(object, "randomness", 0.1f, context),
                ExtrasJson.getBoolean(object, "dynamic_phase_offset", true, context),
                ExtrasJson.getNullableFloat(object, "phase_offset_y_rot", context),
                ExtrasJson.getNullableFloat(object, "phase_offset_x_rot", context)
        );
    }
}
