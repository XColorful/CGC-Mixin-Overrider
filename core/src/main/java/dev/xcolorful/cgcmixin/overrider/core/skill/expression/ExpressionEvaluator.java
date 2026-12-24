package dev.xcolorful.cgcmixin.overrider.core.skill.expression;

import com.mojang.brigadier.StringReader;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.signal.SignalManager;
import dev.xcolorful.cgcmixin.overrider.core.skill.context.SkillContext;
import net.minecraft.commands.arguments.NbtPathArgument;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagParser;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 自包含表达式求值器（覆盖上游 EvalEx 常用语法子集）：
 * 算术/字符串/比较/逻辑/三元运算、数组下标、函数调用与变量解析。
 * 未引入 EvalEx 或其他第三方依赖；与上游的函数集合差异记录在分支文档中。
 */
@NeedHumanReview
@PureAiGenerated
public final class ExpressionEvaluator {

    private final String source;
    private final SkillContext context;
    private final @Nullable Entity target;
    private final @Nullable Entity newSelf;
    private final Map<String, ExpressionValue> locals;
    private int pos;

    public ExpressionEvaluator(String source, SkillContext context, @Nullable Entity target,
                               @Nullable Entity newSelf, Map<String, ExpressionValue> locals) {
        this.source = source == null ? "" : source;
        this.context = context;
        this.target = target;
        this.newSelf = newSelf;
        this.locals = locals;
    }

    @NeedHumanReview
    @PureAiGenerated
    public ExpressionValue evaluate() {
        this.skipWhitespace();
        if (this.atEnd()) {
            return ExpressionValue.nullValue();
        }
        ExpressionValue value = this.parseTernary();
        this.skipWhitespace();
        if (!this.atEnd()) {
            throw this.error("Unexpected token '" + this.peek() + "'");
        }
        return value;
    }

    @NeedHumanReview
    @PureAiGenerated
    private ExpressionValue parseTernary() {
        ExpressionValue condition = this.parseOr();
        this.skipWhitespace();
        if (this.match("?")) {
            ExpressionValue trueValue = this.parseTernary();
            this.skipWhitespace();
            if (!this.match(":")) {
                throw this.error("Expected ':' in ternary expression");
            }
            ExpressionValue falseValue = this.parseTernary();
            return condition.asBoolean() ? trueValue : falseValue;
        }
        return condition;
    }

    @NeedHumanReview
    @PureAiGenerated
    private ExpressionValue parseOr() {
        ExpressionValue left = this.parseAnd();
        while (true) {
            this.skipWhitespace();
            if (!this.match("||")) {
                return left;
            }
            ExpressionValue right = this.parseAnd();
            left = ExpressionValue.of(left.asBoolean() || right.asBoolean());
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private ExpressionValue parseAnd() {
        ExpressionValue left = this.parseEquality();
        while (true) {
            this.skipWhitespace();
            if (!this.match("&&")) {
                return left;
            }
            ExpressionValue right = this.parseEquality();
            left = ExpressionValue.of(left.asBoolean() && right.asBoolean());
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private ExpressionValue parseEquality() {
        ExpressionValue left = this.parseRelational();
        while (true) {
            this.skipWhitespace();
            if (this.match("==")) {
                left = ExpressionValue.of(left.equalsValue(this.parseRelational()));
            } else if (this.match("!=")) {
                left = ExpressionValue.of(!left.equalsValue(this.parseRelational()));
            } else {
                return left;
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private ExpressionValue parseRelational() {
        ExpressionValue left = this.parseAdditive();
        while (true) {
            this.skipWhitespace();
            String operator = null;
            if (this.match("<=")) {
                operator = "<=";
            } else if (this.match(">=")) {
                operator = ">=";
            } else if (this.match("<")) {
                operator = "<";
            } else if (this.match(">")) {
                operator = ">";
            }
            if (operator == null) {
                return left;
            }
            ExpressionValue right = this.parseAdditive();
            double comparison = left.compareTo(right);
            if (Double.isNaN(comparison)) {
                left = ExpressionValue.of(false);
                continue;
            }
            left = switch (operator) {
                case "<=" -> ExpressionValue.of(comparison <= 0.0);
                case ">=" -> ExpressionValue.of(comparison >= 0.0);
                case "<" -> ExpressionValue.of(comparison < 0.0);
                default -> ExpressionValue.of(comparison > 0.0);
            };
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private ExpressionValue parseAdditive() {
        ExpressionValue left = this.parseMultiplicative();
        while (true) {
            this.skipWhitespace();
            if (this.match("+")) {
                ExpressionValue right = this.parseMultiplicative();
                if (left.isString() || right.isString()) {
                    left = ExpressionValue.of(left.asString() + right.asString());
                } else {
                    left = ExpressionValue.of(left.asDouble() + right.asDouble());
                }
            } else if (this.match("-")) {
                ExpressionValue right = this.parseMultiplicative();
                left = ExpressionValue.of(left.asDouble() - right.asDouble());
            } else {
                return left;
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private ExpressionValue parseMultiplicative() {
        ExpressionValue left = this.parseUnary();
        while (true) {
            this.skipWhitespace();
            if (this.match("*")) {
                ExpressionValue right = this.parseUnary();
                left = ExpressionValue.of(left.asDouble() * right.asDouble());
            } else if (this.match("/")) {
                ExpressionValue right = this.parseUnary();
                left = ExpressionValue.of(left.asDouble() / right.asDouble());
            } else if (this.match("%")) {
                ExpressionValue right = this.parseUnary();
                double divisor = right.asDouble();
                left = ExpressionValue.of(divisor == 0.0 ? 0.0 : left.asDouble() % divisor);
            } else {
                return left;
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private ExpressionValue parseUnary() {
        this.skipWhitespace();
        if (this.match("!")) {
            return ExpressionValue.of(!this.parseUnary().asBoolean());
        }
        if (this.match("-")) {
            return ExpressionValue.of(-this.parseUnary().asDouble());
        }
        if (this.match("+")) {
            return ExpressionValue.of(this.parseUnary().asDouble());
        }
        return this.parsePower();
    }

    @NeedHumanReview
    @PureAiGenerated
    private ExpressionValue parsePower() {
        ExpressionValue base = this.parsePrimary();
        this.skipWhitespace();
        if (this.match("^") || this.match("**")) {
            ExpressionValue exponent = this.parseUnary();
            return ExpressionValue.of(Math.pow(base.asDouble(), exponent.asDouble()));
        }
        return base;
    }

    @NeedHumanReview
    @PureAiGenerated
    private ExpressionValue parsePrimary() {
        this.skipWhitespace();
        if (this.atEnd()) {
            throw this.error("Unexpected end of expression");
        }
        char c = this.peek();
        ExpressionValue value;
        if (c == '(') {
            this.pos++;
            value = this.parseTernary();
            this.skipWhitespace();
            if (!this.match(")")) {
                throw this.error("Expected ')'");
            }
        } else if (c == '"' || c == '\'') {
            value = ExpressionValue.of(this.parseString());
        } else if (Character.isDigit(c) || (c == '.' && this.pos + 1 < this.source.length()
                && Character.isDigit(this.source.charAt(this.pos + 1)))) {
            value = this.parseNumber();
        } else if (Character.isLetter(c) || c == '_') {
            String identifier = this.parseIdentifier();
            this.skipWhitespace();
            if (this.match("(")) {
                List<ExpressionValue> arguments = new ArrayList<>();
                this.skipWhitespace();
                if (!this.match(")")) {
                    while (true) {
                        arguments.add(this.parseTernary());
                        this.skipWhitespace();
                        if (this.match(",")) {
                            continue;
                        }
                        if (this.match(")")) {
                            break;
                        }
                        throw this.error("Expected ',' or ')' in function call");
                    }
                }
                value = this.callFunction(identifier, arguments);
            } else {
                value = this.resolveIdentifier(identifier);
            }
        } else {
            throw this.error("Unexpected character '" + c + "'");
        }
        return this.parsePostfix(value);
    }

    @NeedHumanReview
    @PureAiGenerated
    private ExpressionValue parsePostfix(ExpressionValue base) {
        ExpressionValue value = base;
        while (true) {
            this.skipWhitespace();
            if (!this.match("[")) {
                return value;
            }
            ExpressionValue index = this.parseTernary();
            this.skipWhitespace();
            if (!this.match("]")) {
                throw this.error("Expected ']'");
            }
            if (value.isArray()) {
                List<ExpressionValue> list = value.asList();
                int i = index.asInt();
                value = i >= 0 && i < list.size() ? list.get(i) : ExpressionValue.nullValue();
            } else if (value.isString() && !index.isString()) {
                String text = value.asString();
                int i = index.asInt();
                value = i >= 0 && i < text.length() ? ExpressionValue.of(String.valueOf(text.charAt(i))) : ExpressionValue.nullValue();
            } else if (value.getType() == ExpressionValue.Type.MAP) {
                value = value.asMap().getOrDefault(index.asString(), ExpressionValue.nullValue());
            } else {
                value = ExpressionValue.nullValue();
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private ExpressionValue resolveIdentifier(String identifier) {
        ExpressionValue local = this.locals.get(identifier);
        if (local != null) {
            return local;
        }
        switch (identifier) {
            case "true", "TRUE" -> {
                return ExpressionValue.of(true);
            }
            case "false", "FALSE" -> {
                return ExpressionValue.of(false);
            }
            case "null", "NULL" -> {
                return ExpressionValue.nullValue();
            }
            case "PI", "pi" -> {
                return ExpressionValue.of(Math.PI);
            }
            case "E" -> {
                return ExpressionValue.of(Math.E);
            }
            default -> {
            }
        }
        return ExpressionHelper.resolveVariable(identifier, this.context, this.target, this.newSelf, this.locals);
    }

    @NeedHumanReview
    @PureAiGenerated
    private ExpressionValue parseNumber() {
        int start = this.pos;
        boolean hasDot = false;
        boolean hasExponent = false;
        while (this.pos < this.source.length()) {
            char c = this.source.charAt(this.pos);
            if (Character.isDigit(c)) {
                this.pos++;
            } else if (c == '.' && !hasDot && !hasExponent) {
                hasDot = true;
                this.pos++;
            } else if ((c == 'e' || c == 'E') && !hasExponent) {
                hasExponent = true;
                this.pos++;
                if (this.pos < this.source.length()) {
                    char sign = this.source.charAt(this.pos);
                    if (sign == '+' || sign == '-') {
                        this.pos++;
                    }
                }
            } else {
                break;
            }
        }
        String token = this.source.substring(start, this.pos);
        try {
            return ExpressionValue.of(Double.parseDouble(token));
        } catch (NumberFormatException exception) {
            throw this.error("Invalid number: " + token);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private String parseString() {
        char quote = this.source.charAt(this.pos++);
        StringBuilder builder = new StringBuilder();
        while (this.pos < this.source.length()) {
            char c = this.source.charAt(this.pos++);
            if (c == quote) {
                return builder.toString();
            }
            if (c == '\\' && this.pos < this.source.length()) {
                char next = this.source.charAt(this.pos++);
                switch (next) {
                    case 'n' -> builder.append('\n');
                    case 'r' -> builder.append('\r');
                    case 't' -> builder.append('\t');
                    case '\\' -> builder.append('\\');
                    case '"' -> builder.append('"');
                    case '\'' -> builder.append('\'');
                    default -> builder.append(next);
                }
            } else {
                builder.append(c);
            }
        }
        throw this.error("Unterminated string literal");
    }

    @NeedHumanReview
    @PureAiGenerated
    private String parseIdentifier() {
        int start = this.pos;
        while (this.pos < this.source.length()) {
            char c = this.source.charAt(this.pos);
            if (Character.isLetterOrDigit(c) || c == '_') {
                this.pos++;
            } else {
                break;
            }
        }
        if (this.pos == start) {
            throw this.error("Expected identifier");
        }
        return this.source.substring(start, this.pos);
    }

    @NeedHumanReview
    @PureAiGenerated
    private ExpressionValue callFunction(String name, List<ExpressionValue> args) {
        String function = name.toLowerCase(Locale.ROOT);
        switch (function) {
            case "str" -> {
                return ExpressionValue.of(this.arg(args, 0).asString());
            }
            case "double" -> {
                return ExpressionValue.of(this.arg(args, 0).asDouble());
            }
            case "int" -> {
                return ExpressionValue.of(this.arg(args, 0).asLong());
            }
            case "bool" -> {
                return ExpressionValue.of(this.arg(args, 0).asBoolean());
            }
            case "signallife" -> {
                return ExpressionValue.of(SignalManager.getSignalLife(this.arg(args, 0).asString()));
            }
            case "genuuid" -> {
                return ExpressionValue.of(UUID.randomUUID().toString());
            }
            case "getmainhandnbt" -> {
                return this.getNbt(args, false);
            }
            case "getselfnbt" -> {
                return this.getNbt(args, true);
            }
            case "abs" -> {
                return ExpressionValue.of(Math.abs(this.arg(args, 0).asDouble()));
            }
            case "ceil" -> {
                return ExpressionValue.of(Math.ceil(this.arg(args, 0).asDouble()));
            }
            case "floor" -> {
                return ExpressionValue.of(Math.floor(this.arg(args, 0).asDouble()));
            }
            case "round" -> {
                return ExpressionValue.of(Math.rint(this.arg(args, 0).asDouble()));
            }
            case "sqrt" -> {
                return ExpressionValue.of(Math.sqrt(this.arg(args, 0).asDouble()));
            }
            case "pow" -> {
                return ExpressionValue.of(Math.pow(this.arg(args, 0).asDouble(), this.arg(args, 1).asDouble()));
            }
            case "min" -> {
                return ExpressionValue.of(Math.min(this.arg(args, 0).asDouble(), this.arg(args, 1).asDouble()));
            }
            case "max" -> {
                return ExpressionValue.of(Math.max(this.arg(args, 0).asDouble(), this.arg(args, 1).asDouble()));
            }
            case "sin" -> {
                return ExpressionValue.of(Math.sin(this.arg(args, 0).asDouble()));
            }
            case "cos" -> {
                return ExpressionValue.of(Math.cos(this.arg(args, 0).asDouble()));
            }
            case "tan" -> {
                return ExpressionValue.of(Math.tan(this.arg(args, 0).asDouble()));
            }
            case "asin" -> {
                return ExpressionValue.of(Math.asin(this.arg(args, 0).asDouble()));
            }
            case "acos" -> {
                return ExpressionValue.of(Math.acos(this.arg(args, 0).asDouble()));
            }
            case "atan" -> {
                return ExpressionValue.of(Math.atan(this.arg(args, 0).asDouble()));
            }
            case "atan2" -> {
                return ExpressionValue.of(Math.atan2(this.arg(args, 0).asDouble(), this.arg(args, 1).asDouble()));
            }
            case "log", "ln" -> {
                return ExpressionValue.of(Math.log(this.arg(args, 0).asDouble()));
            }
            case "log10" -> {
                return ExpressionValue.of(Math.log10(this.arg(args, 0).asDouble()));
            }
            case "exp" -> {
                return ExpressionValue.of(Math.exp(this.arg(args, 0).asDouble()));
            }
            case "random" -> {
                if (args.isEmpty()) {
                    return ExpressionValue.of(ThreadLocalRandom.current().nextDouble());
                }
                if (args.size() == 1) {
                    return ExpressionValue.of(ThreadLocalRandom.current().nextDouble() * this.arg(args, 0).asDouble());
                }
                double min = this.arg(args, 0).asDouble();
                double max = this.arg(args, 1).asDouble();
                return ExpressionValue.of(min + ThreadLocalRandom.current().nextDouble() * (max - min));
            }
            case "if" -> {
                return this.arg(args, 0).asBoolean() ? this.arg(args, 1) : this.arg(args, 2);
            }
            case "isnull" -> {
                return ExpressionValue.of(args.isEmpty() || this.arg(args, 0).isNull());
            }
            case "coalesce" -> {
                for (ExpressionValue arg : args) {
                    if (!arg.isNull()) {
                        return arg;
                    }
                }
                return ExpressionValue.nullValue();
            }
            case "len", "length" -> {
                ExpressionValue value = this.arg(args, 0);
                if (value.isArray()) {
                    return ExpressionValue.of(value.asList().size());
                }
                if (value.getType() == ExpressionValue.Type.MAP) {
                    return ExpressionValue.of(value.asMap().size());
                }
                return ExpressionValue.of(value.asString().length());
            }
            case "upper" -> {
                return ExpressionValue.of(this.arg(args, 0).asString().toUpperCase(Locale.ROOT));
            }
            case "lower" -> {
                return ExpressionValue.of(this.arg(args, 0).asString().toLowerCase(Locale.ROOT));
            }
            case "trim" -> {
                return ExpressionValue.of(this.arg(args, 0).asString().trim());
            }
            case "contains" -> {
                return ExpressionValue.of(this.arg(args, 0).asString().contains(this.arg(args, 1).asString()));
            }
            case "startswith" -> {
                return ExpressionValue.of(this.arg(args, 0).asString().startsWith(this.arg(args, 1).asString()));
            }
            case "endswith" -> {
                return ExpressionValue.of(this.arg(args, 0).asString().endsWith(this.arg(args, 1).asString()));
            }
            case "substring" -> {
                String text = this.arg(args, 0).asString();
                int from = Math.max(0, Math.min(text.length(), this.arg(args, 1).asInt()));
                int to = args.size() > 2 ? Math.max(from, Math.min(text.length(), this.arg(args, 2).asInt())) : text.length();
                return ExpressionValue.of(text.substring(from, to));
            }
            case "replace" -> {
                return ExpressionValue.of(this.arg(args, 0).asString()
                        .replace(this.arg(args, 1).asString(), this.arg(args, 2).asString()));
            }
            case "concat" -> {
                StringBuilder builder = new StringBuilder();
                for (ExpressionValue arg : args) {
                    builder.append(arg.asString());
                }
                return ExpressionValue.of(builder.toString());
            }
            default -> {
                throw this.error("Unknown function: " + name);
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private ExpressionValue getNbt(List<ExpressionValue> args, boolean saveEntity) {
        if (args.size() < 2) {
            return ExpressionValue.nullValue();
        }
        String targetType = args.get(0).asString();
        String pathText = args.get(1).asString();
        Entity entity;
        if ("Self".equalsIgnoreCase(targetType)) {
            entity = this.newSelf != null ? this.newSelf : this.context.getSelf();
        } else if ("Target".equalsIgnoreCase(targetType)) {
            entity = this.target != null ? this.target : this.context.getTarget();
        } else {
            throw this.error("Unknown NBT target type: " + targetType);
        }
        if (entity == null) {
            return ExpressionValue.nullValue();
        }
        CompoundTag root;
        if (saveEntity) {
            root = entity.saveWithoutId(new CompoundTag());
        } else {
            if (!(entity instanceof LivingEntity living)) {
                return ExpressionValue.nullValue();
            }
            root = living.getMainHandItem().getOrCreateTag();
        }
        try {
            NbtPathArgument.NbtPath nbtPath = NbtPathArgument.nbtPath().parse(new StringReader(pathText));
            List<Tag> tags = nbtPath.get(root);
            if (tags.isEmpty()) {
                return ExpressionValue.nullValue();
            }
            if (tags.size() > 1) {
                throw this.error("NBT path returned more than one tag");
            }
            return ExpressionValue.fromTag(tags.get(0));
        } catch (Exception exception) {
            if (exception instanceof IllegalArgumentException illegalArgumentException) {
                throw illegalArgumentException;
            }
            return ExpressionValue.nullValue();
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private ExpressionValue arg(List<ExpressionValue> args, int index) {
        return index < args.size() ? args.get(index) : ExpressionValue.nullValue();
    }

    @NeedHumanReview
    @PureAiGenerated
    private void skipWhitespace() {
        while (this.pos < this.source.length() && Character.isWhitespace(this.source.charAt(this.pos))) {
            this.pos++;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private boolean match(String token) {
        if (this.source.startsWith(token, this.pos)) {
            this.pos += token.length();
            return true;
        }
        return false;
    }

    @NeedHumanReview
    @PureAiGenerated
    private boolean atEnd() {
        return this.pos >= this.source.length();
    }

    @NeedHumanReview
    @PureAiGenerated
    private char peek() {
        return this.source.charAt(this.pos);
    }

    @NeedHumanReview
    @PureAiGenerated
    private IllegalArgumentException error(String message) {
        return new IllegalArgumentException(message + " at position " + this.pos + " in expression: " + this.source);
    }

    /**
     * 供条件/动作复用的模板参数替换（对应上游 {@code ExpressionHelper.parse}）。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable String parseTemplate(@Nullable String template, @Nullable List<String> args,
                                                 SkillContext context, @Nullable Entity target) {
        if (template == null) {
            return null;
        }
        String copy = template;
        if (args != null && !args.isEmpty()) {
            for (int i = 0; i < args.size(); i++) {
                String placeholder = "$" + (i + 1);
                if (copy.contains(placeholder)) {
                    ExpressionValue value = ExpressionHelper.evaluate(args.get(i), context, target, null, Map.of());
                    copy = copy.replace(placeholder, value.asString());
                }
            }
        }
        return copy;
    }
}
