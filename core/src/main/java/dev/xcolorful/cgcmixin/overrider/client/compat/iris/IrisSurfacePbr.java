package dev.xcolorful.cgcmixin.overrider.client.compat.iris;

import com.mojang.blaze3d.platform.NativeImage;
import dev.xcolorful.cgcmixin.overrider.CgcmOverrider;
import dev.xcolorful.cgcmixin.overrider.client.compat.RendererCapabilities;
import dev.xcolorful.cgcmixin.overrider.client.render.surface.SurfaceFeed;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.DynamicTexture;

import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * F32 屏幕画面 PBR / 自发光接入（对应上游 {@code IrisSurfacePbr}）。
 * <p>
 * 通过反射向 Oculus/Iris 注册 {@code PBRTextureLoader<SurfaceFeed>}：
 * 屏幕 Feed 使用离屏 framebuffer 颜色纹理，绕过 {@code AbstractTexture} 自动跟踪，
 * 因而在分配纹理后通过 {@code TextureTracker.INSTANCE.trackTexture(id, feed)} 手动登记，
 * 并在释放/复用前调用 {@code PBRTextureManager.INSTANCE.onDeleteTexture(id)} 清理旧句柄。
 * 加载器返回 1×1 LabPBR 高光贴图（alpha 254 表示最大自发光、无色），使屏幕画面在
 * 支持自发光的光影包中保持可见；未安装 Oculus/Iris 或契约不符时安全降级。
 * 相机画面离屏世界渲染仍由 {@link IrisSurfacePipeline} 在光影包启用时降级为纯色/HUD 回退。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F32 Iris/光影兼容：屏幕 Feed 的 PBR 自发光加载器注册与纹理跟踪"})
public final class IrisSurfacePbr {

    private static final AtomicBoolean FAILURE_LOGGED = new AtomicBoolean();
    private static final AtomicBoolean TRACK_FAILURE_LOGGED = new AtomicBoolean();
    private static boolean attempted;
    private static boolean registered;
    private static boolean trackingFailed;
    private static Class<?> consumerClass;
    private static Method acceptSpecular;
    private static Method trackTexture;
    private static Method onDeleteTexture;
    private static Object tracker;
    private static Object textureManager;

    private IrisSurfacePbr() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static synchronized void register() {
        if (attempted) {
            return;
        }
        attempted = true;
        RendererCapabilities.Result capabilities = RendererCapabilities.current();
        if (!capabilities.surfacePbr()) {
            String reason = capabilities.paintPbr() ? capabilities.surfacePbrFailure()
                    : capabilities.paintPbrFailure();
            CgcmOverrider.LOGGER.info(
                    "[cgcmoverrider-debug] surface Iris PBR loader not registered (F32 degraded): {}; screen faces keep their plain texture",
                    reason);
            return;
        }
        try {
            String prefix = capabilities.packagePrefix();
            Class<?> registryClass = Class.forName(prefix + "texture.pbr.loader.PBRTextureLoaderRegistry");
            Class<?> loaderClass = Class.forName(prefix + "texture.pbr.loader.PBRTextureLoader");
            consumerClass = Class.forName(prefix + "texture.pbr.loader.PBRTextureLoader$PBRTextureConsumer");
            acceptSpecular = consumerClass.getMethod("acceptSpecularTexture", AbstractTexture.class);
            Object registry = registryClass.getField("INSTANCE").get(null);
            Object loader = Proxy.newProxyInstance(
                    loaderClass.getClassLoader(), new Class<?>[]{loaderClass}, IrisSurfacePbr::invoke);
            registryClass.getMethod("register", Class.class, loaderClass)
                    .invoke(registry, SurfaceFeed.class, loader);
            Class<?> trackerClass = Class.forName(prefix + "texture.TextureTracker");
            Class<?> pbrManagerClass = Class.forName(prefix + "texture.pbr.PBRTextureManager");
            tracker = trackerClass.getField("INSTANCE").get(null);
            textureManager = pbrManagerClass.getField("INSTANCE").get(null);
            trackTexture = trackerClass.getMethod("trackTexture", int.class, AbstractTexture.class);
            onDeleteTexture = pbrManagerClass.getMethod("onDeleteTexture", int.class);
            registered = true;
            CgcmOverrider.LOGGER.info(
                    "[cgcmoverrider-debug] surface Iris PBR loader registered package={} texture={} tracking=true",
                    prefix, SurfaceFeed.class.getSimpleName());
        } catch (ReflectiveOperationException | LinkageError | RuntimeException failure) {
            registered = false;
            logFailure(failure);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isAvailable() {
        return RendererCapabilities.current().surfacePbr();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isRegistered() {
        return registered;
    }

    /**
     * 在渲染线程分配/重建 Feed 颜色纹理后登记到 Iris 纹理跟踪器。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void track(SurfaceFeed feed) {
        if (feed == null || !isAvailable() || trackingFailed) {
            return;
        }
        int id = feed.getId();
        if (id < 0) {
            return;
        }
        if (trackTexture == null || onDeleteTexture == null || tracker == null || textureManager == null) {
            if (registered) {
                return;
            }
            register();
            if (trackTexture == null || onDeleteTexture == null || tracker == null || textureManager == null) {
                return;
            }
        }
        try {
            onDeleteTexture.invoke(textureManager, id);
            trackTexture.invoke(tracker, id, feed);
        } catch (ReflectiveOperationException | LinkageError | RuntimeException failure) {
            trackingFailed = true;
            if (TRACK_FAILURE_LOGGED.compareAndSet(false, true)) {
                CgcmOverrider.LOGGER.warn(
                        "[cgcmoverrider-debug] surface Iris PBR tracking degraded: {}", failure.toString());
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static Object invoke(Object proxy, Method method, Object[] args) {
        return switch (method.getName()) {
            case "load" -> {
                if (args != null && args.length == 3
                        && args[0] instanceof SurfaceFeed && args[2] != null) {
                    load(args[2]);
                }
                yield null;
            }
            case "toString" -> "cgcmoverrider:IrisSurfacePbr";
            case "hashCode" -> System.identityHashCode(proxy);
            case "equals" -> proxy == (args == null ? null : args[0]);
            default -> null;
        };
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void load(Object consumer) {
        NativeImage image = new NativeImage(1, 1, false);
        DynamicTexture emission = null;
        try {
            // LabPBR reserves alpha 255 for non-emissive; 254 is maximum emission.
            image.setPixelRGBA(0, 0, 0xfe000000);
            emission = new DynamicTexture(image);
            if (acceptSpecular != null) {
                acceptSpecular.invoke(consumer, emission);
                emission = null;
            }
        } catch (ReflectiveOperationException | LinkageError | RuntimeException failure) {
            logFailure(failure);
        } finally {
            if (emission != null) {
                emission.close();
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void logFailure(Throwable failure) {
        if (FAILURE_LOGGED.compareAndSet(false, true)) {
            CgcmOverrider.LOGGER.warn(
                    "[cgcmoverrider-debug] surface Iris PBR loader degraded: {}", failure.toString());
        }
    }
}
