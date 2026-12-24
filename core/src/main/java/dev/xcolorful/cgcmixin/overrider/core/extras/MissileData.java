package dev.xcolorful.cgcmixin.overrider.core.extras;

import com.google.gson.JsonObject;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * 对应扩展数据 {@code missile}。
 */
@NeedHumanReview
@PureAiGenerated
public record MissileData(
        boolean isMissile,
        GuidanceType guidanceType,
        float guidanceStability,
        int guidanceDelay,
        String tvOverlayTexture,
        boolean tvRotationLock,
        boolean tvRotationClamp,
        float tvRotationClampModifier,
        FlightProfileType flightProfileType,
        float heightOffset,
        float climbDistance,
        int ascentAngle,
        int strikeAngle,
        float navigationGain,
        float maxSpeedPerTick,
        float minInput,
        float thrustPerTick,
        int fuel,
        float accelerationLimitPerTick,
        float proximityFuzeRange,
        int proximityFuzeArmingTicks,
        float proximityFuzeArmingDistance,
        List<String> targetableEntityTypes,
        boolean isSimpleLocking,
        boolean mustLocking,
        int lockingTime,
        int lockingRemainingTime,
        float maxLockingDistance,
        int jammableAngle,
        float maxJammableDistance,
        int maxOffAxisAngleOnLocking,
        int maxOffAxisAngleOnGuidance
) {

    @NeedHumanReview
    @PureAiGenerated
    public static MissileData parse(@Nullable JsonObject raw, String context) {
        JsonObject object = raw == null ? new JsonObject() : raw;
        return new MissileData(
                ExtrasJson.getBoolean(object, "is_missile", false, context),
                ExtrasJson.getEnum(object, "guidance_type", GuidanceType.ACTIVE_RADAR,
                        GuidanceType::fromString, context),
                ExtrasJson.getFloat(object, "guidance_stability", 0.0f, context),
                ExtrasJson.getInt(object, "guidance_delay", 20, context),
                ExtrasJson.getStringOrDefault(object, "tv_overlay_texture", "", context),
                ExtrasJson.getBoolean(object, "tv_rotation_lock", false, context),
                ExtrasJson.getBoolean(object, "tv_rotation_clamp", false, context),
                ExtrasJson.getFloat(object, "tv_rotation_clamp_modifier", 4.0f, context),
                ExtrasJson.getEnum(object, "flight_profile_type", FlightProfileType.PURE_PURSUIT,
                        FlightProfileType::fromString, context),
                ExtrasJson.getFloat(object, "height_offset", 0.0f, context),
                ExtrasJson.getFloat(object, "climb_distance", 32.0f, context),
                ExtrasJson.getInt(object, "ascent_angle", 75, context),
                ExtrasJson.getInt(object, "strike_angle", 25, context),
                ExtrasJson.getFloat(object, "navigation_gain", 1.0f, context),
                ExtrasJson.getFloat(object, "max_speed", 10.0f, context),
                ExtrasJson.getFloat(object, "min_input", 0.1f, context),
                ExtrasJson.getFloat(object, "thrust", 1.0f, context),
                ExtrasJson.getInt(object, "fuel", 200, context),
                ExtrasJson.getFloat(object, "acceleration_limit", 2.0f, context),
                ExtrasJson.getFloat(object, "proximity_fuze_range", 0.0f, context),
                ExtrasJson.getInt(object, "proximity_fuze_arming_ticks", 0, context),
                ExtrasJson.getFloat(object, "proximity_fuze_arming_distance", 0.0f, context),
                ExtrasJson.getStringList(object, "targetable_entity_types", context),
                ExtrasJson.getBoolean(object, "is_simple_locking", true, context),
                ExtrasJson.getBoolean(object, "must_locking", false, context),
                ExtrasJson.getInt(object, "locking_time", 20, context),
                ExtrasJson.getInt(object, "locking_remaining_time", 0, context),
                ExtrasJson.getFloat(object, "max_locking_distance", 256.0f, context),
                ExtrasJson.getInt(object, "jammable_angle", 30, context),
                ExtrasJson.getFloat(object, "max_jammable_distance", 128.0f, context),
                ExtrasJson.getInt(object, "max_off_axis_angle_on_locking", 15, context),
                ExtrasJson.getInt(object, "max_off_axis_angle_on_guidance", 90, context)
        );
    }
}
