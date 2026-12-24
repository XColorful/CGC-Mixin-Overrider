package dev.xcolorful.cgcmixin.overrider.core.skill.expression;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.skill.yaml.YamlNode;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 选择器定义（对应上游 {@code SelectorData}）。可由简写标量（如 {@code self}）或映射配置解析。
 */
@NeedHumanReview
@PureAiGenerated
public final class SelectorData {

    public static final SelectorData NULL = new SelectorData(SelectorType.NULL, null, Map.of(), List.of(), true, false);
    public static final SelectorData SELF = new SelectorData(SelectorType.SELF, null, Map.of(), List.of(), true, false);
    public static final SelectorData RAW_TARGET = new SelectorData(SelectorType.RAW_TARGET, null, Map.of(), List.of(), true, false);

    private final SelectorType name;
    private final @Nullable SelectorData source;
    private final Map<String, String> parameters;
    private final List<ExpressionData> args;
    private final boolean instant;
    private final boolean cacheOnGet;

    public SelectorData(SelectorType name, @Nullable SelectorData source, Map<String, String> parameters,
                        List<ExpressionData> args, boolean instant, boolean cacheOnGet) {
        this.name = name;
        this.source = source;
        this.parameters = Collections.unmodifiableMap(new LinkedHashMap<>(parameters));
        this.args = Collections.unmodifiableList(new ArrayList<>(args));
        this.instant = instant;
        this.cacheOnGet = cacheOnGet;
    }

    @NeedHumanReview
    @PureAiGenerated
    public SelectorType getName() {
        return this.name;
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable SelectorData getSource() {
        return this.source;
    }

    @NeedHumanReview
    @PureAiGenerated
    public Map<String, String> getParameters() {
        return this.parameters;
    }

    @NeedHumanReview
    @PureAiGenerated
    public List<ExpressionData> getArgs() {
        return this.args;
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean isInstant() {
        return this.instant;
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean isCacheOnGet() {
        return this.cacheOnGet;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable SelectorData fromYaml(@Nullable YamlNode node) {
        if (node == null || node.isNull()) {
            return null;
        }
        if (node.isScalar()) {
            SelectorType type = SelectorType.fromName(node.asString());
            if (type == null) {
                throw new IllegalArgumentException("Unknown selector name: " + node.asString());
            }
            return new SelectorData(type, null, Map.of(), List.of(), true, false);
        }
        if (!node.isMap()) {
            throw new IllegalArgumentException("Selector must be a scalar or map");
        }
        String nameText = node.getString("name", "");
        SelectorType type = SelectorType.fromName(nameText);
        if (type == null) {
            throw new IllegalArgumentException("Unknown selector name: " + nameText);
        }
        SelectorData source = fromYaml(node.get("source"));
        Map<String, String> params = new LinkedHashMap<>();
        YamlNode paramsNode = node.get("params");
        if (paramsNode != null && paramsNode.isMap()) {
            for (Map.Entry<String, YamlNode> entry : paramsNode.asMap().entrySet()) {
                params.put(entry.getKey(), entry.getValue().asString());
            }
        }
        List<ExpressionData> args = new ArrayList<>();
        YamlNode argsNode = node.get("args");
        if (argsNode != null && argsNode.isList()) {
            for (YamlNode argNode : argsNode.asList()) {
                args.add(ExpressionData.fromYaml(argNode));
            }
        }
        boolean instant = node.getBoolean("instant", true);
        boolean cacheOnGet = node.getBoolean("cacheOnGet", false);
        return new SelectorData(type, source, params, args, instant, cacheOnGet);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static SelectorData orDefault(@Nullable SelectorData data, SelectorData fallback) {
        return data == null ? fallback : data;
    }
}
