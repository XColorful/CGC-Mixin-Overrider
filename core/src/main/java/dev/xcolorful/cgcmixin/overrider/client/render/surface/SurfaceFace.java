package dev.xcolorful.cgcmixin.overrider.client.render.surface;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.model.bedrock.BedrockPolygon;

/**
 * F21 不可变 UV 映射：模型加载时根据多边形 UV 范围计算，独立于 Feed 的 GPU 生命周期。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F21 屏幕画面系统：面 UV 归一化映射"})
public final class SurfaceFace {

    final String feed;
    final float minU;
    final float minV;
    final float scaleU;
    final float scaleV;
    final boolean mirror;
    final int quarterTurns;

    public SurfaceFace(SurfaceConfig.Face definition, BedrockPolygon polygon) {
        this.feed = definition.feed;
        this.mirror = definition.mirror;
        this.quarterTurns = Math.floorMod(definition.rotation / 90, 4);
        float left = Float.POSITIVE_INFINITY;
        float top = Float.POSITIVE_INFINITY;
        float right = Float.NEGATIVE_INFINITY;
        float bottom = Float.NEGATIVE_INFINITY;
        for (var vertex : polygon.vertices) {
            left = Math.min(left, vertex.u());
            top = Math.min(top, vertex.v());
            right = Math.max(right, vertex.u());
            bottom = Math.max(bottom, vertex.v());
        }
        this.minU = left;
        this.minV = top;
        this.scaleU = right == left ? 0 : 1 / (right - left);
        this.scaleV = bottom == top ? 0 : 1 / (bottom - top);
    }
}
