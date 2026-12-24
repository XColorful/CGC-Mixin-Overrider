package dev.xcolorful.cgcmixin.overrider.core.skill;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.skill.action.Action;
import dev.xcolorful.cgcmixin.overrider.core.skill.action.Actions;
import dev.xcolorful.cgcmixin.overrider.core.skill.condition.Conditions;
import dev.xcolorful.cgcmixin.overrider.core.skill.condition.SkillCondition;
import dev.xcolorful.cgcmixin.overrider.core.skill.yaml.YamlNode;
import dev.xcolorful.cgcmixin.overrider.core.skill.yaml.YamlParser;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 技能定义（对应上游 {@code SkillConfig}）。
 * <p>
 * YAML 字段：{@code Name}/{@code Lore}/{@code Guns}/{@code Attachments}/{@code Trigger}/{@code Flags}/
 * {@code Conditions}/{@code Actions}/{@code ReverseActions}；字段名优先精确匹配，其次忽略大小写匹配以兼容上游写法。
 */
@NeedHumanReview
@PureAiGenerated
public final class SkillConfig {

    private final String name;
    private final String lore;
    private final @Nullable List<String> guns;
    private final @Nullable List<String> attachments;
    private final String trigger;
    private final SkillFlags flags;
    private final List<SkillCondition> conditions;
    private final List<Action> actions;
    private final @Nullable List<Action> reverseActions;

    public SkillConfig(String name, String lore, @Nullable List<String> guns,
                       @Nullable List<String> attachments, String trigger, SkillFlags flags,
                       List<SkillCondition> conditions, List<Action> actions,
                       @Nullable List<Action> reverseActions) {
        this.name = name == null ? "" : name;
        this.lore = lore == null ? "" : lore;
        this.guns = guns == null ? null : Collections.unmodifiableList(new ArrayList<>(guns));
        this.attachments = attachments == null ? null : Collections.unmodifiableList(new ArrayList<>(attachments));
        this.trigger = trigger == null ? "" : trigger;
        this.flags = flags == null ? SkillFlags.defaults() : flags;
        this.conditions = Collections.unmodifiableList(new ArrayList<>(conditions));
        this.actions = Collections.unmodifiableList(new ArrayList<>(actions));
        this.reverseActions = reverseActions == null ? null : Collections.unmodifiableList(new ArrayList<>(reverseActions));
    }

    @NeedHumanReview
    @PureAiGenerated
    public String getName() {
        return this.name;
    }

    @NeedHumanReview
    @PureAiGenerated
    public String getLore() {
        return this.lore;
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable List<String> getGuns() {
        return this.guns;
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable List<String> getAttachments() {
        return this.attachments;
    }

    @NeedHumanReview
    @PureAiGenerated
    public String getTrigger() {
        return this.trigger;
    }

    @NeedHumanReview
    @PureAiGenerated
    public SkillFlags getFlags() {
        return this.flags;
    }

    @NeedHumanReview
    @PureAiGenerated
    public List<SkillCondition> getConditions() {
        return this.conditions;
    }

    @NeedHumanReview
    @PureAiGenerated
    public List<Action> getActions() {
        return this.actions;
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable List<Action> getReverseActions() {
        return this.reverseActions;
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean hasReverseAction() {
        return this.reverseActions != null && !this.reverseActions.isEmpty();
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean has(ReverseTriggerCondition condition) {
        return this.flags.getReverseTriggerConditions().contains(condition);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static SkillConfig fromYaml(YamlNode node) {
        if (node == null || !node.isMap()) {
            throw new IllegalArgumentException("Skill definition must be a map");
        }
        String name = stringField(node, "Name", "");
        String lore = stringField(node, "Lore", "");
        List<String> guns = stringListField(node, "Guns");
        List<String> attachments = stringListField(node, "Attachments");
        String trigger = stringField(node, "Trigger", "");
        if (trigger.isEmpty()) {
            throw new IllegalArgumentException("Skill definition missing Trigger");
        }
        if (TriggerType.fromString(trigger) == null) {
            throw new IllegalArgumentException("Unknown skill trigger: " + trigger);
        }
        SkillFlags flags = SkillFlags.fromYaml(field(node, "Flags"));
        YamlNode conditionsNode = field(node, "Conditions");
        List<SkillCondition> conditions = conditionsNode == null || conditionsNode.isNull()
                ? List.of() : Conditions.parseList(conditionsNode.asList());
        YamlNode actionsNode = field(node, "Actions");
        List<Action> actions = actionsNode == null || actionsNode.isNull()
                ? List.of() : Actions.parseList(actionsNode.asList());
        YamlNode reverseNode = field(node, "ReverseActions");
        List<Action> reverseActions = reverseNode == null || reverseNode.isNull()
                ? null : Actions.parseList(reverseNode.asList());
        return new SkillConfig(name, lore, guns, attachments, trigger, flags, conditions, actions, reverseActions);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static SkillConfig parse(String yaml) {
        return fromYaml(YamlParser.parse(yaml));
    }

    private static @Nullable YamlNode field(YamlNode node, String key) {
        YamlNode exact = node.get(key);
        return exact != null ? exact : node.getIgnoreCase(key);
    }

    private static String stringField(YamlNode node, String key, String fallback) {
        YamlNode value = field(node, key);
        return value == null ? fallback : value.asString(fallback);
    }

    private static @Nullable List<String> stringListField(YamlNode node, String key) {
        YamlNode value = field(node, key);
        if (value == null || value.isNull()) {
            return null;
        }
        if (!value.isList()) {
            return List.of(value.asString());
        }
        List<String> result = new ArrayList<>();
        for (YamlNode entry : value.asList()) {
            result.add(entry.asString());
        }
        return result;
    }
}
