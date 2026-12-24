package dev.xcolorful.cgcmixin.overrider.client.compat.iris;

import dev.xcolorful.cgcmixin.overrider.client.compat.RendererCapabilities;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;

/**
 * F32 Iris 辅助世界管线适配能力查询（对应上游 {@code IrisViewPipelines}）。
 * <p>
 * 上游通过 Oculus 内部 {@code PipelineManager} 为瞄具热成像/手电筒深度视图/屏幕相机
 * 创建并切换独立 {@code WorldRenderingPipeline}，并暂停帧计数/计时 uniforms。
 * Overrider 1.20.1 的 F21/F22/F23 均未引入需要切换世界管线与 shader 资源的深度/后处理 pass：
 * 屏幕相机在光影包启用时降级，手电筒为加色几何近似，瞄具为 HUD 染色覆盖层。
 * 因此这里只保留能力查询与明确的降级原因，不伪造管线创建实现；
 * 后续若允许新增 shader 资源并接入 Iris 管线切换，应在此实现并替换调用方降级分支。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F32 Iris/光影兼容：Iris 辅助世界管线能力与降级原因（非实现占位）"})
public final class IrisViewPipelines {

    private IrisViewPipelines() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isAvailable() {
        return false;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static String unavailableReason() {
        RendererCapabilities.Result capabilities = RendererCapabilities.current();
        if (capabilities.packagePrefix() == null) {
            return capabilities.apiFailure();
        }
        if (capabilities.viewFailure() != null) {
            return capabilities.viewFailure();
        }
        return "Iris auxiliary view pipeline switching is not implemented in Overrider 1.20.1";
    }
}
