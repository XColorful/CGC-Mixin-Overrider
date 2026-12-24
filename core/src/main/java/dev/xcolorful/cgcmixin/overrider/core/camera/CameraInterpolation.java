package dev.xcolorful.cgcmixin.overrider.core.camera;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.util.Mth;

/**
 * 镜头路径插值工具（对应上游 {@code CameraInterpolation}，服务端路径会话与客户端相机共用）。
 */
@NeedHumanReview
@PureAiGenerated
public final class CameraInterpolation {

    private CameraInterpolation() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static float smoothstep(float progress) {
        float t = Mth.clamp(progress, 0.0f, 1.0f);
        return t * t * (3.0f - 2.0f * t);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static float rotation(float progress, float from, float to) {
        return Mth.rotLerp(progress, from, to);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static double catmullRom(float t, double p0, double p1, double p2, double p3) {
        double t2 = (double) t * t;
        double t3 = t2 * t;
        return 0.5 * ((2.0 * p1)
                + (-p0 + p2) * t
                + (2.0 * p0 - 5.0 * p1 + 4.0 * p2 - p3) * t2
                + (-p0 + 3.0 * p1 - 3.0 * p2 + p3) * t3);
    }
}
