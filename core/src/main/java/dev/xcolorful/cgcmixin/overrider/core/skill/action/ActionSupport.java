package dev.xcolorful.cgcmixin.overrider.core.skill.action;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.skill.context.SkillContext;
import dev.xcolorful.cgcmixin.overrider.core.skill.expression.ExpressionData;
import dev.xcolorful.cgcmixin.overrider.core.skill.expression.ExpressionHelper;
import dev.xcolorful.cgcmixin.overrider.core.skill.expression.SelectorData;
import dev.xcolorful.cgcmixin.overrider.core.skill.expression.SelectorInstance;
import dev.xcolorful.cgcmixin.overrider.core.skill.yaml.YamlNode;
import dev.xcolorful.customgun.CustomGun;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * F14 动作配置读取与表达式求值辅助工具。
 */
@NeedHumanReview
@PureAiGenerated
public final class ActionSupport {

    private ActionSupport() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable YamlNode field(@Nullable YamlNode node, String key) {
        if (node == null || !node.isMap()) {
            return null;
        }
        YamlNode exact = node.get(key);
        return exact != null ? exact : node.getIgnoreCase(key);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static String stringField(@Nullable YamlNode node, String key, String fallback) {
        YamlNode value = field(node, key);
        return value == null ? fallback : value.asString(fallback);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable String stringOrNull(@Nullable YamlNode node, String key) {
        YamlNode value = field(node, key);
        if (value == null || value.isNull()) {
            return null;
        }
        return value.asString();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean boolField(@Nullable YamlNode node, String key, boolean fallback) {
        YamlNode value = field(node, key);
        return value == null ? fallback : value.asBoolean(fallback);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable Boolean boolOrNull(@Nullable YamlNode node, String key) {
        YamlNode value = field(node, key);
        if (value == null || value.isNull()) {
            return null;
        }
        if (!value.isScalar()) {
            return null;
        }
        String text = value.asString().trim();
        if ("true".equalsIgnoreCase(text)) {
            return Boolean.TRUE;
        }
        if ("false".equalsIgnoreCase(text)) {
            return Boolean.FALSE;
        }
        return null;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static int intField(@Nullable YamlNode node, String key, int fallback) {
        YamlNode value = field(node, key);
        return value == null ? fallback : value.asInt(fallback);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable Integer intOrNull(@Nullable YamlNode node, String key) {
        YamlNode value = field(node, key);
        if (value == null || value.isNull()) {
            return null;
        }
        if (value.isScalar()) {
            try {
                return Integer.parseInt(value.asString().trim());
            } catch (NumberFormatException ignored) {
                return null;
            }
        }
        return null;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static float floatField(@Nullable YamlNode node, String key, float fallback) {
        YamlNode value = field(node, key);
        return value == null ? fallback : (float) value.asDouble(fallback);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static double doubleField(@Nullable YamlNode node, String key, double fallback) {
        YamlNode value = field(node, key);
        return value == null ? fallback : value.asDouble(fallback);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static long longField(@Nullable YamlNode node, String key, long fallback) {
        YamlNode value = field(node, key);
        if (value == null || value.isNull() || !value.isScalar()) {
            return fallback;
        }
        try {
            return Long.parseLong(value.asString().trim());
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable Float floatOrNull(@Nullable YamlNode node, String key) {
        YamlNode value = field(node, key);
        if (value == null || value.isNull() || !value.isScalar()) {
            return null;
        }
        try {
            return Float.parseFloat(value.asString().trim());
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static List<String> stringList(@Nullable YamlNode node, String key) {
        YamlNode value = field(node, key);
        if (value == null || value.isNull() || !value.isList()) {
            return Collections.emptyList();
        }
        List<String> result = new ArrayList<>();
        for (YamlNode item : value.asList()) {
            result.add(item.asString());
        }
        return result;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable List<String> stringListOrNull(@Nullable YamlNode node, String key) {
        YamlNode value = field(node, key);
        if (value == null || value.isNull()) {
            return null;
        }
        List<String> result = new ArrayList<>();
        for (YamlNode item : value.asList()) {
            result.add(item.asString());
        }
        return result;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Map<String, String> stringMap(@Nullable YamlNode node, String key) {
        YamlNode value = field(node, key);
        if (value == null || value.isNull() || !value.isMap()) {
            return Collections.emptyMap();
        }
        Map<String, String> result = new LinkedHashMap<>();
        for (Map.Entry<String, YamlNode> entry : value.asMap().entrySet()) {
            result.put(entry.getKey(), entry.getValue().asString());
        }
        return result;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static SelectorData selector(@Nullable YamlNode node, String key) {
        return SelectorData.orDefault(SelectorData.fromYaml(field(node, key)), SelectorData.SELF);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable SelectorData selectorOrNull(@Nullable YamlNode node, String key) {
        return SelectorData.fromYaml(field(node, key));
    }

    @NeedHumanReview
    @PureAiGenerated
    public static List<Entity> targets(SelectorData selector, SkillContext context) {
        SelectorInstance instance = new SelectorInstance(selector);
        instance.prepare(context);
        return instance.getTargets(context);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable Entity firstTarget(@Nullable SelectorData selector, SkillContext context) {
        if (selector == null) {
            return null;
        }
        List<Entity> targets = targets(selector, context);
        return targets.isEmpty() ? null : targets.get(0);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static String evaluateString(@Nullable String expression, SkillContext context, @Nullable Entity target) {
        if (expression == null) {
            return "";
        }
        return ExpressionHelper.evaluate(expression, context, target, null, Map.of()).asString();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static String evaluateString(@Nullable ExpressionData expression, SkillContext context, @Nullable Entity target) {
        if (expression == null) {
            return "";
        }
        return ExpressionHelper.evaluate(expression.getExpression(), context, target, null, Map.of()).asString();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static double evaluateDouble(@Nullable ExpressionData expression, SkillContext context, @Nullable Entity target) {
        if (expression == null) {
            return 0.0;
        }
        return ExpressionHelper.evaluate(expression.getExpression(), context, target, null, Map.of()).asDouble();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable Double evaluateDoubleOrNull(@Nullable String expression, SkillContext context, @Nullable Entity target) {
        if (expression == null) {
            return null;
        }
        double value = ExpressionHelper.evaluate(expression, context, target, null, Map.of()).asDouble();
        return Double.isFinite(value) ? value : null;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable Float evaluateFloatOrNull(@Nullable String expression, SkillContext context, @Nullable Entity target) {
        if (expression == null) {
            return null;
        }
        double value = ExpressionHelper.evaluate(expression, context, target, null, Map.of()).asDouble();
        return Double.isFinite(value) ? (float) value : null;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable Long evaluateLongOrNull(@Nullable String expression, SkillContext context, @Nullable Entity target) {
        if (expression == null) {
            return null;
        }
        double value = ExpressionHelper.evaluate(expression, context, target, null, Map.of()).asDouble();
        return Double.isFinite(value) ? (long) value : null;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static String parseArgs(@Nullable String template, @Nullable List<String> args,
                                   SkillContext context, @Nullable Entity target) {
        if (template == null) {
            return "";
        }
        String parsed = ExpressionHelper.parse(template, args, context, target);
        return parsed == null ? "" : parsed;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable Double parseArgsDouble(@Nullable String template, @Nullable List<String> args,
                                                   SkillContext context, @Nullable Entity target) {
        String text = parseArgs(template, args, context, target);
        if (text.isBlank()) {
            return null;
        }
        try {
            return Double.parseDouble(text.trim());
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static <E extends Enum<E>> @Nullable E parseEnum(Class<E> type, @Nullable String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String normalized = value.trim().toUpperCase(Locale.ROOT).replace('-', '_').replace(' ', '_');
        try {
            return Enum.valueOf(type, normalized);
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static <E extends Enum<E>> @Nullable E parseEnumLoose(Class<E> type, @Nullable String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String normalized = value.trim().replace("-", "").replace("_", "").replace(" ", "");
        for (E constant : type.getEnumConstants()) {
            if (constant.name().replace("_", "").equalsIgnoreCase(normalized)) {
                return constant;
            }
        }
        return null;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void warnOnceWarning(String message, Object... args) {
        CustomGun.LOGGER.warn(message, args);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void warn(String message, Object... args) {
        CustomGun.LOGGER.warn(message, args);
    }
}
