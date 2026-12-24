package dev.xcolorful.cgcmixin.overrider.core.skill.condition;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.skill.yaml.YamlNode;
import dev.xcolorful.cgcmixin.overrider.core.skill.yaml.YamlParser;

import java.util.Collections;
import java.util.List;

/**
 * 命名条件组定义（对应上游 {@code ConditionConfig}），供 {@code ChainCondition}/{@code Chain} 的 {@code from} 引用。
 */
@NeedHumanReview
@PureAiGenerated
public final class ConditionConfig {

    private final String name;
    private final List<SkillCondition> conditions;

    public ConditionConfig(String name, List<SkillCondition> conditions) {
        this.name = name;
        this.conditions = Collections.unmodifiableList(conditions);
    }

    @NeedHumanReview
    @PureAiGenerated
    public String getName() {
        return this.name;
    }

    @NeedHumanReview
    @PureAiGenerated
    public List<SkillCondition> getConditions() {
        return this.conditions;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static ConditionConfig fromYaml(YamlNode node) {
        if (node == null || !node.isMap()) {
            throw new IllegalArgumentException("Condition definition must be a map");
        }
        String name = node.has("Name") ? node.getString("Name", "") : node.getString("name", "");
        if (name.isEmpty()) {
            name = node.getString("Name", node.getString("name", ""));
        }
        YamlNode conditionsNode = node.has("Conditions") ? node.get("Conditions") : node.get("conditions");
        List<SkillCondition> conditions = conditionsNode == null || conditionsNode.isNull()
                ? List.of() : Conditions.parseList(conditionsNode.asList());
        return new ConditionConfig(name, conditions);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static ConditionConfig parse(String yaml) {
        return fromYaml(YamlParser.parse(yaml));
    }
}
