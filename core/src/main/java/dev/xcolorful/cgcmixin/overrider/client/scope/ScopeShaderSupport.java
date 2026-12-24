package dev.xcolorful.cgcmixin.overrider.client.scope;

import dev.xcolorful.cgcmixin.overrider.CgcmOverrider;
import dev.xcolorful.cgcmixin.overrider.client.compat.iris.ScopeShaderPipelines;
import dev.xcolorful.cgcmixin.overrider.client.config.ScopeShaderConfig;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;

/**
 * F23 瞄具 shader 配置消费与降级状态。
 * <p>
 * 本分支不新增 shader 资源（{@code assets/taczexpands/shaders/...}），因此没有可预加载/可切换
 * 历史的后处理程序：{@code preloadScopeShaderResources} 仅做一次降级初始化记录，
 * {@code enableScopeShaderFlickerFix} 被读取并上报给 F32，但屏幕覆盖层没有 shader 历史，
 * 该开关在当前降级实现下不产生视觉差异。
 */
@NeedHumanReview
@PureAiGenerated
public final class ScopeShaderSupport {

    private static boolean prewarmed;
    private static boolean preloadLogged;
    private static boolean lazyLogged;

    private ScopeShaderSupport() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void onWorldEnter() {
        if (prewarmed) {
            return;
        }
        ScopeShaderConfig config = ScopeShaderConfig.current();
        if (!config.prewarm) {
            return;
        }
        prewarmed = true;
        if (!preloadLogged) {
            preloadLogged = true;
            CgcmOverrider.LOGGER.info(
                    "[cgcmoverrider] Scope shader resources are unavailable (no shader assets bundled); "
                            + "preload skipped, screen overlay fallback active (flickerFix={})",
                    config.enabled);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void ensureReadyForVision() {
        if (prewarmed) {
            return;
        }
        prewarmed = true;
        ScopeShaderConfig config = ScopeShaderConfig.current();
        if (!lazyLogged) {
            lazyLogged = true;
            CgcmOverrider.LOGGER.info(
                    "[cgcmoverrider] Scope shader preload disabled; initializing screen overlay fallback lazily (flickerFix={})",
                    config.enabled);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isFlickerFixEnabled() {
        return ScopeShaderConfig.current().enabled;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean areShaderResourcesAvailable() {
        return ScopeShaderPipelines.hasShaderResources();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void reset() {
        prewarmed = false;
    }
}
