package dev.xcolorful.cgcmixin.overrider.core.skill.action;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.skill.yaml.YamlNode;
import dev.xcolorful.cgcmixin.overrider.core.skill.yaml.YamlParser;

import java.util.Collections;
import java.util.List;

/**
 * 命名动作组定义（对应上游 {@code ActionConfig}），供 {@code Chain} 的 {@code from} 引用。
 */
@NeedHumanReview
@PureAiGenerated
public final class ActionConfig {

    private final String name;
    private final List<Action> actions;

    public ActionConfig(String name, List<Action> actions) {
        this.name = name;
        this.actions = Collections.unmodifiableList(actions);
    }

    @NeedHumanReview
    @PureAiGenerated
    public String getName() {
        return this.name;
    }

    @NeedHumanReview
    @PureAiGenerated
    public List<Action> getActions() {
        return this.actions;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static ActionConfig fromYaml(YamlNode node) {
        if (node == null || !node.isMap()) {
            throw new IllegalArgumentException("Action definition must be a map");
        }
        String name = node.has("Name") ? node.getString("Name", "") : node.getString("name", "");
        YamlNode actionsNode = node.has("Actions") ? node.get("Actions") : node.get("actions");
        List<Action> actions = actionsNode == null || actionsNode.isNull()
                ? List.of() : Actions.parseList(actionsNode.asList());
        return new ActionConfig(name, actions);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static ActionConfig parse(String yaml) {
        return fromYaml(YamlParser.parse(yaml));
    }
}
