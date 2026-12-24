package dev.xcolorful.cgcmixin.overrider.client.compat.iris;

import dev.xcolorful.cgcmixin.overrider.CgcmOverrider;
import dev.xcolorful.cgcmixin.overrider.client.compat.RendererCapabilities;
import dev.xcolorful.cgcmixin.overrider.client.paint.PaintPbr;
import dev.xcolorful.cgcmixin.overrider.client.render.paint.PaintResidentTexture;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.SimpleTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;

import java.io.IOException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * F32 涂装 PBR 加载器注册（对应上游 {@code IrisPaintPbr}）。
 * <p>
 * 通过反射把动态代理实现的 {@code PBRTextureLoader<PaintResidentTexture>} 注册到
 * Oculus/Iris 的 {@code PBRTextureLoaderRegistry.INSTANCE}，不引入编译期依赖：
 * <ul>
 *     <li>涂装合成产生的法线/高光贴图由 {@link PaintResidentTexture#normal()} /
 *     {@link PaintResidentTexture#specular()} 提供，以借用包装交给 Iris，避免 PBR 缓存回收时
 *     释放 resident 自有贴图；</li>
 *     <li>没有预合成贴图时回退读取显示 JSON 指明的外部伴随贴图（{@code _n}/{@code _s}）；</li>
 *     <li>Oculus/Iris 未安装、契约不符或注册失败时保留降级日志，不影响普通贴图渲染。</li>
 * </ul>
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F32 Iris/光影兼容：涂装 PBR 加载器反射注册与降级"})
public final class IrisPaintPbr {

    private static final AtomicBoolean FAILURE_LOGGED = new AtomicBoolean();
    private static boolean attempted;
    private static boolean registered;
    private static Class<?> consumerClass;
    private static Method acceptNormal;
    private static Method acceptSpecular;

    private IrisPaintPbr() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static synchronized void register() {
        if (attempted) {
            return;
        }
        attempted = true;
        RendererCapabilities.Result capabilities = RendererCapabilities.current();
        if (!capabilities.paintPbr()) {
            CgcmOverrider.LOGGER.info(
                    "[cgcmoverrider-debug] paint Iris PBR loader not registered (F32 degraded): {}; composed normal/specular maps remain available via PaintResidentTexture",
                    capabilities.paintPbrFailure());
            return;
        }
        try {
            String prefix = capabilities.packagePrefix();
            Class<?> registryClass = Class.forName(prefix + "texture.pbr.loader.PBRTextureLoaderRegistry");
            Class<?> loaderClass = Class.forName(prefix + "texture.pbr.loader.PBRTextureLoader");
            consumerClass = Class.forName(prefix + "texture.pbr.loader.PBRTextureLoader$PBRTextureConsumer");
            acceptNormal = consumerClass.getMethod("acceptNormalTexture", AbstractTexture.class);
            acceptSpecular = consumerClass.getMethod("acceptSpecularTexture", AbstractTexture.class);
            Object registry = registryClass.getField("INSTANCE").get(null);
            Object loader = Proxy.newProxyInstance(
                    loaderClass.getClassLoader(), new Class<?>[]{loaderClass}, IrisPaintPbr::invoke);
            registryClass.getMethod("register", Class.class, loaderClass)
                    .invoke(registry, PaintResidentTexture.class, loader);
            registered = true;
            CgcmOverrider.LOGGER.info(
                    "[cgcmoverrider-debug] paint Iris PBR loader registered package={} texture={}",
                    prefix, PaintResidentTexture.class.getSimpleName());
        } catch (ReflectiveOperationException | LinkageError | RuntimeException failure) {
            registered = false;
            logFailure(failure);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isRegistered() {
        return registered;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static Object invoke(Object proxy, Method method, Object[] args) {
        return switch (method.getName()) {
            case "load" -> {
                if (args != null && args.length == 3
                        && args[0] instanceof PaintResidentTexture resident
                        && args[1] instanceof ResourceManager manager) {
                    load(resident, manager, args[2]);
                }
                yield null;
            }
            case "toString" -> "cgcmoverrider:IrisPaintPbr";
            case "hashCode" -> System.identityHashCode(proxy);
            case "equals" -> proxy == (args == null ? null : args[0]);
            default -> null;
        };
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void load(PaintResidentTexture resident, ResourceManager manager, Object consumer) {
        try {
            resident.requestPbr();
            PaintPbr.Sources sources = resident.pbr();
            AbstractTexture normal = resident.normal() != null
                    ? new Borrowed(resident.normal())
                    : sources == null ? null : map(sources.normal(), manager);
            if (normal != null && acceptNormal != null) {
                acceptNormal.invoke(consumer, normal);
            }
            AbstractTexture specular = resident.specular() != null
                    ? new Borrowed(resident.specular())
                    : sources == null ? null : map(sources.specular(), manager);
            if (specular != null && acceptSpecular != null) {
                acceptSpecular.invoke(consumer, specular);
            }
        } catch (ReflectiveOperationException | LinkageError | RuntimeException failure) {
            logFailure(failure);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static AbstractTexture map(ResourceLocation id, ResourceManager manager) {
        if (id == null || manager.getResource(id).isEmpty()) {
            return null;
        }
        SimpleTexture texture = new SimpleTexture(id);
        try {
            texture.load(manager);
            return texture;
        } catch (IOException failure) {
            texture.close();
            CgcmOverrider.LOGGER.warn(
                    "[cgcmoverrider-debug] paint Iris PBR: unreadable companion map {}; using shader default",
                    id, failure);
            return null;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void logFailure(Throwable failure) {
        if (FAILURE_LOGGED.compareAndSet(false, true)) {
            CgcmOverrider.LOGGER.warn(
                    "[cgcmoverrider-debug] paint Iris PBR loader degraded: {}", failure.toString());
        }
    }

    /**
     * 借用 resident 自有贴图的只读句柄：PBR 缓存回收时不会释放 resident 贴图。
     */
    @NeedHumanReview
    @PureAiGenerated
    private static final class Borrowed extends AbstractTexture {

        private final AbstractTexture owner;

        Borrowed(AbstractTexture owner) {
            this.owner = owner;
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public int getId() {
            return owner.getId();
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public void setFilter(boolean blur, boolean mipmap) {
            owner.setFilter(blur, mipmap);
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public void load(ResourceManager manager) {
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public void close() {
        }

        @NeedHumanReview
        @PureAiGenerated
        @Override
        public void releaseId() {
        }
    }
}
