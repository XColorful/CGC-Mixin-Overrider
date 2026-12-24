package dev.xcolorful.cgcmixin.overrider.client.render.surface;

import dev.xcolorful.cgcmixin.overrider.CgcmOverrider;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.compat.iris.IrisCompat;

import java.lang.reflect.Method;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * F21/F32 光影兼容降级探针。
 * <p>
 * 1.20.1 仅能确认光影包是否启用；离屏相机画面在光影下需要 Iris 管线/模板与后处理支持，
 * 当前统一降级并记录 F32 pending 日志，真实 PBR 管线留待 F32。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F21 屏幕画面系统：光影包检测与 F32 相机画面降级日志"})
public final class SurfaceIrisPbr {

    private static final AtomicBoolean WARNED = new AtomicBoolean();

    private SurfaceIrisPbr() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isShaderPackInUse() {
        if (IrisCompat.isUsingRenderPack()) {
            return true;
        }
        try {
            Class<?> api = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
            Object instance = api.getMethod("getInstance").invoke(null);
            Method method = api.getMethod("isShaderPackInUse");
            Object result = method.invoke(instance);
            return Boolean.TRUE.equals(result);
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return false;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isShadowPass() {
        if (IrisCompat.isRenderShadow()) {
            return true;
        }
        try {
            Class<?> api = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
            Object instance = api.getMethod("getInstance").invoke(null);
            Method method = api.getMethod("isRenderingShadowPass");
            Object result = method.invoke(instance);
            return Boolean.TRUE.equals(result);
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return false;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void track(SurfaceFeed feed) {
        if (WARNED.compareAndSet(false, true)) {
            CgcmOverrider.LOGGER.warn("[cgcmoverrider-debug] surface={} shaderpack-active F32 PBR pipeline pending; using texture fallback",
                    feed.id());
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static String unavailableReason() {
        return "Iris shader pack surface camera views are not supported yet (F32 pending); using solid-color/HUD fallback";
    }
}
