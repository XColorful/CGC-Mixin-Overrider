package dev.xcolorful.cgcmixin.overrider.client.render.surface;

import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;

/**
 * F21 动态面顶点转发器：通过标准 {@link VertexConsumer} 接口转发顶点。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F21 屏幕画面系统：动态面 VertexConsumer 转发"})
public final class SurfaceVertexConsumer implements VertexConsumer {

    private final VertexConsumer delegate;

    public SurfaceVertexConsumer(VertexConsumer delegate) {
        this.delegate = delegate;
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public VertexConsumer vertex(double x, double y, double z) {
        this.delegate.vertex(x, y, z);
        return this;
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public VertexConsumer color(int red, int green, int blue, int alpha) {
        this.delegate.color(red, green, blue, alpha);
        return this;
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public VertexConsumer uv(float u, float v) {
        this.delegate.uv(u, v);
        return this;
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public VertexConsumer overlayCoords(int u, int v) {
        this.delegate.overlayCoords(u, v);
        return this;
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public VertexConsumer uv2(int u, int v) {
        this.delegate.uv2(u, v);
        return this;
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public VertexConsumer normal(float x, float y, float z) {
        this.delegate.normal(x, y, z);
        return this;
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void endVertex() {
        this.delegate.endVertex();
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void defaultColor(int red, int green, int blue, int alpha) {
        this.delegate.defaultColor(red, green, blue, alpha);
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void unsetDefaultColor() {
        this.delegate.unsetDefaultColor();
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void vertex(float x, float y, float z, float red, float green, float blue,
                       float alpha, float u, float v, int overlay, int light,
                       float normalX, float normalY, float normalZ) {
        this.delegate.vertex(x, y, z, red, green, blue, alpha, u, v, overlay, light,
                normalX, normalY, normalZ);
    }
}
