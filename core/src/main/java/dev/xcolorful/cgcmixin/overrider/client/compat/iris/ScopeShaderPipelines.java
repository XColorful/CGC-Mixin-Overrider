package dev.xcolorful.cgcmixin.overrider.client.compat.iris;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;

/**
 * F32 瞄具后处理 shader 管线能力查询（对应上游 {@code ScopeShaderPipelines}）。
 * <p>
 * 上游为瞄具热成像/夜视维护独立 Iris 世界管线历史并预热 chunk 程序；本模组受禁止新增
 * shader/后处理资源约束，F23 使用屏幕中心半透明染色覆盖层近似（{@code ScopeShaderSupport}），
 * 不存在可切换的瞄具管线。这里只保留能力查询与降级原因，不注册空管线、不伪造效果。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F32 Iris/光影兼容：瞄具 shader 管线能力与降级说明（非实现占位）"})
public final class ScopeShaderPipelines {

    private ScopeShaderPipelines() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean hasShaderResources() {
        return false;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isAvailable() {
        return false;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isLightweightScope() {
        return false;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static String unavailableReason() {
        return "Scope post-process shader pipelines are unavailable: no scope shader/post-process assets are bundled "
                + "(F32 constraint); F23 uses the HUD tint overlay instead; "
                + IrisViewPipelines.unavailableReason();
    }
}
