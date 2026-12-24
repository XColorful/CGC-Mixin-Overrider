package dev.xcolorful.cgcmixin.overrider.client.compat.iris;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;

/**
 * F32 手电筒深度视图 Iris 着色器状态能力查询（对应上游 {@code FlashlightShaderState}）。
 * <p>
 * 上游在绘制手电筒深度 FBO 时借用 Iris 的 gbuffer 模型视图/投影矩阵并暂停帧时钟，
 * 以复用光影包的世界着色器；Overrider 1.20.1 的 F22 没有深度 FBO 与后处理 shader
 * （仅以加色几何近似灯头/光锥，并在 Iris 阴影阶段跳过），因此无需捕获/恢复 Iris 状态。
 * 保留能力查询与降级原因供后续实现深度视图时接入。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F32 Iris/光影兼容：手电筒 Iris 状态捕获能力与降级说明（非实现占位）"})
public final class FlashlightShaderState {

    private FlashlightShaderState() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isAvailable() {
        return false;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static String unavailableReason() {
        return "Flashlight depth-view Iris state capture is unavailable: F22 has no depth FBO/post-process view "
                + "in Overrider 1.20.1 (no shader assets); " + IrisViewPipelines.unavailableReason();
    }
}
