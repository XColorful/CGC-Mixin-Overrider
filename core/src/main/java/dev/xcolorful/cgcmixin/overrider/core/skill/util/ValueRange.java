package dev.xcolorful.cgcmixin.overrider.core.skill.util;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;

/**
 * 解析技能 YAML 中使用的数值区间字符串（如 {@code "0.."}、{@code "..5"}、{@code "1..3"}、{@code "2"}）。
 * 语义与 Minecraft {@code RangeArgument} 的闭区间一致，同时接受浮点数值。
 */
@NeedHumanReview
@PureAiGenerated
public final class ValueRange {

    private static final double NEGATIVE_INFINITY = Double.NEGATIVE_INFINITY;
    private static final double POSITIVE_INFINITY = Double.POSITIVE_INFINITY;

    private final double min;
    private final double max;

    private ValueRange(double min, double max) {
        this.min = min;
        this.max = max;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static ValueRange parse(String range) {
        if (range == null) {
            throw new IllegalArgumentException("Range must not be null");
        }
        String text = range.trim();
        if (text.isEmpty()) {
            throw new IllegalArgumentException("Range must not be empty");
        }
        int separator = text.indexOf("..");
        if (separator < 0) {
            double value = parseNumber(text, range);
            return new ValueRange(value, value);
        }
        if (text.indexOf("..", separator + 2) >= 0) {
            throw new IllegalArgumentException("Invalid range: " + range);
        }
        String lowerText = text.substring(0, separator).trim();
        String upperText = text.substring(separator + 2).trim();
        double lower = lowerText.isEmpty() ? NEGATIVE_INFINITY : parseNumber(lowerText, range);
        double upper = upperText.isEmpty() ? POSITIVE_INFINITY : parseNumber(upperText, range);
        if (lower > upper) {
            throw new IllegalArgumentException("Range lower bound exceeds upper bound: " + range);
        }
        return new ValueRange(lower, upper);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static double parseNumber(String text, String wholeRange) {
        try {
            double value = Double.parseDouble(text);
            if (!Double.isFinite(value)) {
                throw new IllegalArgumentException("Non-finite range bound: " + wholeRange);
            }
            return value;
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Invalid number in range: " + wholeRange, exception);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean matches(double value) {
        return value >= this.min && value <= this.max;
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean matches(int value) {
        return this.matches((double) value);
    }

    @NeedHumanReview
    @PureAiGenerated
    public double getMin() {
        return this.min;
    }

    @NeedHumanReview
    @PureAiGenerated
    public double getMax() {
        return this.max;
    }
}
