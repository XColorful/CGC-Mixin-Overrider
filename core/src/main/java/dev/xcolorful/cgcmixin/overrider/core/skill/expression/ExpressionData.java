package dev.xcolorful.cgcmixin.overrider.core.skill.expression;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.skill.context.SkillContext;
import dev.xcolorful.cgcmixin.overrider.core.skill.yaml.YamlNode;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 表达式定义（对应上游 {@code ExpressionData}）：支持标量简写或
 * {@code expression}/{@code variables}/{@code instant}/{@code cacheOnGet}/{@code target}/{@code self} 映射配置。
 */
@NeedHumanReview
@PureAiGenerated
public final class ExpressionData {

    private final String expression;
    private final Map<String, ExpressionData> variables;
    private final boolean instant;
    private final boolean cacheOnGet;
    private final @Nullable SelectorData target;
    private final @Nullable SelectorData self;

    public ExpressionData(String expression, Map<String, ExpressionData> variables,
                          boolean instant, boolean cacheOnGet,
                          @Nullable SelectorData target, @Nullable SelectorData self) {
        this.expression = expression == null ? "" : expression;
        this.variables = Collections.unmodifiableMap(new LinkedHashMap<>(variables));
        this.instant = instant;
        this.cacheOnGet = cacheOnGet;
        this.target = target;
        this.self = self;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static ExpressionData of(String expression) {
        return new ExpressionData(expression, Map.of(), false, false, null, null);
    }

    @NeedHumanReview
    @PureAiGenerated
    public String getExpression() {
        return this.expression;
    }

    @NeedHumanReview
    @PureAiGenerated
    public Map<String, ExpressionData> getVariables() {
        return this.variables;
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
    public @Nullable SelectorData getTarget() {
        return this.target;
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable SelectorData getSelf() {
        return this.self;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable ExpressionData fromYamlNullable(@Nullable YamlNode node) {
        return node == null || node.isNull() ? null : fromYaml(node);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static ExpressionData fromYaml(YamlNode node) {
        if (node == null || node.isNull()) {
            return of("");
        }
        if (node.isScalar()) {
            return of(node.asString());
        }
        if (!node.isMap()) {
            throw new IllegalArgumentException("Expression must be a scalar or map");
        }
        String expression = node.getString("expression", "");
        Map<String, ExpressionData> variables = new LinkedHashMap<>();
        YamlNode variablesNode = node.get("variables");
        if (variablesNode != null && variablesNode.isMap()) {
            for (Map.Entry<String, YamlNode> entry : variablesNode.asMap().entrySet()) {
                variables.put(entry.getKey(), fromYaml(entry.getValue()));
            }
        }
        boolean instant = node.getBoolean("instant", false);
        boolean cacheOnGet = node.getBoolean("cacheOnGet", false);
        SelectorData target = SelectorData.fromYaml(node.get("target"));
        SelectorData self = SelectorData.fromYaml(node.get("self"));
        return new ExpressionData(expression, variables, instant, cacheOnGet, target, self);
    }

    @NeedHumanReview
    @PureAiGenerated
    public ExpressionInstance create(SkillContext context) {
        ExpressionInstance instance = new ExpressionInstance(this);
        instance.prepare(context);
        return instance;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static List<ExpressionInstance> createList(@Nullable List<ExpressionData> dataList, SkillContext context) {
        if (dataList == null || dataList.isEmpty()) {
            return Collections.emptyList();
        }
        List<ExpressionInstance> result = new ArrayList<>(dataList.size());
        for (ExpressionData data : dataList) {
            result.add(data.create(context));
        }
        return result;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Map<String, ExpressionInstance> createMap(@Nullable Map<String, ExpressionData> dataMap, SkillContext context) {
        if (dataMap == null || dataMap.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<String, ExpressionInstance> result = new LinkedHashMap<>();
        for (Map.Entry<String, ExpressionData> entry : dataMap.entrySet()) {
            result.put(entry.getKey(), entry.getValue().create(context));
        }
        return result;
    }
}
