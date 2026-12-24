package dev.xcolorful.cgcmixin.overrider.core.skill.expression;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.skill.context.SkillContext;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 表达式运行时实例（对应上游 {@code ExpressionInstance}）：解析目标/自身选择器与局部变量，
 * 按 {@code instant}/{@code cacheOnGet} 缓存求值结果。
 */
@NeedHumanReview
@PureAiGenerated
public final class ExpressionInstance {

    private final ExpressionData data;
    private @Nullable SelectorInstance targetSelector;
    private @Nullable SelectorInstance selfSelector;
    private Map<String, ExpressionInstance> variables = Map.of();
    private @Nullable ExpressionValue cachedValue;

    public ExpressionInstance(ExpressionData data) {
        this.data = data;
    }

    @NeedHumanReview
    @PureAiGenerated
    public void prepare(SkillContext context) {
        if (this.data.getTarget() != null) {
            this.targetSelector = new SelectorInstance(this.data.getTarget());
            this.targetSelector.prepare(context);
        }
        if (this.data.getSelf() != null) {
            this.selfSelector = new SelectorInstance(this.data.getSelf());
            this.selfSelector.prepare(context);
        }
        this.variables = ExpressionData.createMap(this.data.getVariables(), context);
        if (this.data.isInstant()) {
            this.cachedValue = this.eval(context, null);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public ExpressionValue get(SkillContext context, @Nullable Entity defaultTarget) {
        if (this.cachedValue != null) {
            return this.cachedValue;
        }
        if (this.data.isCacheOnGet()) {
            this.cachedValue = this.eval(context, defaultTarget);
            return this.cachedValue;
        }
        return this.eval(context, defaultTarget);
    }

    @NeedHumanReview
    @PureAiGenerated
    private ExpressionValue eval(SkillContext context, @Nullable Entity defaultTarget) {
        Entity target = this.targetSelector != null ? this.targetSelector.getTarget(context) : defaultTarget;
        Entity self = this.selfSelector != null ? this.selfSelector.getTarget(context) : null;
        Map<String, ExpressionValue> locals = new LinkedHashMap<>();
        for (Map.Entry<String, ExpressionInstance> entry : this.variables.entrySet()) {
            locals.put(entry.getKey(), entry.getValue().get(context, target));
        }
        return ExpressionHelper.evaluate(this.data.getExpression(), context, target, self, locals);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable ExpressionInstance createNullable(@Nullable ExpressionData data, SkillContext context) {
        if (data == null) {
            return null;
        }
        return data.create(context);
    }
}
