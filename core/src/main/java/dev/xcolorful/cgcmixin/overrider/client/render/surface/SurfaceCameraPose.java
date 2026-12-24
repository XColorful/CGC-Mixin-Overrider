package dev.xcolorful.cgcmixin.overrider.client.render.surface;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * F21 已解析的世界相机位姿、镜头与画面处理选项。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F21 屏幕画面系统：屏幕相机位姿与插值"})
public record SurfaceCameraPose(Vec3 position, float yaw, float pitch, float roll, float fov,
                                float distance, String vision, boolean shaders) {

    @NeedHumanReview
    @PureAiGenerated
    SurfaceCameraPose blendFrom(SurfaceCameraPose start, float progress) {
        float t = progress * progress * (3.0f - 2.0f * progress);
        return new SurfaceCameraPose(start.position.lerp(position, t),
                rotation(t, start.yaw, yaw),
                Mth.lerp(t, start.pitch, pitch),
                rotation(t, start.roll, roll),
                Mth.lerp(t, start.fov, fov),
                Mth.lerp(t, start.distance, distance),
                vision, shaders);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static float rotation(float t, float start, float end) {
        return start + Mth.wrapDegrees(end - start) * t;
    }
}
