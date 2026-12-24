package dev.xcolorful.cgcmixin.overrider.core.skill.action;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.skill.Skill;
import dev.xcolorful.cgcmixin.overrider.core.skill.context.SkillContext;
import dev.xcolorful.cgcmixin.overrider.core.skill.yaml.YamlNode;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

/**
 * 动作注册表（对应上游 {@code ActionManager} 的解析部分）。
 * <p>
 * 动作锁状态同步由 F15 {@code ActionLockManager} 承担，本类只负责按 YAML 类型名构造动作。
 * 未知类型记录告警并降级为 {@link Actions.UnsupportedAction}，不会静默忽略。
 */
@NeedHumanReview
@PureAiGenerated
public final class ActionManager {

    private static final Map<String, Function<YamlNode, Action>> FACTORIES = new LinkedHashMap<>();
    private static final Map<String, String> DISPLAY_NAMES = new LinkedHashMap<>();

    private ActionManager() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void register(String typeName, Function<YamlNode, Action> factory) {
        String trimmed = typeName.trim();
        String key = trimmed.toLowerCase(Locale.ROOT);
        FACTORIES.put(key, factory);
        DISPLAY_NAMES.put(key, trimmed);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isRegistered(String typeName) {
        return FACTORIES.containsKey(typeName.trim().toLowerCase(Locale.ROOT));
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Set<String> registeredNames() {
        return Collections.unmodifiableSet(new LinkedHashSet<>(DISPLAY_NAMES.values()));
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Action create(String typeName, @Nullable YamlNode config) {
        Function<YamlNode, Action> factory = FACTORIES.get(typeName.trim().toLowerCase(Locale.ROOT));
        if (factory == null) {
            return new Actions.UnsupportedAction(typeName);
        }
        return factory.apply(config);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void performAction(Action action, Skill skill, SkillContext context) {
        if (action == null) {
            return;
        }
        action.perform(skill, context);
    }
}
