package dev.xcolorful.cgcmixin.overrider.core.skill.expression;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.camera.CameraRaycastService;
import dev.xcolorful.cgcmixin.overrider.core.camera.CameraTraceResult;
import dev.xcolorful.cgcmixin.overrider.core.skill.context.SkillContext;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

import java.util.function.Function;
import java.util.function.Supplier;

/**
 * 相机射线条件求值入口（对应上游 {@code CameraTraceEvaluation}）。
 * <p>
 * 在同一求值作用域内复用同一观察者的射线结果，并在作用域结束时清理缓存；
 * 无相机状态时回退到玩家自身视角（由 {@link CameraRaycastService} 处理）。
 */
@NeedHumanReview
@PureAiGenerated
public final class CameraTraceEvaluation {

    private static volatile Function<Entity, CameraTraceResult> entityTracer = CameraRaycastService::trace;

    private CameraTraceEvaluation() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setEntityTracer(Function<Entity, CameraTraceResult> tracer) {
        entityTracer = tracer == null ? CameraRaycastService::trace : tracer;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static CameraTraceResult traceEntity(Entity viewer) {
        return entityTracer.apply(viewer);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static CameraTraceResult trace(SkillContext context, @Nullable Entity target) {
        Entity viewer = target != null ? target : context.getSelf();
        CameraTraceEvaluationScope scope = context.getCameraTraceEvaluationScope();
        return scope != null ? scope.trace(viewer) : traceEntity(viewer);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static <T> T withFreshScope(SkillContext context, Supplier<T> block) {
        CameraTraceEvaluationScope previous = context.getCameraTraceEvaluationScope();
        CameraTraceEvaluationScope scope = new CameraTraceEvaluationScope();
        context.setCameraTraceEvaluationScope(scope);
        try {
            return block.get();
        } finally {
            scope.invalidate();
            context.setCameraTraceEvaluationScope(previous);
            if (previous != null) {
                previous.invalidate();
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void withFreshScope(SkillContext context, Runnable block) {
        withFreshScope(context, () -> {
            block.run();
            return null;
        });
    }

    @NeedHumanReview
    @PureAiGenerated
    public static <T> T withScope(SkillContext context, Supplier<T> block) {
        if (context.getCameraTraceEvaluationScope() != null) {
            return block.get();
        }
        return withFreshScope(context, block);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static <T> T withScope(SkillContext context, CameraTraceEvaluationScope scope, Supplier<T> block) {
        CameraTraceEvaluationScope previous = context.getCameraTraceEvaluationScope();
        context.setCameraTraceEvaluationScope(scope);
        try {
            return block.get();
        } finally {
            context.setCameraTraceEvaluationScope(previous);
        }
    }
}
