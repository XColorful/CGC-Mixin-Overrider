package dev.xcolorful.cgcmixin.overrider.core.skill.yaml;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * F12/F13 技能定义使用的最小 YAML 节点模型（不引入第三方 YAML 依赖）。
 * <p>
 * 仅表示映射、列表与标量三种节点；解析细节见 {@link YamlParser}。
 */
@NeedHumanReview
@PureAiGenerated
public final class YamlNode {

    @NeedHumanReview
    @PureAiGenerated
    public enum Kind {
        MAP,
        LIST,
        SCALAR,
        NULL
    }

    private final Kind kind;
    private final @Nullable Object value;

    private YamlNode(Kind kind, @Nullable Object value) {
        this.kind = kind;
        this.value = value;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static YamlNode map(Map<String, YamlNode> value) {
        return new YamlNode(Kind.MAP, Collections.unmodifiableMap(new LinkedHashMap<>(value)));
    }

    @NeedHumanReview
    @PureAiGenerated
    public static YamlNode list(List<YamlNode> value) {
        return new YamlNode(Kind.LIST, Collections.unmodifiableList(new ArrayList<>(value)));
    }

    @NeedHumanReview
    @PureAiGenerated
    public static YamlNode scalar(String value) {
        return new YamlNode(Kind.SCALAR, value);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static YamlNode nullNode() {
        return new YamlNode(Kind.NULL, null);
    }

    @NeedHumanReview
    @PureAiGenerated
    public Kind kind() {
        return this.kind;
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean isMap() {
        return this.kind == Kind.MAP;
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean isList() {
        return this.kind == Kind.LIST;
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean isScalar() {
        return this.kind == Kind.SCALAR;
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean isNull() {
        return this.kind == Kind.NULL;
    }

    @NeedHumanReview
    @PureAiGenerated
    @SuppressWarnings("unchecked")
    public Map<String, YamlNode> asMap() {
        if (this.kind != Kind.MAP) {
            throw new IllegalArgumentException("Expected YAML map but got " + this.kind);
        }
        return (Map<String, YamlNode>) this.value;
    }

    @NeedHumanReview
    @PureAiGenerated
    @SuppressWarnings("unchecked")
    public List<YamlNode> asList() {
        if (this.kind != Kind.LIST) {
            throw new IllegalArgumentException("Expected YAML list but got " + this.kind);
        }
        return (List<YamlNode>) this.value;
    }

    @NeedHumanReview
    @PureAiGenerated
    public String asString() {
        if (this.kind == Kind.NULL) {
            return "";
        }
        if (this.kind != Kind.SCALAR) {
            throw new IllegalArgumentException("Expected YAML scalar but got " + this.kind);
        }
        return (String) this.value;
    }

    @NeedHumanReview
    @PureAiGenerated
    public String asString(String fallback) {
        if (this.kind == Kind.SCALAR) {
            return (String) this.value;
        }
        return fallback;
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean asBoolean(boolean fallback) {
        if (this.kind != Kind.SCALAR) {
            return fallback;
        }
        String text = ((String) this.value).trim();
        if ("true".equalsIgnoreCase(text)) {
            return true;
        }
        if ("false".equalsIgnoreCase(text)) {
            return false;
        }
        return fallback;
    }

    @NeedHumanReview
    @PureAiGenerated
    public int asInt(int fallback) {
        if (this.kind != Kind.SCALAR) {
            return fallback;
        }
        try {
            return Integer.parseInt(((String) this.value).trim());
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public double asDouble(double fallback) {
        if (this.kind != Kind.SCALAR) {
            return fallback;
        }
        try {
            return Double.parseDouble(((String) this.value).trim());
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean has(String key) {
        return this.kind == Kind.MAP && this.asMap().containsKey(key);
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable YamlNode get(String key) {
        if (this.kind != Kind.MAP) {
            return null;
        }
        return this.asMap().get(key);
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable YamlNode getIgnoreCase(String key) {
        if (this.kind != Kind.MAP) {
            return null;
        }
        for (Map.Entry<String, YamlNode> entry : this.asMap().entrySet()) {
            if (entry.getKey().equalsIgnoreCase(key)) {
                return entry.getValue();
            }
        }
        return null;
    }

    @NeedHumanReview
    @PureAiGenerated
    public String getString(String key, String fallback) {
        YamlNode node = this.get(key);
        return node == null ? fallback : node.asString(fallback);
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean getBoolean(String key, boolean fallback) {
        YamlNode node = this.get(key);
        return node == null ? fallback : node.asBoolean(fallback);
    }

    @NeedHumanReview
    @PureAiGenerated
    public int getInt(String key, int fallback) {
        YamlNode node = this.get(key);
        return node == null ? fallback : node.asInt(fallback);
    }

    @NeedHumanReview
    @PureAiGenerated
    public double getDouble(String key, double fallback) {
        YamlNode node = this.get(key);
        return node == null ? fallback : node.asDouble(fallback);
    }

    @NeedHumanReview
    @PureAiGenerated
    public List<YamlNode> getList(String key) {
        YamlNode node = this.get(key);
        if (node == null || node.isNull()) {
            return Collections.emptyList();
        }
        return node.asList();
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable YamlNode getMap(String key) {
        return this.get(key);
    }

    @NeedHumanReview
    @PureAiGenerated
    public List<String> getStringList(String key) {
        List<String> result = new ArrayList<>();
        for (YamlNode node : this.getList(key)) {
            result.add(node.asString());
        }
        return result;
    }

    /**
     * 将标量推断为表达式可用的基础 Java 值；映射/列表返回 {@code null}（不支持嵌套 values）。
     */
    @NeedHumanReview
    @PureAiGenerated
    public @Nullable Object asInferredScalar() {
        if (this.kind == Kind.NULL) {
            return null;
        }
        if (this.kind != Kind.SCALAR) {
            return null;
        }
        String text = ((String) this.value).trim();
        if ("true".equalsIgnoreCase(text)) {
            return Boolean.TRUE;
        }
        if ("false".equalsIgnoreCase(text)) {
            return Boolean.FALSE;
        }
        if (text.isEmpty()) {
            return "";
        }
        try {
            if (text.matches("[-+]?\\d+")) {
                return Long.parseLong(text);
            }
            if (text.matches("[-+]?(\\d+\\.\\d*|\\.\\d+)([eE][-+]?\\d+)?") || text.matches("[-+]?\\d+[eE][-+]?\\d+")) {
                return Double.parseDouble(text);
            }
        } catch (NumberFormatException ignored) {
        }
        return (String) this.value;
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public String toString() {
        return switch (this.kind) {
            case MAP -> this.asMap().toString();
            case LIST -> this.asList().toString();
            case SCALAR -> "'" + this.value + "'";
            case NULL -> "null";
        };
    }
}
