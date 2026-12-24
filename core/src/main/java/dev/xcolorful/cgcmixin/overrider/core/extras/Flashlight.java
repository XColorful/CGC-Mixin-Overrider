package dev.xcolorful.cgcmixin.overrider.core.extras;

import com.google.gson.JsonObject;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import org.jetbrains.annotations.Nullable;

/**
 * 对应扩展数据 {@code flashlight}。
 */
@NeedHumanReview
@PureAiGenerated
public record Flashlight(
        boolean enable,
        float angle,
        float range,
        float luminance
) {

    @NeedHumanReview
    @PureAiGenerated
    public static Flashlight parse(@Nullable JsonObject raw, String context) {
        JsonObject object = raw == null ? new JsonObject() : raw;
        return new Flashlight(
                ExtrasJson.getBoolean(object, "enable", false, context),
                ExtrasJson.getFloat(object, "angle", 30.0f, context),
                ExtrasJson.getFloat(object, "range", 128.0f, context),
                ExtrasJson.getFloat(object, "luminance", 8.0f, context)
        );
    }
}
