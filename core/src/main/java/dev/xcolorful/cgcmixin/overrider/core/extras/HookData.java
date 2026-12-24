package dev.xcolorful.cgcmixin.overrider.core.extras;

import com.google.gson.JsonObject;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import org.jetbrains.annotations.Nullable;

/**
 * 对应扩展数据 {@code hook}。
 */
@NeedHumanReview
@PureAiGenerated
public record HookData(
        boolean isHook,
        float maxLength,
        HookType type,
        double force,
        boolean runLock,
        boolean jumpLock,
        boolean reloadLock,
        boolean inspectLock,
        boolean moveLock,
        boolean inventoryLock,
        float accelerationPerTick
) {

    @NeedHumanReview
    @PureAiGenerated
    public static HookData parse(@Nullable JsonObject raw, String context) {
        JsonObject object = raw == null ? new JsonObject() : raw;
        return new HookData(
                ExtrasJson.getBoolean(object, "is_hook", false, context),
                ExtrasJson.getFloat(object, "max_length", 32.0f, context),
                ExtrasJson.getEnum(object, "type", HookType.CHASING, HookType::fromString, context),
                ExtrasJson.getDouble(object, "force", 1.0, context),
                ExtrasJson.getBoolean(object, "run_lock", false, context),
                ExtrasJson.getBoolean(object, "jump_lock", false, context),
                ExtrasJson.getBoolean(object, "reload_lock", false, context),
                ExtrasJson.getBoolean(object, "inspect_lock", false, context),
                ExtrasJson.getBoolean(object, "move_lock", false, context),
                ExtrasJson.getBoolean(object, "inventory_lock", false, context),
                ExtrasJson.getFloat(object, "acceleration", 2.0f, context)
        );
    }
}
