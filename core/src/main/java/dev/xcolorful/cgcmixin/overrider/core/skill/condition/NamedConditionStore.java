package dev.xcolorful.cgcmixin.overrider.core.skill.condition;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.skill.ScopedDefinitionName;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 已加载命名条件组存储（对应上游 {@code SkillManager.LOADED_CHAIN_CONDITIONS} 的查询部分），
 * 供 {@code ChainCondition} 解析 {@code from} 引用。
 */
@NeedHumanReview
@PureAiGenerated
public final class NamedConditionStore {

    private static final Map<ScopedDefinitionName, ConditionConfig> CONDITIONS = new LinkedHashMap<>();

    private NamedConditionStore() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void put(ScopedDefinitionName key, ConditionConfig config) {
        CONDITIONS.put(key, config);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void clear() {
        CONDITIONS.clear();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void putAll(Map<ScopedDefinitionName, ConditionConfig> conditions) {
        CONDITIONS.putAll(conditions);
    }

    /**
     * 解析 {@code scope:name} 或当前作用域下的 {@code name}，与上游一致：唯一名称匹配也可解析。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable ConditionConfig resolve(String reference, @Nullable String scope) {
        if (reference == null) {
            return null;
        }
        String requestedScope = scope;
        String name = reference;
        int separator = reference.indexOf(':');
        if (separator > 0) {
            requestedScope = reference.substring(0, separator);
            name = reference.substring(separator + 1);
        }
        if (requestedScope != null) {
            ConditionConfig exact = CONDITIONS.get(new ScopedDefinitionName(requestedScope, name));
            if (exact != null) {
                return exact;
            }
        }
        ConditionConfig unique = null;
        int matches = 0;
        for (Map.Entry<ScopedDefinitionName, ConditionConfig> entry : CONDITIONS.entrySet()) {
            if (entry.getKey().name().equals(name)) {
                unique = entry.getValue();
                matches++;
            }
        }
        return matches == 1 ? unique : null;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Map<ScopedDefinitionName, ConditionConfig> snapshot() {
        return Map.copyOf(CONDITIONS);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static List<String> names() {
        return CONDITIONS.keySet().stream().map(ScopedDefinitionName::toString).toList();
    }
}
