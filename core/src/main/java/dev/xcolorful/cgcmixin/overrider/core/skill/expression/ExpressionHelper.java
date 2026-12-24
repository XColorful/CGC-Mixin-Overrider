package dev.xcolorful.cgcmixin.overrider.core.skill.expression;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.compat.placeholderapi.PlaceholderAPIForge;
import dev.xcolorful.cgcmixin.overrider.core.skill.context.SkillContext;
import dev.xcolorful.cgcmixin.overrider.core.storage.DataStorage;
import dev.xcolorful.cgcmixin.overrider.core.storage.DataType;
import dev.xcolorful.cgcmixin.overrider.core.storage.FloatScoreData;
import dev.xcolorful.cgcmixin.overrider.core.storage.StringScoreData;
import dev.xcolorful.customgun.CustomGun;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.Score;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * F13 表达式入口（对应上游 {@code ExpressionHelper}）：变量解析优先级、模板参数替换、
 * 相机射线求值作用域与全局/pack 值提供者。
 * <p>
 * 变量解析顺序与上游一致：自定义局部变量 → {@code Val_}（pack/全局 values）→
 * {@code VarFloat_}/{@code VarString_}（F30 DataStorage）→ {@code Var_}（原版计分板 {@code tacz_<name>}）→
 * {@code PAPI_}/{@code VarPAPI_}（PlaceholderAPI）→ {@code Self}/{@code Target}/{@code VarSelf}/{@code VarTarget}/{@code Var}/裸变量（{@link Variables}）。
 */
@NeedHumanReview
@PureAiGenerated
public final class ExpressionHelper {

    private static final Map<String, ExpressionValue> GLOBAL_VALUES = new LinkedHashMap<>();
    private static volatile Function<String, ExpressionValue> packValueProvider = key -> null;

    private ExpressionHelper() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setPackValueProvider(@Nullable Function<String, ExpressionValue> provider) {
        packValueProvider = provider == null ? key -> null : provider;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void putGlobalValue(String key, @Nullable Object rawValue) {
        if (key != null) {
            GLOBAL_VALUES.put(key, ExpressionValue.ofNullable(rawValue));
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void clearGlobalValues() {
        GLOBAL_VALUES.clear();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable ExpressionValue getGlobalValue(String key) {
        return GLOBAL_VALUES.get(key);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static ExpressionValue evaluate(String expression, SkillContext context) {
        return evaluate(expression, context, context.getTarget(), null, Map.of());
    }

    @NeedHumanReview
    @PureAiGenerated
    public static ExpressionValue evaluate(String expression, SkillContext context, @Nullable Entity target) {
        return evaluate(expression, context, target, null, Map.of());
    }

    @NeedHumanReview
    @PureAiGenerated
    public static ExpressionValue evaluate(String expression, SkillContext context, @Nullable Entity target,
                                           @Nullable Entity newSelf, Map<String, ExpressionValue> locals) {
        if (expression == null || expression.isBlank()) {
            return ExpressionValue.nullValue();
        }
        CameraTraceEvaluationScope previousScope = context.getCameraTraceEvaluationScope();
        CameraTraceEvaluationScope scope = previousScope != null ? previousScope : new CameraTraceEvaluationScope();
        context.setCameraTraceEvaluationScope(scope);
        try {
            Map<String, ExpressionValue> mergedLocals = new LinkedHashMap<>(context.getVariables());
            if (locals != null) {
                mergedLocals.putAll(locals);
            }
            return new ExpressionEvaluator(expression, context, target, newSelf, mergedLocals).evaluate();
        } finally {
            if (previousScope == null) {
                scope.invalidate();
                context.setCameraTraceEvaluationScope(null);
            } else {
                context.setCameraTraceEvaluationScope(previousScope);
            }
        }
    }

    /**
     * 解析条件组合表达式（{@code ALL_TRUE}/{@code ALL_FALSE} 或自定义表达式，条件结果以 {@code C1..Cn} 注入）。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static boolean evaluateConditionExpression(String expression, List<Boolean> conditionResults,
                                                      SkillContext context, @Nullable Entity target) {
        if (expression == null || expression.isBlank() || "ALL_TRUE".equalsIgnoreCase(expression.trim())) {
            for (Boolean result : conditionResults) {
                if (!Boolean.TRUE.equals(result)) {
                    return false;
                }
            }
            return true;
        }
        if ("ALL_FALSE".equalsIgnoreCase(expression.trim())) {
            for (Boolean result : conditionResults) {
                if (Boolean.TRUE.equals(result)) {
                    return false;
                }
            }
            return true;
        }
        Map<String, ExpressionValue> locals = new LinkedHashMap<>();
        for (int i = 0; i < conditionResults.size(); i++) {
            locals.put("C" + (i + 1), ExpressionValue.of(Boolean.TRUE.equals(conditionResults.get(i))));
        }
        return evaluate(expression, context, target, null, locals).asBoolean();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable String parse(@Nullable String template, @Nullable List<String> args,
                                         SkillContext context, @Nullable Entity target) {
        if (template == null) {
            return null;
        }
        String copy = template;
        if (args != null && !args.isEmpty()) {
            for (int i = 0; i < args.size(); i++) {
                String placeholder = "$" + (i + 1);
                if (copy.contains(placeholder)) {
                    ExpressionValue value = evaluate(args.get(i), context, target, null, Map.of());
                    copy = copy.replace(placeholder, value.asString());
                }
            }
        }
        return copy;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable String parseNew(@Nullable String template, @Nullable List<ExpressionInstance> args,
                                            SkillContext context, @Nullable Entity target) {
        if (template == null) {
            return null;
        }
        String copy = template;
        if (args != null && !args.isEmpty()) {
            for (int i = 0; i < args.size(); i++) {
                String placeholder = "$" + (i + 1);
                if (copy.contains(placeholder)) {
                    copy = copy.replace(placeholder, args.get(i).get(context, target).asString());
                }
            }
        }
        return copy;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static ExpressionValue resolveVariable(String variable, SkillContext context, @Nullable Entity target,
                                                  @Nullable Entity newSelf, Map<String, ExpressionValue> locals) {
        if (variable == null) {
            return ExpressionValue.nullValue();
        }
        ExpressionValue local = locals.get(variable);
        if (local != null) {
            return local;
        }
        if ("__BUILTIN_CONTEXT__".equals(variable) || "__BUILTIN_TARGET__".equals(variable)
                || "__BUILTIN_NEW_SELF__".equals(variable)) {
            return ExpressionValue.nullValue();
        }
        if (variable.startsWith("Val_")) {
            String valueName = variable.substring(4);
            ExpressionValue packValue = packValueProvider.apply(valueName);
            if (packValue != null) {
                return packValue;
            }
            ExpressionValue globalValue = GLOBAL_VALUES.get(valueName);
            return globalValue != null ? globalValue : ExpressionValue.nullValue();
        }
        if (variable.startsWith("VarFloat_")) {
            String objectiveName = variable.substring("VarFloat_".length());
            Entity entity = target != null ? target : context.getSelf();
            try {
                FloatScoreData score = DataStorage.get().getOrCreateScore(DataType.FLOAT, objectiveName);
                return score == null ? ExpressionValue.nullValue() : ExpressionValue.of(score.getValue(entity));
            } catch (IllegalStateException serverUnavailable) {
                return ExpressionValue.nullValue();
            }
        }
        if (variable.startsWith("VarString_")) {
            String objectiveName = variable.substring("VarString_".length());
            Entity entity = target != null ? target : context.getSelf();
            try {
                StringScoreData score = DataStorage.get().getOrCreateScore(DataType.STRING, objectiveName);
                return score == null ? ExpressionValue.nullValue() : ExpressionValue.of(score.getValue(entity));
            } catch (IllegalStateException serverUnavailable) {
                return ExpressionValue.nullValue();
            }
        }
        if (variable.startsWith("Var_")) {
            String objectiveName = "tacz_" + variable.substring("Var_".length());
            Entity entity = target != null ? target : context.getSelf();
            MinecraftServer server = CustomGun.getMinecraftServer();
            if (server == null) {
                return ExpressionValue.nullValue();
            }
            Scoreboard scoreboard = server.getScoreboard();
            Objective objective = scoreboard.getObjective(objectiveName);
            if (objective == null) {
                objective = scoreboard.addObjective(objectiveName, ObjectiveCriteria.DUMMY,
                        Component.literal(objectiveName), ObjectiveCriteria.DUMMY.getDefaultRenderType());
            }
            if (objective == null) {
                return ExpressionValue.nullValue();
            }
            Score score = scoreboard.getOrCreatePlayerScore(entity.getScoreboardName(), objective);
            return ExpressionValue.of(score.getScore());
        }
        if (variable.startsWith("PAPI_")) {
            Player player = target instanceof Player targetPlayer ? targetPlayer : context.getSelf();
            return ExpressionValue.of(PlaceholderAPIForge.setPlaceholders(player, variable.substring("PAPI_".length())));
        }
        if (variable.startsWith("VarPAPI_")) {
            Player player = target instanceof Player targetPlayer ? targetPlayer : context.getSelf();
            return ExpressionValue.of(PlaceholderAPIForge.setPlaceholders(player, variable.substring("VarPAPI_".length())));
        }
        if (variable.startsWith("Self")) {
            Entity self = newSelf != null ? newSelf : context.getSelf();
            return Variables.get(variable.substring("Self".length()), context, self);
        }
        if (variable.startsWith("Target")) {
            return Variables.get(variable.substring("Target".length()), context, context.getTarget());
        }
        if (variable.startsWith("VarSelf")) {
            Entity self = newSelf != null ? newSelf : context.getSelf();
            return Variables.get(variable.substring("VarSelf".length()), context, self);
        }
        if (variable.startsWith("VarTarget")) {
            return Variables.get(variable.substring("VarTarget".length()), context, context.getTarget());
        }
        if (variable.startsWith("Var")) {
            Entity resolved = target != null ? target : context.getSelf();
            return Variables.get(variable.substring("Var".length()), context, resolved);
        }
        return Variables.get(variable, context, target != null ? target : context.getSelf());
    }
}
