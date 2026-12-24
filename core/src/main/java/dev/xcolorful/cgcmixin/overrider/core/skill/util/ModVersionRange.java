package dev.xcolorful.cgcmixin.overrider.core.skill.util;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * 简化版 Maven 风格版本区间判断（供 F13 {@code HasMod} 使用），支持
 * {@code [1.0,2.0)}、{@code (,2.0]}、{@code [1.0,)}、{@code [1.0]} 与单版本等值。
 */
@NeedHumanReview
@PureAiGenerated
public final class ModVersionRange {

    private final @Nullable VersionBound lower;
    private final @Nullable VersionBound upper;
    private final boolean exact;

    private record VersionBound(String version, boolean inclusive) {
    }

    private ModVersionRange(@Nullable VersionBound lower, @Nullable VersionBound upper, boolean exact) {
        this.lower = lower;
        this.upper = upper;
        this.exact = exact;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static ModVersionRange parse(String spec) {
        if (spec == null) {
            throw new IllegalArgumentException("Version range must not be null");
        }
        String text = spec.trim();
        if (text.isEmpty()) {
            throw new IllegalArgumentException("Version range must not be empty");
        }
        boolean openLower = text.startsWith("(");
        boolean closedLower = text.startsWith("[");
        boolean openUpper = text.endsWith(")");
        boolean closedUpper = text.endsWith("]");
        if (!(openLower || closedLower) || !(openUpper || closedUpper)) {
            return new ModVersionRange(new VersionBound(text, true), new VersionBound(text, true), true);
        }
        String inner = text.substring(1, text.length() - 1);
        String[] parts = inner.split(",", -1);
        if (parts.length == 1) {
            String version = parts[0].trim();
            if (version.isEmpty()) {
                throw new IllegalArgumentException("Invalid single-version range: " + spec);
            }
            return new ModVersionRange(new VersionBound(version, closedLower), new VersionBound(version, closedUpper), true);
        }
        if (parts.length != 2) {
            throw new IllegalArgumentException("Invalid version range: " + spec);
        }
        String lowerText = parts[0].trim();
        String upperText = parts[1].trim();
        VersionBound lower = lowerText.isEmpty() ? null : new VersionBound(lowerText, closedLower);
        VersionBound upper = upperText.isEmpty() ? null : new VersionBound(upperText, closedUpper);
        return new ModVersionRange(lower, upper, false);
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean contains(@Nullable String version) {
        if (version == null) {
            return false;
        }
        String trimmed = version.trim();
        if (this.lower != null) {
            int comparison = compareVersions(trimmed, this.lower.version());
            if (comparison < 0 || (comparison == 0 && !this.lower.inclusive())) {
                return false;
            }
        }
        if (this.upper != null) {
            int comparison = compareVersions(trimmed, this.upper.version());
            if (comparison > 0 || (comparison == 0 && !this.upper.inclusive())) {
                return false;
            }
        }
        return true;
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean isExact() {
        return this.exact;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static int compareVersions(String left, String right) {
        List<String> leftParts = tokenize(left);
        List<String> rightParts = tokenize(right);
        int max = Math.max(leftParts.size(), rightParts.size());
        for (int i = 0; i < max; i++) {
            String leftPart = i < leftParts.size() ? leftParts.get(i) : "0";
            String rightPart = i < rightParts.size() ? rightParts.get(i) : "0";
            int comparison;
            boolean leftNumeric = isNumeric(leftPart);
            boolean rightNumeric = isNumeric(rightPart);
            if (leftNumeric && rightNumeric) {
                comparison = Long.compare(parseLong(leftPart), parseLong(rightPart));
            } else if (leftNumeric) {
                comparison = 1;
            } else if (rightNumeric) {
                comparison = -1;
            } else {
                comparison = leftPart.compareToIgnoreCase(rightPart);
            }
            if (comparison != 0) {
                return comparison;
            }
        }
        return 0;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static List<String> tokenize(String version) {
        List<String> result = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        for (int i = 0; i < version.length(); i++) {
            char c = version.charAt(i);
            if (c == '.' || c == '-' || c == '_' || c == '+') {
                if (current.length() > 0) {
                    result.add(current.toString());
                    current.setLength(0);
                }
            } else {
                current.append(c);
            }
        }
        if (current.length() > 0) {
            result.add(current.toString());
        }
        return result;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean isNumeric(String text) {
        if (text.isEmpty()) {
            return false;
        }
        for (int i = 0; i < text.length(); i++) {
            if (!Character.isDigit(text.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static long parseLong(String text) {
        try {
            return Long.parseLong(text);
        } catch (NumberFormatException ignored) {
            return 0L;
        }
    }
}
