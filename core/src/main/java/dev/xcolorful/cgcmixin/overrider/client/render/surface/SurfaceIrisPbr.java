package dev.xcolorful.cgcmixin.overrider.client.render.surface;

import dev.xcolorful.cgcmixin.overrider.CgcmOverrider;
import dev.xcolorful.cgcmixin.overrider.client.compat.iris.IrisCompat;
import dev.xcolorful.cgcmixin.overrider.client.compat.iris.IrisSurfacePbr;
import dev.xcolorful.cgcmixin.overrider.client.compat.iris.IrisSurfacePipeline;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * F21/F32 光影兼容外观（保留 F21 调用点）：光影包/阴影 pass 查询统一委托
 * {@link IrisCompat}，PBR 注册与纹理跟踪委托 {@link IrisSurfacePbr}，
 * 相机画面不可用原因委托 {@link IrisSurfacePipeline}。
 * <p>
 * 1.20.1 在光影包启用时离屏相机画面仍降级为纯色/HUD 回退（无辅助 Iris 世界管线与
 * shader 资源），但屏幕 Feed 的自发光 PBR 加载器与纹理跟踪会在 Oculus 契约匹配时真实注册。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F21 屏幕画面系统：光影包检测与 F32 兼容委托"})
public final class SurfaceIrisPbr {

    private static final AtomicBoolean WARNED = new AtomicBoolean();

    private SurfaceIrisPbr() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isShaderPackInUse() {
        return IrisCompat.isShaderPackInUse();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isShadowPass() {
        return IrisCompat.isRenderShadow();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void track(SurfaceFeed feed) {
        if (IrisSurfacePbr.isAvailable()) {
            IrisSurfacePbr.track(feed);
            return;
        }
        if (isShaderPackInUse() && WARNED.compareAndSet(false, true)) {
            CgcmOverrider.LOGGER.warn(
                    "[cgcmoverrider-debug] surface={} shaderpack-active but Iris surface PBR loader/tracking is unavailable; using texture fallback",
                    feed.id());
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static String unavailableReason() {
        return IrisSurfacePipeline.unavailableReason();
    }
}
