package dev.xcolorful.cgcmixin.overrider.client.compat;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;

/**
 * F32 可选渲染适配器成员契约（对应上游 {@code RendererContract}）。
 * <p>
 * 通过 Mixin 字节码提供器读取目标类的 ClassNode，在不加载 Iris/Oculus 渲染类的前提下
 * 校验实际会用到的成员签名；契约不符时返回失败原因，由 {@link RendererCapabilities}
 * 统一降级，不硬依赖任何 Iris/Oculus 编译期类。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F32 Iris/光影兼容：Iris/Oculus 成员签名字节码契约校验"})
public final class RendererCapabilitiesContract {

    @NeedHumanReview
    @PureAiGenerated
    public interface Classes {
        @NeedHumanReview
        @PureAiGenerated
        ClassNode read(String name) throws Exception;
    }

    private static final String IRIS_API = "net.irisshaders.iris.";

    private final Classes classes;

    public RendererCapabilitiesContract(Classes classes) {
        this.classes = classes;
    }

    @NeedHumanReview
    @PureAiGenerated
    public String irisApi() {
        try {
            String api = IRIS_API + "api.v0.IrisApi";
            ClassNode node = classes.read(api);
            if ((node.access & Opcodes.ACC_INTERFACE) == 0) {
                throw new IllegalStateException(api + " is no longer an interface");
            }
            if (node.methods.stream().noneMatch(method -> method.name.equals("getInstance")
                    && method.desc.equals("()L" + api.replace('.', '/') + ";")
                    && (method.access & (Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC))
                    == (Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC))) {
                throw new IllegalStateException(api + ".getInstance() unavailable as a public static method");
            }
            publicInstanceMethod(api, "isShaderPackInUse", "()Z");
            publicInstanceMethod(api, "isRenderingShadowPass", "()Z");
            return null;
        } catch (Exception | LinkageError failure) {
            return failure.toString();
        }
    }

    /**
     * Oculus/Iris 的 PBR 加载器注册接口（1.7.0 与旧版 1.6.13 结构一致，仅包前缀不同）。
     */
    @NeedHumanReview
    @PureAiGenerated
    public String paintPbr(String packagePrefix) {
        try {
            String registry = packagePrefix + "texture.pbr.loader.PBRTextureLoaderRegistry";
            String loader = packagePrefix + "texture.pbr.loader.PBRTextureLoader";
            String consumer = loader + "$PBRTextureConsumer";
            if ((classes.read(registry).access & Opcodes.ACC_INTERFACE) != 0
                    || (classes.read(loader).access & Opcodes.ACC_INTERFACE) == 0
                    || (classes.read(consumer).access & Opcodes.ACC_INTERFACE) == 0) {
                throw new IllegalStateException("PBR registry/loader class kinds changed");
            }
            String registryDescriptor = "L" + registry.replace('.', '/') + ";";
            if (classes.read(registry).fields.stream().noneMatch(field -> field.name.equals("INSTANCE")
                    && field.desc.equals(registryDescriptor)
                    && (field.access & (Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC))
                    == (Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC))) {
                throw new IllegalStateException(registry + ".INSTANCE unavailable");
            }
            publicInstanceMethod(registry, "register",
                    "(Ljava/lang/Class;L" + loader.replace('.', '/') + ";)V");
            publicInstanceMethod(loader, "load",
                    "(Lnet/minecraft/client/renderer/texture/AbstractTexture;"
                            + "Lnet/minecraft/server/packs/resources/ResourceManager;"
                            + "L" + consumer.replace('.', '/') + ";)V");
            for (String name : new String[]{"acceptNormalTexture", "acceptSpecularTexture"}) {
                publicInstanceMethod(consumer, name,
                        "(Lnet/minecraft/client/renderer/texture/AbstractTexture;)V");
            }
            return null;
        } catch (Exception | LinkageError failure) {
            return failure.toString();
        }
    }

    /**
     * 屏幕 Feed 纹理跟踪（Framebuffer 纹理绕过 AbstractTexture 自动跟踪，需手动登记与删除）。
     */
    @NeedHumanReview
    @PureAiGenerated
    public String surfacePbr(String packagePrefix) {
        try {
            String tracker = packagePrefix + "texture.TextureTracker";
            String manager = packagePrefix + "texture.pbr.PBRTextureManager";
            field(tracker, "INSTANCE", "L" + tracker.replace('.', '/') + ";");
            field(manager, "INSTANCE", "L" + manager.replace('.', '/') + ";");
            publicInstanceMethod(tracker, "trackTexture",
                    "(ILnet/minecraft/client/renderer/texture/AbstractTexture;)V");
            publicInstanceMethod(manager, "onDeleteTexture", "(I)V");
            return null;
        } catch (Exception | LinkageError failure) {
            return failure.toString();
        }
    }

    /**
     * Oculus/Iris 世界管线开关契约（仅用于诊断；Overrider 当前不创建辅助世界管线）。
     */
    @NeedHumanReview
    @PureAiGenerated
    public String views(String packagePrefix) {
        try {
            String manager = packagePrefix + "pipeline.PipelineManager";
            String pipeline = "L" + (packagePrefix + "pipeline.WorldRenderingPipeline").replace('.', '/') + ";";
            field(manager, "pipelineFactory", "Ljava/util/function/Function;");
            field(manager, "pipeline", pipeline);
            method(manager, "preparePipeline",
                    "(L" + (packagePrefix + "shaderpack.materialmap.NamespacedId").replace('.', '/') + ";)" + pipeline);
            method(manager, "getPipelineNullable", "()" + pipeline);
            method(manager, "getPipeline", "()Ljava/util/Optional;");
            method(manager, "destroyPipeline", "()V");
            method(manager, "resetTextureState", "()V");
            method(manager, "getVersionCounterForSodiumShaderReload", "()I");
            publicInstanceMethod(packagePrefix + "pipeline.WorldRenderingPipeline", "destroy", "()V");
            publicInstanceMethod(packagePrefix + "pipeline.WorldRenderingPipeline",
                    "getSodiumTerrainPipeline",
                    "()L" + (packagePrefix + "pipeline.SodiumTerrainPipeline").replace('.', '/') + ";");
            if (packagePrefix.startsWith("net.irisshaders.")) {
                method(packagePrefix + "pipeline.VanillaRenderingPipeline", "<init>", "()V");
                field(packagePrefix + "pipeline.IrisRenderingPipeline", "shaderStorageBufferHolder",
                        "L" + (packagePrefix + "gl.buffer.ShaderStorageBufferHolder").replace('.', '/') + ";");
                method(packagePrefix + "gl.buffer.ShaderStorageBufferHolder", "setupBuffers", "()V");
            }
            return null;
        } catch (Exception | LinkageError failure) {
            return failure.toString();
        }
    }

    /**
     * Iris 扩展顶点格式与扩展地形格式开关契约（仅用于诊断；Overrider 当前不切换地形程序）。
     */
    @NeedHumanReview
    @PureAiGenerated
    public String terrain(String packagePrefix) {
        try {
            for (String name : new String[]{"ATTRIBUTE_POSITION_ID", "ATTRIBUTE_COLOR",
                    "ATTRIBUTE_BLOCK_TEXTURE", "ATTRIBUTE_LIGHT_TEXTURE"}) {
                field(packagePrefix + "compat.sodium.impl.IrisChunkShaderBindingPoints", name, "I");
            }
            field(packagePrefix + "compat.sodium.impl.vertex_format.IrisModelVertexFormats",
                    "MODEL_VERTEX_XHFP",
                    "L" + (packagePrefix + "compat.sodium.impl.vertex_format.terrain_xhfp.XHFPModelVertexType")
                            .replace('.', '/') + ";");
            publicInstanceMethod(packagePrefix + "shaderpack.materialmap.WorldRenderingSettings",
                    "shouldUseExtendedVertexFormat", "()Z");
            return null;
        } catch (Exception | LinkageError failure) {
            return failure.toString();
        }
    }

    private void field(String owner, String name, String descriptor) throws Exception {
        if (classes.read(owner).fields.stream()
                .noneMatch(field -> field.name.equals(name) && field.desc.equals(descriptor))) {
            throw new IllegalStateException(owner + "." + name + ": expected " + descriptor);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private void method(String owner, String name, String descriptor) throws Exception {
        if (classes.read(owner).methods.stream()
                .noneMatch(method -> method.name.equals(name) && method.desc.equals(descriptor))) {
            throw new IllegalStateException(owner + "." + name + descriptor + " unavailable");
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private void publicInstanceMethod(String owner, String name, String descriptor) throws Exception {
        if (classes.read(owner).methods.stream().noneMatch(method -> method.name.equals(name)
                && method.desc.equals(descriptor)
                && (method.access & (Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC)) == Opcodes.ACC_PUBLIC)) {
            throw new IllegalStateException(owner + "." + name + descriptor
                    + " unavailable as a public instance method");
        }
    }
}
