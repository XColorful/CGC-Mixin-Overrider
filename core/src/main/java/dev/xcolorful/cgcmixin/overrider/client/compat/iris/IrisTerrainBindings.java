package dev.xcolorful.cgcmixin.overrider.client.compat.iris;

import dev.xcolorful.cgcmixin.overrider.client.compat.RendererCapabilities;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;

/**
 * F32 Iris 扩展地形顶点格式/着色器绑定能力查询（对应上游 {@code IrisTerrainBindings}）。
 * <p>
 * 上游在离屏相机/热成像 pass 中临时切换 Embeddium/Sodium 地形的扩展顶点绑定与
 * 基础 chunk 程序缓存；Overrider 1.20.1 在光影包启用时禁用屏幕相机离屏世界渲染，
 * 也没有热成像世界 pass，因此不需要、也未实现地形程序重绑定。
 * 保留能力查询与契约原因供后续接入时复用。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F32 Iris/光影兼容：Iris 地形绑定能力与降级原因（非实现占位）"})
public final class IrisTerrainBindings {

    private IrisTerrainBindings() {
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
        if (capabilities.terrainFailure() != null) {
            return capabilities.terrainFailure();
        }
        return "Iris terrain program rebinding is not implemented in Overrider 1.20.1";
    }
}
