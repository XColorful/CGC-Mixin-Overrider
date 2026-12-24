package dev.xcolorful.cgcmixin.overrider.core.skill.expression;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.nbt.ByteTag;
import net.minecraft.nbt.CollectionTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import org.jetbrains.annotations.Nullable;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * F13 表达式求值值模型（对应上游 EvalEx {@code EvaluationValue} 的常用子集）。
 * 支持数值、字符串、布尔、数组/列表与映射；未引入 EvalEx 依赖。
 */
@NeedHumanReview
@PureAiGenerated
public final class ExpressionValue {

    @NeedHumanReview
    @PureAiGenerated
    public enum Type {
        NULL,
        NUMBER,
        STRING,
        BOOLEAN,
        ARRAY,
        MAP
    }

    private static final ExpressionValue NULL = new ExpressionValue(Type.NULL, null);
    private static final ExpressionValue TRUE = new ExpressionValue(Type.BOOLEAN, Boolean.TRUE);
    private static final ExpressionValue FALSE = new ExpressionValue(Type.BOOLEAN, Boolean.FALSE);

    private final Type type;
    private final @Nullable Object value;

    private ExpressionValue(Type type, @Nullable Object value) {
        this.type = type;
        this.value = value;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static ExpressionValue nullValue() {
        return NULL;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static ExpressionValue of(double value) {
        return new ExpressionValue(Type.NUMBER, value);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static ExpressionValue of(long value) {
        return new ExpressionValue(Type.NUMBER, (double) value);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static ExpressionValue of(String value) {
        return new ExpressionValue(Type.STRING, value == null ? "" : value);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static ExpressionValue of(boolean value) {
        return value ? TRUE : FALSE;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static ExpressionValue arrayOf(List<ExpressionValue> values) {
        return new ExpressionValue(Type.ARRAY, Collections.unmodifiableList(new ArrayList<>(values)));
    }

    @NeedHumanReview
    @PureAiGenerated
    public static ExpressionValue mapOf(Map<String, ExpressionValue> values) {
        return new ExpressionValue(Type.MAP, Collections.unmodifiableMap(new LinkedHashMap<>(values)));
    }

    @NeedHumanReview
    @PureAiGenerated
    public static ExpressionValue ofNullable(@Nullable Object raw) {
        if (raw == null) {
            return NULL;
        }
        if (raw instanceof ExpressionValue expressionValue) {
            return expressionValue;
        }
        if (raw instanceof Boolean booleanValue) {
            return of(booleanValue);
        }
        if (raw instanceof Number number) {
            return of(number.doubleValue());
        }
        if (raw instanceof Character character) {
            return of(String.valueOf(character));
        }
        if (raw instanceof CharSequence text) {
            return of(text.toString());
        }
        if (raw instanceof Tag tag) {
            return fromTag(tag);
        }
        if (raw instanceof Object[] array) {
            List<ExpressionValue> list = new ArrayList<>(array.length);
            for (Object item : array) {
                list.add(ofNullable(item));
            }
            return arrayOf(list);
        }
        if (raw instanceof Iterable<?> iterable) {
            List<ExpressionValue> list = new ArrayList<>();
            for (Object item : iterable) {
                list.add(ofNullable(item));
            }
            return arrayOf(list);
        }
        if (raw instanceof Map<?, ?> map) {
            Map<String, ExpressionValue> converted = new LinkedHashMap<>();
            for (Map.Entry<?, ?> entry : map.entrySet()) {
                converted.put(String.valueOf(entry.getKey()), ofNullable(entry.getValue()));
            }
            return mapOf(converted);
        }
        return of(String.valueOf(raw));
    }

    @NeedHumanReview
    @PureAiGenerated
    public static ExpressionValue fromTag(Tag tag) {
        if (tag instanceof NumericTag numericTag) {
            if (tag instanceof ByteTag) {
                return of(numericTag.getAsDouble());
            }
            return of(numericTag.getAsDouble());
        }
        if (tag instanceof StringTag stringTag) {
            return of(stringTag.getAsString());
        }
        if (tag instanceof CollectionTag<?> collectionTag) {
            List<ExpressionValue> list = new ArrayList<>(collectionTag.size());
            for (int i = 0; i < collectionTag.size(); i++) {
                list.add(fromTag(collectionTag.get(i)));
            }
            return arrayOf(list);
        }
        if (tag instanceof CompoundTag compoundTag) {
            Map<String, ExpressionValue> map = new LinkedHashMap<>();
            for (String key : compoundTag.getAllKeys()) {
                Tag child = compoundTag.get(key);
                if (child != null) {
                    map.put(key, fromTag(child));
                }
            }
            return mapOf(map);
        }
        return of(tag.getAsString());
    }

    @NeedHumanReview
    @PureAiGenerated
    public Type getType() {
        return this.type;
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean isNull() {
        return this.type == Type.NULL;
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean isNumber() {
        return this.type == Type.NUMBER;
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean isString() {
        return this.type == Type.STRING;
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean isBoolean() {
        return this.type == Type.BOOLEAN;
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean isArray() {
        return this.type == Type.ARRAY;
    }

    @NeedHumanReview
    @PureAiGenerated
    public double asDouble() {
        return switch (this.type) {
            case NUMBER -> (Double) this.value;
            case BOOLEAN -> Boolean.TRUE.equals(this.value) ? 1.0 : 0.0;
            case STRING -> parseDoubleOrZero((String) this.value);
            case NULL -> 0.0;
            case ARRAY, MAP -> Double.NaN;
        };
    }

    @NeedHumanReview
    @PureAiGenerated
    private static double parseDoubleOrZero(String text) {
        try {
            return Double.parseDouble(text.trim());
        } catch (NumberFormatException ignored) {
            return 0.0;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public long asLong() {
        return (long) this.asDouble();
    }

    @NeedHumanReview
    @PureAiGenerated
    public int asInt() {
        return (int) this.asDouble();
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean asBoolean() {
        return switch (this.type) {
            case BOOLEAN -> Boolean.TRUE.equals(this.value);
            case NUMBER -> {
                double number = (Double) this.value;
                yield number != 0.0 && !Double.isNaN(number);
            }
            case STRING -> {
                String text = ((String) this.value).trim();
                yield !text.isEmpty() && !text.equalsIgnoreCase("false") && !text.equals("0");
            }
            case NULL -> false;
            case ARRAY, MAP -> true;
        };
    }

    @NeedHumanReview
    @PureAiGenerated
    public String asString() {
        return switch (this.type) {
            case NULL -> "";
            case STRING -> (String) this.value;
            case BOOLEAN -> Boolean.TRUE.equals(this.value) ? "true" : "false";
            case NUMBER -> formatNumber((Double) this.value);
            case ARRAY -> {
                StringBuilder builder = new StringBuilder("[");
                List<ExpressionValue> list = this.asList();
                for (int i = 0; i < list.size(); i++) {
                    if (i > 0) {
                        builder.append(", ");
                    }
                    builder.append(list.get(i).asString());
                }
                builder.append(']');
                yield builder.toString();
            }
            case MAP -> this.asMap().toString();
        };
    }

    @NeedHumanReview
    @PureAiGenerated
    private static String formatNumber(double value) {
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            return String.valueOf(value);
        }
        if (value == Math.rint(value) && Math.abs(value) < 1.0e15) {
            return Long.toString((long) value);
        }
        try {
            return BigDecimal.valueOf(value).stripTrailingZeros().toPlainString();
        } catch (NumberFormatException ignored) {
            return Double.toString(value);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public List<ExpressionValue> asList() {
        if (this.type != Type.ARRAY) {
            throw new UnsupportedOperationException("Value is not an array: " + this.type);
        }
        @SuppressWarnings("unchecked")
        List<ExpressionValue> list = (List<ExpressionValue>) this.value;
        return list;
    }

    @NeedHumanReview
    @PureAiGenerated
    @SuppressWarnings("unchecked")
    public Map<String, ExpressionValue> asMap() {
        if (this.type != Type.MAP) {
            throw new UnsupportedOperationException("Value is not a map: " + this.type);
        }
        return (Map<String, ExpressionValue>) this.value;
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable Object unwrap() {
        return switch (this.type) {
            case NULL -> null;
            case NUMBER -> BigDecimal.valueOf((Double) this.value).setScale(10, RoundingMode.HALF_UP).stripTrailingZeros();
            case STRING, BOOLEAN -> this.value;
            case ARRAY -> {
                List<Object> list = new ArrayList<>();
                for (ExpressionValue item : this.asList()) {
                    list.add(item.unwrap());
                }
                yield list;
            }
            case MAP -> {
                Map<String, Object> map = new LinkedHashMap<>();
                for (Map.Entry<String, ExpressionValue> entry : this.asMap().entrySet()) {
                    map.put(entry.getKey(), entry.getValue().unwrap());
                }
                yield map;
            }
        };
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean equalsValue(ExpressionValue other) {
        if (other == null) {
            return false;
        }
        if (this.type == Type.NUMBER && other.type == Type.NUMBER) {
            return Double.compare(this.asDouble(), other.asDouble()) == 0;
        }
        if (this.type == Type.NULL || other.type == Type.NULL) {
            return this.type == other.type;
        }
        if (this.type == Type.BOOLEAN && other.type == Type.BOOLEAN) {
            return this.asBoolean() == other.asBoolean();
        }
        if (this.type == Type.ARRAY && other.type == Type.ARRAY) {
            List<ExpressionValue> left = this.asList();
            List<ExpressionValue> right = other.asList();
            if (left.size() != right.size()) {
                return false;
            }
            for (int i = 0; i < left.size(); i++) {
                if (!left.get(i).equalsValue(right.get(i))) {
                    return false;
                }
            }
            return true;
        }
        if (this.type == Type.MAP && other.type == Type.MAP) {
            Map<String, ExpressionValue> left = this.asMap();
            Map<String, ExpressionValue> right = other.asMap();
            if (left.size() != right.size()) {
                return false;
            }
            for (Map.Entry<String, ExpressionValue> entry : left.entrySet()) {
                if (!right.containsKey(entry.getKey())
                        || !entry.getValue().equalsValue(right.get(entry.getKey()))) {
                    return false;
                }
            }
            return true;
        }
        if (this.type == Type.NUMBER || other.type == Type.NUMBER) {
            if (this.isNumericString() || other.isNumericString()) {
                Double left = tryParse(this);
                Double right = tryParse(other);
                return left != null && right != null && Double.compare(left, right) == 0;
            }
        }
        return this.asString().equals(other.asString());
    }

    @NeedHumanReview
    @PureAiGenerated
    private boolean isNumericString() {
        return this.type == Type.NUMBER || (this.type == Type.STRING && tryParseDouble((String) this.value) != null);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static @Nullable Double tryParse(ExpressionValue value) {
        if (value.type == Type.NUMBER) {
            return value.asDouble();
        }
        if (value.type == Type.STRING) {
            return tryParseDouble((String) value.value);
        }
        return null;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static @Nullable Double tryParseDouble(String text) {
        try {
            return Double.parseDouble(text.trim());
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    /**
     * 比较数值或字符串返回负/零/正；不可比较时返回 {@link Double#NaN}。
     */
    @NeedHumanReview
    @PureAiGenerated
    public double compareTo(ExpressionValue other) {
        if (other == null) {
            return Double.NaN;
        }
        if (this.type == Type.NUMBER || other.type == Type.NUMBER
                || (this.type == Type.STRING && other.type == Type.STRING)) {
            Double leftNumber = tryParse(this);
            Double rightNumber = tryParse(other);
            if (leftNumber != null && rightNumber != null) {
                return Double.compare(leftNumber, rightNumber);
            }
        }
        return this.asString().compareTo(other.asString());
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public String toString() {
        return this.asString();
    }
}
