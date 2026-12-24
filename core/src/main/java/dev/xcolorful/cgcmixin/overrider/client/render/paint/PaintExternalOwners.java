package dev.xcolorful.cgcmixin.overrider.client.render.paint;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;

import java.util.Set;

/**
 * F20 外部渲染持有者适配（对应上游 {@code PaintExternalOwners}）。
 * <p>
 * CGC 在 1.20.1 上没有 TaCZ 的 {@code DisplayGunSlot}/{@code WorldMeshGroup} 外部展示
 * 快照缓存；涂装贴图以独立 {@code RenderType} 进入静态烘焙缓存，新贴图天然产生新缓存键，
 * 因此这里只保留生命周期钩子以匹配上游调用点。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F20 涂装系统：CGC 无外部展示网格持有者，保留输入就绪/清理降级钩子"})
final class PaintExternalOwners {

    private PaintExternalOwners() {
    }

    @NeedHumanReview
    @PureAiGenerated
    static void inputsReady(Set<PaintResources.Surface> surfaces) {
        // CGC 没有外部网格快照；表面完成 CPU 准备后由渲染侧按新 RenderType 自动重建烘焙。
    }

    @NeedHumanReview
    @PureAiGenerated
    static void clear() {
        // CGC 没有外部材质缓存需要清理；静态烘焙键包含贴图 ResourceLocation。
    }
}
