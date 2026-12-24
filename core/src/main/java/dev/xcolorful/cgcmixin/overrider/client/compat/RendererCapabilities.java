package dev.xcolorful.cgcmixin.overrider.client.compat;

import dev.xcolorful.cgcmixin.overrider.CgcmOverrider;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import org.spongepowered.asm.service.MixinService;

/**
 * F32 渲染能力探测与契约缓存（对应上游 {@code RendererCapabilities}）。
 * <p>
 * 判定当前环境是否存在 Oculus/Iris、可用的 PBR 加载器与屏幕纹理跟踪契约，
 * 以及 Iris 辅助世界管线/地形绑定适配器是否可用。结果与当前光影包开关无关，
 * 只反映模组存在性与 API 契约；配置/渲染阶段再决定是否启用。
 * 本模组当前可真实接入的是涂装/屏幕 PBR 加载器与纹理跟踪；
 * Iris 辅助世界管线、地形重绑定与后处理 shader 因禁止新增 shader 资源与缺少稳定 API 保留降级原因。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F32 Iris/光影兼容：能力探测、契约校验结果与降级原因"})
public final class RendererCapabilities {

    public static final String MODERN_PACKAGE = "net.irisshaders.iris.";
    public static final String LEGACY_PACKAGE = "net.coderbot.iris.";

    private static Result detected;

    /**
     * @param packagePrefix      Iris/Oculus 内部包前缀；未安装或不认识布局时为 null
     * @param apiFailure         IrisApi v0 查询契约失败原因
     * @param viewFailure        Iris 辅助世界管线能力不可用原因
     * @param terrainFailure     Iris 地形绑定能力不可用原因
     * @param paintPbrFailure    涂装 PBR 加载器注册契约失败原因
     * @param surfacePbrFailure  屏幕 PBR 加载器/纹理跟踪契约失败原因
     */
    @NeedHumanReview
    @PureAiGenerated
    public record Result(String packagePrefix,
                         String apiFailure,
                         String viewFailure,
                         String terrainFailure,
                         String paintPbrFailure,
                         String surfacePbrFailure) {

        @NeedHumanReview
        @PureAiGenerated
        public boolean irisApi() {
            return packagePrefix != null && apiFailure == null;
        }

        @NeedHumanReview
        @PureAiGenerated
        public boolean irisViews() {
            return irisApi() && viewFailure == null;
        }

        @NeedHumanReview
        @PureAiGenerated
        public boolean terrainBindings() {
            return irisViews() && terrainFailure == null;
        }

        @NeedHumanReview
        @PureAiGenerated
        public boolean paintPbr() {
            return packagePrefix != null && paintPbrFailure == null;
        }

        @NeedHumanReview
        @PureAiGenerated
        public boolean surfacePbr() {
            return paintPbr() && surfacePbrFailure == null;
        }

        @NeedHumanReview
        @PureAiGenerated
        public String cameraFailure() {
            if (packagePrefix == null) {
                return apiFailure;
            }
            return viewFailure != null ? viewFailure : terrainFailure;
        }
    }

    private RendererCapabilities() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static synchronized Result current() {
        if (detected != null) {
            return detected;
        }
        detected = detect();
        log(detected);
        return detected;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static Result detect() {
        if (!RendererCapabilitiesPresence.shaderModPresent()) {
            String missing = "Oculus/Iris is not installed";
            return new Result(null, missing, missing, missing, missing, missing);
        }
        RendererCapabilitiesContract.Classes classes;
        try {
            classes = name -> MixinService.getService().getBytecodeProvider().getClassNode(name);
        } catch (Throwable failure) {
            String unavailable = "Mixin bytecode provider is unavailable: " + failure;
            return new Result(null, unavailable, unavailable, unavailable, unavailable, unavailable);
        }
        String packagePrefix;
        try {
            classes.read(MODERN_PACKAGE + "pipeline.PipelineManager");
            packagePrefix = MODERN_PACKAGE;
        } catch (Throwable modernMissing) {
            try {
                classes.read(LEGACY_PACKAGE + "pipeline.PipelineManager");
                packagePrefix = LEGACY_PACKAGE;
            } catch (Throwable legacyMissing) {
                String unsupported = "Unsupported Oculus/Iris layout (neither "
                        + MODERN_PACKAGE + " nor " + LEGACY_PACKAGE + " PipelineManager was found)";
                return new Result(null, unsupported, unsupported, unsupported, unsupported, unsupported);
            }
        }
        RendererCapabilitiesContract contract = new RendererCapabilitiesContract(classes);
        String apiFailure = contract.irisApi();
        String paintPbrFailure = contract.paintPbr(packagePrefix);
        String surfacePbrFailure = contract.surfacePbr(packagePrefix);
        String viewFailure;
        String terrainFailure;
        if (!RendererCapabilitiesPresence.sodiumFamilyPresent()) {
            String terrainMissing = "No supported terrain adapter is installed (Embeddium/Sodium not detected)";
            viewFailure = terrainMissing;
            terrainFailure = terrainMissing;
        } else {
            String viewContractFailure = contract.views(packagePrefix);
            String terrainContractFailure = contract.terrain(packagePrefix);
            viewFailure = viewContractFailure != null
                    ? viewContractFailure
                    : "Iris auxiliary view pipelines are not implemented in Overrider 1.20.1 "
                    + "(scope/flashlight depth views and surface camera shader views require shader/depth assets)";
            terrainFailure = terrainContractFailure != null
                    ? terrainContractFailure
                    : "Iris terrain program rebinding is not implemented in Overrider 1.20.1";
        }
        return new Result(packagePrefix, apiFailure, viewFailure, terrainFailure,
                paintPbrFailure, surfacePbrFailure);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void log(Result result) {
        String modId = RendererCapabilitiesPresence.shaderModId();
        String version = RendererCapabilitiesPresence.shaderModVersion();
        CgcmOverrider.LOGGER.info(
                "[cgcmoverrider-debug] iris capabilities mod={} version={} embeddium={} sodium={} sbm={} package={} api={} paintPbr={} surfacePbr={} views={} terrain={}",
                modId == null ? "none" : modId,
                version == null ? "none" : version,
                RendererCapabilitiesPresence.embeddiumPresent(),
                RendererCapabilitiesPresence.sodiumPresent(),
                RendererCapabilitiesPresence.simpleBedrockModelPresent(),
                result.packagePrefix() == null ? "none" : result.packagePrefix(),
                status(result.irisApi(), result.apiFailure()),
                status(result.paintPbr(), result.paintPbrFailure()),
                status(result.surfacePbr(), result.surfacePbrFailure()),
                status(result.irisViews(), result.irisViews() ? null : result.viewFailure()),
                status(result.terrainBindings(),
                        result.terrainBindings() ? null : result.terrainFailure()));
        if (RendererCapabilitiesPresence.shaderModPresent()
                && (!result.irisApi() || !result.paintPbr() || !result.surfacePbr())) {
            CgcmOverrider.LOGGER.warn(
                    "[cgcmoverrider-debug] iris PBR degraded: api={} paintPbr={} surfacePbr={}",
                    status(result.irisApi(), result.apiFailure()),
                    status(result.paintPbr(), result.paintPbrFailure()),
                    status(result.surfacePbr(), result.surfacePbrFailure()));
        }
    }

    private static String status(boolean available, String failure) {
        return available ? "ok" : "unavailable(" + failure + ")";
    }
}
