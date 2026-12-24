package dev.xcolorful.cgcmixin.overrider.core.skill;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.skill.yaml.YamlNode;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;

/**
 * 技能配置 Flags（对应上游 {@code Flags}），字段默认值与上游保持一致。
 */
@NeedHumanReview
@PureAiGenerated
public final class SkillFlags {

    private final int triggerProbability;
    private final @Nullable String cooldownGroup;
    private final int cooldown;
    private final int keepCheckTimes;
    private final boolean bypassFirstConditionCheck;
    private final int frequency;
    private final int repeatTimes;
    private final int repeatDelay;
    private final String conditionExpression;
    private final Set<ReverseTriggerCondition> reverseTriggerConditions;
    private final boolean useRegex;
    private final boolean strictSourceMode;

    public SkillFlags(int triggerProbability, @Nullable String cooldownGroup, int cooldown,
                      int keepCheckTimes, boolean bypassFirstConditionCheck, int frequency,
                      int repeatTimes, int repeatDelay, String conditionExpression,
                      Set<ReverseTriggerCondition> reverseTriggerConditions,
                      boolean useRegex, boolean strictSourceMode) {
        if (!ReverseTriggerCondition.checkValid(reverseTriggerConditions)) {
            throw new IllegalArgumentException("ReverseTriggerConditions conflicts " + reverseTriggerConditions);
        }
        this.triggerProbability = triggerProbability;
        this.cooldownGroup = cooldownGroup == null || cooldownGroup.isEmpty() ? null : cooldownGroup;
        this.cooldown = Math.max(0, cooldown);
        this.keepCheckTimes = Math.max(0, keepCheckTimes);
        this.bypassFirstConditionCheck = bypassFirstConditionCheck;
        this.frequency = Math.max(0, frequency);
        this.repeatTimes = Math.max(0, repeatTimes);
        this.repeatDelay = Math.max(0, repeatDelay);
        this.conditionExpression = conditionExpression == null || conditionExpression.isBlank()
                ? "ALL_TRUE" : conditionExpression;
        this.reverseTriggerConditions = Collections.unmodifiableSet(new LinkedHashSet<>(reverseTriggerConditions));
        this.useRegex = useRegex;
        this.strictSourceMode = strictSourceMode;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static SkillFlags defaults() {
        return new SkillFlags(100, null, 0, 0, false, 0, 0, 0, "ALL_TRUE",
                Set.of(ReverseTriggerCondition.NEED_TRIGGER_ONCE), false, true);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static SkillFlags fromYaml(@Nullable YamlNode node) {
        if (node == null || node.isNull()) {
            return defaults();
        }
        if (!node.isMap()) {
            throw new IllegalArgumentException("Flags must be a map");
        }
        int triggerProbability = intField(node, "TriggerProbability", 100);
        String groupText = stringField(node, "CooldownGroup", "");
        String cooldownGroup = groupText.isEmpty() ? null : groupText;
        int cooldown = intField(node, "Cooldown", 0);
        int keepCheckTimes = intField(node, "KeepCheckTimes", 0);
        boolean bypass = boolField(node, "BypassFirstConditionCheck", false);
        int frequency = intField(node, "Frequency", 0);
        int repeatTimes = intField(node, "RepeatTimes", 0);
        int repeatDelay = intField(node, "RepeatDelay", 0);
        String conditionExpression = stringField(node, "ConditionExpression", "ALL_TRUE");
        Set<ReverseTriggerCondition> reverseConditions = new LinkedHashSet<>();
        YamlNode reverseNode = field(node, "ReverseTriggerConditions");
        if (reverseNode != null && reverseNode.isList()) {
            for (YamlNode entry : reverseNode.asList()) {
                ReverseTriggerCondition condition = ReverseTriggerCondition.fromString(entry.asString());
                if (condition == null) {
                    throw new IllegalArgumentException("Unknown ReverseTriggerCondition: " + entry.asString());
                }
                reverseConditions.add(condition);
            }
        } else {
            reverseConditions.add(ReverseTriggerCondition.NEED_TRIGGER_ONCE);
        }
        boolean useRegex = boolField(node, "UseRegex", false);
        boolean strictSourceMode = boolField(node, "StrictSourceMode", true);
        return new SkillFlags(triggerProbability, cooldownGroup, cooldown, keepCheckTimes, bypass,
                frequency, repeatTimes, repeatDelay, conditionExpression, reverseConditions,
                useRegex, strictSourceMode);
    }

    private static @Nullable YamlNode field(YamlNode node, String key) {
        YamlNode exact = node.get(key);
        return exact != null ? exact : node.getIgnoreCase(key);
    }

    private static int intField(YamlNode node, String key, int fallback) {
        YamlNode value = field(node, key);
        return value == null ? fallback : value.asInt(fallback);
    }

    private static boolean boolField(YamlNode node, String key, boolean fallback) {
        YamlNode value = field(node, key);
        return value == null ? fallback : value.asBoolean(fallback);
    }

    private static String stringField(YamlNode node, String key, String fallback) {
        YamlNode value = field(node, key);
        return value == null ? fallback : value.asString(fallback);
    }

    @NeedHumanReview
    @PureAiGenerated
    public int getTriggerProbability() {
        return this.triggerProbability;
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable String getCooldownGroup() {
        return this.cooldownGroup;
    }

    @NeedHumanReview
    @PureAiGenerated
    public int getCooldown() {
        return this.cooldown;
    }

    @NeedHumanReview
    @PureAiGenerated
    public int getKeepCheckTimes() {
        return this.keepCheckTimes;
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean isBypassFirstConditionCheck() {
        return this.bypassFirstConditionCheck;
    }

    @NeedHumanReview
    @PureAiGenerated
    public int getFrequency() {
        return this.frequency;
    }

    @NeedHumanReview
    @PureAiGenerated
    public int getRepeatTimes() {
        return this.repeatTimes;
    }

    @NeedHumanReview
    @PureAiGenerated
    public int getRepeatDelay() {
        return this.repeatDelay;
    }

    @NeedHumanReview
    @PureAiGenerated
    public String getConditionExpression() {
        return this.conditionExpression;
    }

    @NeedHumanReview
    @PureAiGenerated
    public Set<ReverseTriggerCondition> getReverseTriggerConditions() {
        return this.reverseTriggerConditions;
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean isUseRegex() {
        return this.useRegex;
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean isStrictSourceMode() {
        return this.strictSourceMode;
    }
}
