package dev.xcolorful.cgcmixin.overrider.core.extras;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import dev.xcolorful.cgcmixin.overrider.CgcmOverrider;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.CustomGun;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * 扩展数据 JSON 容错读取工具：字段缺失时返回默认值，类型错误时记录警告并回退，
 * 避免单个错误字段导致整个枪包解析失败。
 */
@NeedHumanReview
@PureAiGenerated
final class ExtrasJson {

    private ExtrasJson() {
    }

    @NeedHumanReview
    @PureAiGenerated
    static boolean hasValue(JsonObject object, String key) {
        return object.has(key) && !object.get(key).isJsonNull();
    }

    @NeedHumanReview
    @PureAiGenerated
    static boolean getBoolean(JsonObject object, String key, boolean defaultValue, String context) {
        if (!hasValue(object, key)) {
            return defaultValue;
        }
        JsonElement element = object.get(key);
        if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isBoolean()) {
            warn(context, key, "boolean", element);
            return defaultValue;
        }
        return element.getAsBoolean();
    }

    @NeedHumanReview
    @PureAiGenerated
    static @Nullable Boolean getNullableBoolean(JsonObject object, String key, String context) {
        if (!hasValue(object, key)) {
            return null;
        }
        JsonElement element = object.get(key);
        if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isBoolean()) {
            warn(context, key, "boolean", element);
            return null;
        }
        return element.getAsBoolean();
    }

    @NeedHumanReview
    @PureAiGenerated
    static int getInt(JsonObject object, String key, int defaultValue, String context) {
        if (!hasValue(object, key)) {
            return defaultValue;
        }
        JsonElement element = object.get(key);
        if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isNumber()) {
            warn(context, key, "integer", element);
            return defaultValue;
        }
        JsonPrimitive primitive = element.getAsJsonPrimitive();
        double value = primitive.getAsDouble();
        if (value != Math.rint(value) || value < Integer.MIN_VALUE || value > Integer.MAX_VALUE) {
            warn(context, key, "integer", element);
            return defaultValue;
        }
        return (int) value;
    }

    @NeedHumanReview
    @PureAiGenerated
    static long getLong(JsonObject object, String key, long defaultValue, String context) {
        if (!hasValue(object, key)) {
            return defaultValue;
        }
        JsonElement element = object.get(key);
        if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isNumber()) {
            warn(context, key, "long", element);
            return defaultValue;
        }
        double value = element.getAsJsonPrimitive().getAsDouble();
        if (value != Math.rint(value) || value < Long.MIN_VALUE || value > Long.MAX_VALUE) {
            warn(context, key, "long", element);
            return defaultValue;
        }
        return element.getAsJsonPrimitive().getAsLong();
    }

    @NeedHumanReview
    @PureAiGenerated
    static float getFloat(JsonObject object, String key, float defaultValue, String context) {
        if (!hasValue(object, key)) {
            return defaultValue;
        }
        JsonElement element = object.get(key);
        if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isNumber()) {
            warn(context, key, "number", element);
            return defaultValue;
        }
        return element.getAsJsonPrimitive().getAsFloat();
    }

    @NeedHumanReview
    @PureAiGenerated
    static @Nullable Float getNullableFloat(JsonObject object, String key, String context) {
        if (!hasValue(object, key)) {
            return null;
        }
        JsonElement element = object.get(key);
        if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isNumber()) {
            warn(context, key, "number", element);
            return null;
        }
        return element.getAsJsonPrimitive().getAsFloat();
    }

    @NeedHumanReview
    @PureAiGenerated
    static double getDouble(JsonObject object, String key, double defaultValue, String context) {
        if (!hasValue(object, key)) {
            return defaultValue;
        }
        JsonElement element = object.get(key);
        if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isNumber()) {
            warn(context, key, "number", element);
            return defaultValue;
        }
        return element.getAsJsonPrimitive().getAsDouble();
    }

    @NeedHumanReview
    @PureAiGenerated
    static @Nullable String getString(JsonObject object, String key, String context) {
        if (!hasValue(object, key)) {
            return null;
        }
        JsonElement element = object.get(key);
        if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isString()) {
            warn(context, key, "string", element);
            return null;
        }
        return element.getAsString();
    }

    @NeedHumanReview
    @PureAiGenerated
    static String getStringOrDefault(JsonObject object, String key, String defaultValue, String context) {
        String value = getString(object, key, context);
        return value == null ? defaultValue : value;
    }

    @NeedHumanReview
    @PureAiGenerated
    static @Nullable ResourceLocation getResourceLocation(JsonObject object, String key, String context) {
        String value = getString(object, key, context);
        if (value == null) {
            return null;
        }
        ResourceLocation location = CustomGun.getMcRegistry().createResourceLocation(value);
        if (location == null) {
            CgcmOverrider.LOGGER.warn("[cgcmoverrider] Malformed extras field '{}.{}': invalid resource location '{}'", context, key, value);
        }
        return location;
    }

    @NeedHumanReview
    @PureAiGenerated
    static @Nullable List<String> getStringListOrNull(JsonObject object, String key, String context) {
        if (!hasValue(object, key)) {
            return null;
        }
        JsonElement element = object.get(key);
        if (!element.isJsonArray()) {
            warn(context, key, "string array", element);
            return null;
        }
        JsonArray array = element.getAsJsonArray();
        List<String> result = new ArrayList<>(array.size());
        for (int i = 0; i < array.size(); i++) {
            JsonElement item = array.get(i);
            if (item.isJsonPrimitive() && item.getAsJsonPrimitive().isString()) {
                result.add(item.getAsString());
            } else {
                CgcmOverrider.LOGGER.warn("[cgcmoverrider] Malformed extras field '{}.{}[{}]': expected string, got {}", context, key, i, item);
            }
        }
        return List.copyOf(result);
    }

    @NeedHumanReview
    @PureAiGenerated
    static List<String> getStringList(JsonObject object, String key, String context) {
        List<String> list = getStringListOrNull(object, key, context);
        return list == null ? List.of() : list;
    }

    @NeedHumanReview
    @PureAiGenerated
    static int @Nullable [] getIntArrayOrNull(JsonObject object, String key, String context) {
        if (!hasValue(object, key)) {
            return null;
        }
        JsonElement element = object.get(key);
        if (!element.isJsonArray()) {
            warn(context, key, "integer array", element);
            return null;
        }
        JsonArray array = element.getAsJsonArray();
        List<Integer> values = new ArrayList<>(array.size());
        for (int i = 0; i < array.size(); i++) {
            JsonElement item = array.get(i);
            if (!item.isJsonPrimitive() || !item.getAsJsonPrimitive().isNumber()) {
                CgcmOverrider.LOGGER.warn("[cgcmoverrider] Malformed extras field '{}.{}[{}]': expected integer, got {}", context, key, i, item);
                continue;
            }
            JsonPrimitive primitive = item.getAsJsonPrimitive();
            double value = primitive.getAsDouble();
            if (value != Math.rint(value) || value < Integer.MIN_VALUE || value > Integer.MAX_VALUE) {
                CgcmOverrider.LOGGER.warn("[cgcmoverrider] Malformed extras field '{}.{}[{}]': expected integer, got {}", context, key, i, item);
                continue;
            }
            values.add((int) value);
        }
        int[] result = new int[values.size()];
        for (int i = 0; i < values.size(); i++) {
            result[i] = values.get(i);
        }
        return result;
    }

    @NeedHumanReview
    @PureAiGenerated
    static @Nullable JsonObject getObject(JsonObject object, String key, String context) {
        if (!hasValue(object, key)) {
            return null;
        }
        JsonElement element = object.get(key);
        if (!element.isJsonObject()) {
            warn(context, key, "object", element);
            return null;
        }
        return element.getAsJsonObject();
    }

    @NeedHumanReview
    @PureAiGenerated
    static <T> @Nullable List<T> getObjectListOrNull(JsonObject object, String key, String context,
                                                     Function<JsonObject, T> parser) {
        if (!hasValue(object, key)) {
            return null;
        }
        JsonElement element = object.get(key);
        if (!element.isJsonArray()) {
            warn(context, key, "object array", element);
            return null;
        }
        JsonArray array = element.getAsJsonArray();
        List<T> result = new ArrayList<>(array.size());
        for (int i = 0; i < array.size(); i++) {
            JsonElement item = array.get(i);
            if (!item.isJsonObject()) {
                CgcmOverrider.LOGGER.warn("[cgcmoverrider] Malformed extras field '{}.{}[{}]': expected object, got {}", context, key, i, item);
                continue;
            }
            T parsed = parser.apply(item.getAsJsonObject());
            if (parsed != null) {
                result.add(parsed);
            }
        }
        return List.copyOf(result);
    }

    @NeedHumanReview
    @PureAiGenerated
    static <T> T getEnum(JsonObject object, String key, T defaultValue,
                         Function<String, @Nullable T> parser, String context) {
        if (!hasValue(object, key)) {
            return defaultValue;
        }
        JsonElement element = object.get(key);
        if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isString()) {
            warn(context, key, "string enum", element);
            return defaultValue;
        }
        String raw = element.getAsString();
        T parsed = parser.apply(raw);
        if (parsed == null) {
            CgcmOverrider.LOGGER.warn("[cgcmoverrider] Malformed extras field '{}.{}': unknown enum value '{}'", context, key, raw);
            return defaultValue;
        }
        return parsed;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void warn(String context, String key, String expected, JsonElement actual) {
        CgcmOverrider.LOGGER.warn("[cgcmoverrider] Malformed extras field '{}.{}': expected {}, got {}",
                context, key, expected, actual);
    }
}
