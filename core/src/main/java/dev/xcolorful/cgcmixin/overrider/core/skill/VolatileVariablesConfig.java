package dev.xcolorful.cgcmixin.overrider.core.skill;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.skill.yaml.YamlNode;
import dev.xcolorful.cgcmixin.overrider.core.skill.yaml.YamlParser;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 易变变量配置（{@code config/cgcmoverrider/volatile_variables.yml}，对应上游 {@code VolatileVariablesConfig}）。
 * 当前仅维护并暴露配置列表，供后续客户端/变量刷新流程消费。
 */
@NeedHumanReview
@PureAiGenerated
public final class VolatileVariablesConfig {

    private static final List<String> VARIABLES = new ArrayList<>(Collections.singletonList("default"));

    private VolatileVariablesConfig() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void clear() {
        VARIABLES.clear();
        VARIABLES.add("default");
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void appendData(byte[] data) {
        String text = new String(data, StandardCharsets.UTF_8);
        YamlNode root = YamlParser.parse(text);
        if (!root.isMap()) {
            return;
        }
        YamlNode variablesNode = root.get("variables");
        if (variablesNode == null || !variablesNode.isList()) {
            return;
        }
        for (YamlNode node : variablesNode.asList()) {
            VARIABLES.add(node.asString());
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static List<String> getVariables() {
        return List.copyOf(VARIABLES);
    }
}
