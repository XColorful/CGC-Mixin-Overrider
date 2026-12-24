package dev.xcolorful.cgcmixin.overrider.client.compat.iris;

import dev.xcolorful.cgcmixin.overrider.CgcmOverrider;
import dev.xcolorful.cgcmixin.overrider.client.compat.RendererCapabilities;
import dev.xcolorful.cgcmixin.overrider.client.compat.RendererCapabilitiesPresence;
import dev.xcolorful.cgcmixin.overrider.client.render.surface.SurfaceEngine;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;

/**
 * F32 客户端 Iris 兼容初始化：在模组构造完成后的客户端 Setup 阶段调用一次，
 * 完成能力探测、涂装/屏幕 PBR 加载器注册并安装 F21 屏幕 Iris 降级后端。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F32 Iris/光影兼容：客户端兼容初始化与能力/降级日志"})
public final class IrisClientCompat {

    private static boolean initialized;

    private IrisClientCompat() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static synchronized void init() {
        if (initialized) {
            return;
        }
        initialized = true;
        RendererCapabilities.current();
        IrisPaintPbr.register();
        IrisSurfacePbr.register();
        SurfaceEngine.installBackend(IrisSurfacePipeline.INSTANCE);
        CgcmOverrider.LOGGER.info(
                "[cgcmoverrider-debug] iris modules paintPbr={} surfacePbr={} viewPipelines={} terrainBindings={} scopeShader={} flashlightState={}",
                IrisPaintPbr.isRegistered(),
                IrisSurfacePbr.isRegistered(),
                IrisViewPipelines.isAvailable(),
                IrisTerrainBindings.isAvailable(),
                ScopeShaderPipelines.isAvailable(),
                FlashlightShaderState.isAvailable());
        if (RendererCapabilitiesPresence.shaderModPresent()) {
            CgcmOverrider.LOGGER.info(
                    "[cgcmoverrider-debug] iris degraded modules viewPipelines=({}) scopeShader=({}) flashlightState=({})",
                    IrisViewPipelines.unavailableReason(),
                    ScopeShaderPipelines.unavailableReason(),
                    FlashlightShaderState.unavailableReason());
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isInitialized() {
        return initialized;
    }
}
