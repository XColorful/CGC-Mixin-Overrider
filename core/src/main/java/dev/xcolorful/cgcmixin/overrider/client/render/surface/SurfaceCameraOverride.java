package dev.xcolorful.cgcmixin.overrider.client.render.surface;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.surface.SurfaceCameraUpdate;

/**
 * F21 屏幕相机覆盖：保存额外 JSON 格式适配、按 Feed 的覆盖状态与过渡起始位姿。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F21 屏幕画面系统：屏幕相机覆盖与过渡插值"})
final class SurfaceCameraOverride {

    final SurfaceCameraUpdate values;
    final SurfaceCameraPose start;
    final long startedNanos;
    final long durationMillis;

    SurfaceCameraOverride(SurfaceCameraUpdate values, SurfaceCameraPose start, long now, long duration) {
        this.values = values;
        this.start = start;
        this.startedNanos = now;
        this.durationMillis = duration;
    }

    @NeedHumanReview
    @PureAiGenerated
    boolean enabled() {
        return this.values != null;
    }

    @NeedHumanReview
    @PureAiGenerated
    SurfaceCameraPose interpolate(SurfaceCameraPose target, long now) {
        if (target == null || this.start == null || this.durationMillis == 0) {
            return target;
        }
        double progress = (now - this.startedNanos) / 1_000_000.0 / this.durationMillis;
        return progress >= 1.0 ? target : target.blendFrom(this.start, (float) progress);
    }

    @NeedHumanReview
    @PureAiGenerated
    static SurfaceCameraUpdate fromConfig(SurfaceConfig.Camera source) {
        SurfaceConfig.validateCamera(source);
        return new SurfaceCameraUpdate(source.space, null,
                source.position[0], source.position[1], source.position[2],
                source.yaw, source.pitch, source.roll, 0L,
                source.fov, source.distance, source.vision, source.shaders);
    }

    @NeedHumanReview
    @PureAiGenerated
    static SurfaceDefinition.Camera settings(SurfaceCameraUpdate values, SurfaceDefinition.Camera resource) {
        SurfaceDefinition.Camera base = resource == null
                ? SurfaceDefinition.Camera.copyOf(new SurfaceConfig.Camera()) : resource;
        return base.withValues(values.space(), values.x(), values.y(), values.z(),
                values.yaw(), values.pitch(), values.roll(), values.fov(), values.distance(),
                values.vision(), values.shaders());
    }
}
