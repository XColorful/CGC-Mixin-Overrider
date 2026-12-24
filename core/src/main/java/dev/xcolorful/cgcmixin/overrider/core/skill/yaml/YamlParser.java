package dev.xcolorful.cgcmixin.overrider.core.skill.yaml;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 面向技能定义的轻量缩进式 YAML 解析器（无第三方依赖，仅支持公开技能定义所需子集）。
 * <ul>
 *     <li>支持：映射、列表、嵌套缩进、单/双引号标量、行尾与整行注释、块标量 {@code |}/{@code >}、
 *     简单流式 {@code []}/{@code {}} 与 {@code null}/{@code ~}</li>
 *     <li>不支持：锚点/别名（{@code &}/{@code *}）、标签（{@code !!}）、复杂多文档（{@code ---} 仅跳过）、
 *     引号内跨行折行、制表符缩进</li>
 * </ul>
 */
@NeedHumanReview
@PureAiGenerated
public final class YamlParser {

    private static final class Line {
        private final int indent;
        private final String text;
        private final int lineNumber;

        private Line(int indent, String text, int lineNumber) {
            this.indent = indent;
            this.text = text;
            this.lineNumber = lineNumber;
        }
    }

    private final List<Line> lines;
    private int index;

    private YamlParser(List<Line> lines) {
        this.lines = lines;
        this.index = 0;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static YamlNode parse(String source) {
        List<Line> lines = preprocess(source);
        if (lines.isEmpty()) {
            return YamlNode.nullNode();
        }
        YamlParser parser = new YamlParser(lines);
        YamlNode result = parser.parseBlock(lines.get(0).indent);
        if (parser.index < lines.size()) {
            Line extra = lines.get(parser.index);
            throw new IllegalArgumentException("Unexpected YAML content at line " + extra.lineNumber + ": " + extra.text);
        }
        return result;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static List<Line> preprocess(String source) {
        List<Line> result = new ArrayList<>();
        if (source == null) {
            return result;
        }
        String normalized = source.replace("\r\n", "\n").replace('\r', '\n');
        if (normalized.startsWith("\uFEFF")) {
            normalized = normalized.substring(1);
        }
        String[] rawLines = normalized.split("\n", -1);
        int documentStarted = 0;
        for (int i = 0; i < rawLines.length; i++) {
            String raw = rawLines[i];
            String expanded = raw.replace("\t", "  ");
            int indent = 0;
            while (indent < expanded.length() && expanded.charAt(indent) == ' ') {
                indent++;
            }
            String content = expanded.substring(indent);
            String trimmed = content.trim();
            if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                continue;
            }
            if (trimmed.equals("---") || trimmed.equals("...")) {
                continue;
            }
            result.add(new Line(indent, stripComment(content).stripTrailing(), i + 1));
            documentStarted++;
        }
        return result;
    }

    @NeedHumanReview
    @PureAiGenerated
    private YamlNode parseBlock(int indent) {
        if (this.index >= this.lines.size()) {
            return YamlNode.nullNode();
        }
        Line current = this.lines.get(this.index);
        if (current.indent < indent) {
            return YamlNode.nullNode();
        }
        if (isListLine(current.text)) {
            return this.parseList(current.indent);
        }
        return this.parseMap(current.indent);
    }

    @NeedHumanReview
    @PureAiGenerated
    private YamlNode parseList(int indent) {
        List<YamlNode> items = new ArrayList<>();
        while (this.index < this.lines.size()) {
            Line line = this.lines.get(this.index);
            if (line.indent != indent || !isListLine(line.text)) {
                break;
            }
            this.index++;
            String rest = line.text.length() > 1 ? line.text.substring(1).stripLeading() : "";
            if (rest.isEmpty()) {
                if (this.index < this.lines.size() && this.lines.get(this.index).indent > indent) {
                    items.add(this.parseBlock(this.lines.get(this.index).indent));
                } else {
                    items.add(YamlNode.nullNode());
                }
                continue;
            }
            int colon = findTopLevelColon(rest);
            if (colon >= 0) {
                Map<String, YamlNode> map = new LinkedHashMap<>();
                String key = unquote(rest.substring(0, colon).trim());
                String valueText = rest.substring(colon + 1).trim();
                map.put(key, this.parseValueAfterKey(valueText, indent, line.lineNumber));
                int mapIndent = -1;
                if (this.index < this.lines.size() && this.lines.get(this.index).indent > indent) {
                    mapIndent = this.lines.get(this.index).indent;
                }
                if (mapIndent >= 0) {
                    YamlNode continuation = this.parseMap(mapIndent);
                    map.putAll(continuation.asMap());
                }
                items.add(YamlNode.map(map));
            } else {
                items.add(parseInlineValue(rest, line.lineNumber));
            }
        }
        return YamlNode.list(items);
    }

    @NeedHumanReview
    @PureAiGenerated
    private YamlNode parseMap(int indent) {
        Map<String, YamlNode> map = new LinkedHashMap<>();
        while (this.index < this.lines.size()) {
            Line line = this.lines.get(this.index);
            if (line.indent != indent || isListLine(line.text)) {
                break;
            }
            int colon = findTopLevelColon(line.text);
            if (colon < 0) {
                throw new IllegalArgumentException("Expected key: value at YAML line " + line.lineNumber + ": " + line.text);
            }
            this.index++;
            String key = unquote(line.text.substring(0, colon).trim());
            String valueText = line.text.substring(colon + 1).trim();
            map.put(key, this.parseValueAfterKey(valueText, indent, line.lineNumber));
        }
        return YamlNode.map(map);
    }

    @NeedHumanReview
    @PureAiGenerated
    private YamlNode parseValueAfterKey(String valueText, int parentIndent, int lineNumber) {
        if (valueText.isEmpty()) {
            if (this.index < this.lines.size() && this.lines.get(this.index).indent > parentIndent) {
                return this.parseBlock(this.lines.get(this.index).indent);
            }
            return YamlNode.nullNode();
        }
        if (isBlockScalarHeader(valueText)) {
            boolean folded = valueText.charAt(0) == '>';
            boolean stripChomp = valueText.contains("-");
            return YamlNode.scalar(this.parseBlockScalar(parentIndent, folded, stripChomp));
        }
        return parseInlineValue(valueText, lineNumber);
    }

    @NeedHumanReview
    @PureAiGenerated
    private String parseBlockScalar(int parentIndent, boolean folded, boolean stripChomp) {
        List<String> content = new ArrayList<>();
        int blockIndent = -1;
        while (this.index < this.lines.size()) {
            Line line = this.lines.get(this.index);
            if (line.indent <= parentIndent) {
                break;
            }
            if (blockIndent < 0) {
                blockIndent = line.indent;
            }
            this.index++;
            String raw = line.text;
            // The preprocessor dropped blank lines and indentation; reconstruct relative content.
            int relative = Math.max(0, line.indent - blockIndent);
            content.add(" ".repeat(relative) + raw);
        }
        if (content.isEmpty()) {
            return "";
        }
        StringBuilder builder = new StringBuilder();
        if (folded) {
            for (int i = 0; i < content.size(); i++) {
                if (i > 0) {
                    builder.append(' ');
                }
                builder.append(content.get(i).trim());
            }
        } else {
            for (int i = 0; i < content.size(); i++) {
                if (i > 0) {
                    builder.append('\n');
                }
                builder.append(content.get(i));
            }
        }
        if (!stripChomp) {
            builder.append('\n');
        }
        return builder.toString();
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean isBlockScalarHeader(String text) {
        return text.equals("|") || text.equals("|-") || text.equals("|+")
                || text.equals(">") || text.equals(">-") || text.equals(">+");
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean isListLine(String text) {
        return text.equals("-") || text.startsWith("- ");
    }

    @NeedHumanReview
    @PureAiGenerated
    private static YamlNode parseInlineValue(String text, int lineNumber) {
        String trimmed = text.trim();
        if (trimmed.isEmpty()) {
            return YamlNode.nullNode();
        }
        char first = trimmed.charAt(0);
        if (first == '[' || first == '{') {
            FlowParser parser = new FlowParser(trimmed, lineNumber);
            YamlNode node = parser.parseValue();
            parser.skipWhitespace();
            if (!parser.atEnd()) {
                throw new IllegalArgumentException("Unexpected trailing YAML flow content at line " + lineNumber + ": " + trimmed);
            }
            return node;
        }
        if ((first == '"' && trimmed.endsWith("\"") && trimmed.length() >= 2)
                || (first == '\'' && trimmed.endsWith("'") && trimmed.length() >= 2)) {
            return YamlNode.scalar(unquote(trimmed));
        }
        if (trimmed.equals("~") || trimmed.equalsIgnoreCase("null")) {
            return YamlNode.nullNode();
        }
        return YamlNode.scalar(trimmed);
    }

    /**
     * 查找不在引号/流式括号内的第一个 {@code :}（要求后接空白或位于行尾，作为映射键分隔符）。
     */
    @NeedHumanReview
    @PureAiGenerated
    private static int findTopLevelColon(String text) {
        boolean inSingle = false;
        boolean inDouble = false;
        int depth = 0;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (inSingle) {
                if (c == '\'') {
                    if (i + 1 < text.length() && text.charAt(i + 1) == '\'') {
                        i++;
                    } else {
                        inSingle = false;
                    }
                }
                continue;
            }
            if (inDouble) {
                if (c == '\\') {
                    i++;
                } else if (c == '"') {
                    inDouble = false;
                }
                continue;
            }
            if (c == '\'') {
                inSingle = true;
            } else if (c == '"') {
                inDouble = true;
            } else if (c == '[' || c == '{') {
                depth++;
            } else if (c == ']' || c == '}') {
                depth--;
            } else if (c == ':' && depth == 0) {
                if (i + 1 == text.length() || Character.isWhitespace(text.charAt(i + 1))) {
                    return i;
                }
            }
        }
        return -1;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static String stripComment(String text) {
        boolean inSingle = false;
        boolean inDouble = false;
        int depth = 0;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (inSingle) {
                if (c == '\'') {
                    if (i + 1 < text.length() && text.charAt(i + 1) == '\'') {
                        i++;
                    } else {
                        inSingle = false;
                    }
                }
                continue;
            }
            if (inDouble) {
                if (c == '\\') {
                    i++;
                } else if (c == '"') {
                    inDouble = false;
                }
                continue;
            }
            if (c == '\'') {
                inSingle = true;
            } else if (c == '"') {
                inDouble = true;
            } else if (c == '[' || c == '{') {
                depth++;
            } else if (c == ']' || c == '}') {
                depth--;
            } else if (c == '#' && depth == 0 && (i == 0 || Character.isWhitespace(text.charAt(i - 1)))) {
                return text.substring(0, i);
            }
        }
        return text;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static String unquote(String text) {
        if (text.length() >= 2 && text.charAt(0) == '\'' && text.charAt(text.length() - 1) == '\'') {
            return text.substring(1, text.length() - 1).replace("''", "'");
        }
        if (text.length() >= 2 && text.charAt(0) == '"' && text.charAt(text.length() - 1) == '"') {
            String inner = text.substring(1, text.length() - 1);
            StringBuilder builder = new StringBuilder(inner.length());
            for (int i = 0; i < inner.length(); i++) {
                char c = inner.charAt(i);
                if (c == '\\' && i + 1 < inner.length()) {
                    char next = inner.charAt(++i);
                    switch (next) {
                        case 'n' -> builder.append('\n');
                        case 'r' -> builder.append('\r');
                        case 't' -> builder.append('\t');
                        case '"' -> builder.append('"');
                        case '\\' -> builder.append('\\');
                        default -> builder.append(next);
                    }
                } else {
                    builder.append(c);
                }
            }
            return builder.toString();
        }
        return text;
    }

    private static final class FlowParser {
        private final String text;
        private final int lineNumber;
        private int pos;

        private FlowParser(String text, int lineNumber) {
            this.text = text;
            this.lineNumber = lineNumber;
        }

        private YamlNode parseValue() {
            this.skipWhitespace();
            if (this.atEnd()) {
                return YamlNode.nullNode();
            }
            char c = this.text.charAt(this.pos);
            if (c == '[') {
                return this.parseList();
            }
            if (c == '{') {
                return this.parseMap();
            }
            if (c == '"' || c == '\'') {
                return YamlNode.scalar(this.parseQuoted());
            }
            int start = this.pos;
            while (!this.atEnd()) {
                char current = this.text.charAt(this.pos);
                if (current == ',' || current == ']' || current == '}' || current == ':') {
                    break;
                }
                this.pos++;
            }
            String raw = this.text.substring(start, this.pos).trim();
            if (raw.equals("~") || raw.equalsIgnoreCase("null")) {
                return YamlNode.nullNode();
            }
            return YamlNode.scalar(raw);
        }

        private YamlNode parseList() {
            this.expect('[');
            List<YamlNode> items = new ArrayList<>();
            this.skipWhitespace();
            if (this.peek(']')) {
                this.pos++;
                return YamlNode.list(items);
            }
            while (!this.atEnd()) {
                this.skipWhitespace();
                items.add(this.parseValue());
                this.skipWhitespace();
                if (this.peek(',')) {
                    this.pos++;
                    continue;
                }
                if (this.peek(']')) {
                    this.pos++;
                    return YamlNode.list(items);
                }
                throw new IllegalArgumentException("Malformed YAML flow list at line " + this.lineNumber);
            }
            throw new IllegalArgumentException("Unterminated YAML flow list at line " + this.lineNumber);
        }

        private YamlNode parseMap() {
            this.expect('{');
            Map<String, YamlNode> map = new LinkedHashMap<>();
            this.skipWhitespace();
            if (this.peek('}')) {
                this.pos++;
                return YamlNode.map(map);
            }
            while (!this.atEnd()) {
                this.skipWhitespace();
                String key;
                if (this.peek('"') || this.peek('\'')) {
                    key = this.parseQuoted();
                } else {
                    int start = this.pos;
                    while (!this.atEnd()) {
                        char current = this.text.charAt(this.pos);
                        if (current == ':' || current == ',' || current == '}') {
                            break;
                        }
                        this.pos++;
                    }
                    key = this.text.substring(start, this.pos).trim();
                }
                this.skipWhitespace();
                if (!this.peek(':')) {
                    throw new IllegalArgumentException("Expected ':' in YAML flow map at line " + this.lineNumber);
                }
                this.pos++;
                this.skipWhitespace();
                if (this.peek(',') || this.peek('}')) {
                    map.put(key, YamlNode.nullNode());
                } else {
                    map.put(key, this.parseValue());
                }
                this.skipWhitespace();
                if (this.peek(',')) {
                    this.pos++;
                    continue;
                }
                if (this.peek('}')) {
                    this.pos++;
                    return YamlNode.map(map);
                }
                throw new IllegalArgumentException("Malformed YAML flow map at line " + this.lineNumber);
            }
            throw new IllegalArgumentException("Unterminated YAML flow map at line " + this.lineNumber);
        }

        private String parseQuoted() {
            char quote = this.text.charAt(this.pos++);
            StringBuilder builder = new StringBuilder();
            while (!this.atEnd()) {
                char c = this.text.charAt(this.pos++);
                if (c == quote) {
                    if (quote == '\'' && !this.atEnd() && this.text.charAt(this.pos) == '\'') {
                        builder.append('\'');
                        this.pos++;
                        continue;
                    }
                    return builder.toString();
                }
                if (quote == '"' && c == '\\' && !this.atEnd()) {
                    char next = this.text.charAt(this.pos++);
                    switch (next) {
                        case 'n' -> builder.append('\n');
                        case 'r' -> builder.append('\r');
                        case 't' -> builder.append('\t');
                        case '"' -> builder.append('"');
                        case '\\' -> builder.append('\\');
                        default -> builder.append(next);
                    }
                } else {
                    builder.append(c);
                }
            }
            throw new IllegalArgumentException("Unterminated quoted YAML scalar at line " + this.lineNumber);
        }

        private void expect(char expected) {
            if (this.atEnd() || this.text.charAt(this.pos) != expected) {
                throw new IllegalArgumentException("Expected '" + expected + "' at line " + this.lineNumber);
            }
            this.pos++;
        }

        private boolean peek(char expected) {
            return !this.atEnd() && this.text.charAt(this.pos) == expected;
        }

        private boolean atEnd() {
            return this.pos >= this.text.length();
        }

        private void skipWhitespace() {
            while (!this.atEnd() && Character.isWhitespace(this.text.charAt(this.pos))) {
                this.pos++;
            }
        }
    }
}
