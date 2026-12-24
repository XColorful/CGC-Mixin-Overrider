package dev.xcolorful.cgcmixin.overrider.core.skill;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.skill.expression.ExpressionHelper;
import dev.xcolorful.cgcmixin.overrider.core.skill.expression.ExpressionValue;
import dev.xcolorful.cgcmixin.overrider.core.skill.yaml.YamlNode;
import dev.xcolorful.cgcmixin.overrider.core.skill.yaml.YamlParser;
import org.jetbrains.annotations.Nullable;

import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * 全局值配置（{@code config/cgcmoverrider/values.yml}），写入表达式 {@code Val_} 全局值；
 * 与数据包 {@code values.json} 共用 {@code Val_} 命名空间（对应上游 {@code ValuesConfig}）。
 */
@NeedHumanReview
@PureAiGenerated
public final class ValuesConfig {

    static {
        ExpressionHelper.setPackValueProvider(ValuesConfig::resolvePackValue);
    }

    private ValuesConfig() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void clear() {
        ExpressionHelper.clearGlobalValues();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void appendData(byte[] data) {
        String text = new String(data, StandardCharsets.UTF_8);
        YamlNode root = YamlParser.parse(text);
        if (!root.isMap()) {
            return;
        }
        YamlNode valuesNode = root.get("values");
        if (valuesNode == null || !valuesNode.isMap()) {
            return;
        }
        for (Map.Entry<String, YamlNode> entry : valuesNode.asMap().entrySet()) {
            YamlNode valueNode = entry.getValue();
            Object value;
            if (valueNode.isNull()) {
                value = null;
            } else {
                value = valueNode.asInferredScalar();
            }
            ExpressionHelper.putGlobalValue(entry.getKey(), value);
        }
    }

    private static @Nullable ExpressionValue resolvePackValue(String key) {
        Object raw = PackValuesManager.getValue(key);
        return raw == null ? null : ExpressionValue.ofNullable(raw);
    }
}
