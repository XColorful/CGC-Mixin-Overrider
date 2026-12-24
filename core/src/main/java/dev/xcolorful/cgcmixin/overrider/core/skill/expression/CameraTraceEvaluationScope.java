package dev.xcolorful.cgcmixin.overrider.core.skill.expression;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.camera.CameraTraceResult;
import net.minecraft.world.entity.Entity;

import java.util.IdentityHashMap;
import java.util.Map;

/**
 * 单次表达式/动作求值期间共享的相机射线结果缓存（对应上游 {@code CameraTraceEvaluationScope}）。
 */
@NeedHumanReview
@PureAiGenerated
public final class CameraTraceEvaluationScope {

    private final Map<Entity, CameraTraceResult> results = new IdentityHashMap<>();

    @NeedHumanReview
    @PureAiGenerated
    public CameraTraceResult trace(Entity viewer) {
        CameraTraceResult cached = this.results.get(viewer);
        if (cached != null) {
            return cached;
        }
        CameraTraceResult computed = CameraTraceEvaluation.traceEntity(viewer);
        this.results.put(viewer, computed);
        return computed;
    }

    @NeedHumanReview
    @PureAiGenerated
    public void invalidate() {
        this.results.clear();
    }
}
