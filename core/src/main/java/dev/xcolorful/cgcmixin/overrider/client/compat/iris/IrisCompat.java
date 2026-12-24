package dev.xcolorful.cgcmixin.overrider.client.compat.iris;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;

import java.lang.reflect.Method;

/**
 * F32 Overrider 侧 Iris/Oculus 兼容入口。
 * <p>
 * 优先读取 CGC 的 {@code dev.xcolorful.customgun.client.compat.iris.IrisCompat}
 * 注入点；1.20.1 的 CGC 兼容点为空实现时，再通过反射调用 Iris API v0
 * （{@code net.irisshaders.iris.api.v0.IrisApi}，Oculus 1.6.13 与 1.7.0 均提供），
 * 不引入 Iris/Oculus 编译期依赖。未安装或 API 结构不符时返回中性值。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F32 Iris/光影兼容：光影包与阴影阶段查询的统一反射入口"})
public final class IrisCompat {

    private static volatile boolean apiResolved;
    private static Method isShaderPackInUse;
    private static Method isRenderingShadowPass;
    private static Object apiInstance;

    private IrisCompat() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isShaderPackInUse() {
        if (dev.xcolorful.customgun.client.compat.iris.IrisCompat.isUsingRenderPack()) {
            return true;
        }
        resolveApi();
        if (apiInstance == null || isShaderPackInUse == null) {
            return false;
        }
        try {
            return Boolean.TRUE.equals(isShaderPackInUse.invoke(apiInstance));
        } catch (ReflectiveOperationException | LinkageError | RuntimeException failure) {
            return false;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isRenderShadow() {
        if (dev.xcolorful.customgun.client.compat.iris.IrisCompat.isRenderShadow()) {
            return true;
        }
        resolveApi();
        if (apiInstance == null || isRenderingShadowPass == null) {
            return false;
        }
        try {
            return Boolean.TRUE.equals(isRenderingShadowPass.invoke(apiInstance));
        } catch (ReflectiveOperationException | LinkageError | RuntimeException failure) {
            return false;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void resolveApi() {
        if (apiResolved) {
            return;
        }
        synchronized (IrisCompat.class) {
            if (apiResolved) {
                return;
            }
            try {
                Class<?> api = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
                Object instance = api.getMethod("getInstance").invoke(null);
                isShaderPackInUse = api.getMethod("isShaderPackInUse");
                isRenderingShadowPass = api.getMethod("isRenderingShadowPass");
                apiInstance = instance;
            } catch (ReflectiveOperationException | LinkageError | RuntimeException ignored) {
                apiInstance = null;
            } finally {
                apiResolved = true;
            }
        }
    }
}
