package dev.xcolorful.cgcmixin.overrider.client.compat.iris;

import dev.xcolorful.cgcmixin.overrider.client.compat.RendererCapabilities;
import dev.xcolorful.cgcmixin.overrider.client.render.surface.SurfaceBackend;
import dev.xcolorful.cgcmixin.overrider.client.render.surface.SurfaceDefinition;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;

/**
 * F32/F21 屏幕画面 Iris 后端（对应上游 {@code IrisSurfacePipeline}）。
 * <p>
 * 上游为每个屏幕 Feed 创建独立 Iris 世界管线并在离屏 pass 中切换；在 1.20.1 当前约束下
 * 本模组未新增深度/后处理 shader 资源，也没有可稳定切换的辅助世界管线适配器，因此：
 * <ul>
 *     <li>未启用光影包时沿用 F21 原版离屏 {@code LevelRenderer.renderLevel} 路径（{@link #usesShaders} 返回 false）；</li>
 *     <li>启用光影包时通过 {@link #cameraUnavailableReason()} 报告不可用原因，由 F21 降级为纯色/HUD 回退；</li>
 *     <li>屏幕面材质本身在光影下改用普通纹理，PBR 自发光由 {@link IrisSurfacePbr} 注册的加载器提供。</li>
 * </ul>
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F32 Iris/光影兼容：屏幕画面 Iris 后端降级与相机可用性判定"})
public final class IrisSurfacePipeline implements SurfaceBackend {

    public static final IrisSurfacePipeline INSTANCE = new IrisSurfacePipeline();

    private IrisSurfacePipeline() {
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public boolean usesShaders(SurfaceDefinition.Camera camera) {
        // 没有可用的 Iris 屏幕相机管线：光影包启用时整个相机画面不可用，关闭时走原版离屏渲染。
        return false;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public String cameraUnavailableReason() {
        if (!IrisCompat.isShaderPackInUse()) {
            return null;
        }
        return unavailableReason();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static String unavailableReason() {
        RendererCapabilities.Result capabilities = RendererCapabilities.current();
        String failure = capabilities.cameraFailure();
        if (failure == null) {
            failure = IrisViewPipelines.unavailableReason();
        }
        if (failure == null || failure.isBlank()) {
            return "Iris shader pack surface camera views are unavailable (F32 degraded); using solid-color/HUD fallback";
        }
        return "Iris shader pack surface camera views are unavailable (F32 degraded): "
                + failure + "; using solid-color/HUD fallback";
    }
}
