package dev.xcolorful.cgcmixin.overrider.client.render.paint;

import dev.xcolorful.cgcmixin.overrider.CgcmOverrider;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;

/**
 * F20 Iris PBR 接入占位（对应上游 {@code IrisPaintPbr}，F32 后续实现）。
 * <p>
 * 按 F20 约束不新增第三方（Iris/Oculus）编译期依赖；本模组仍生成并暴露
 * {@link PaintResidentTexture#normal()} / {@link PaintResidentTexture#specular()} 与
 * 外部伴随贴图（{@code _n}/{@code _s}），供 F32 通过反射或可选依赖注册
 * {@code PBRTextureLoader<PaintResidentTexture>} 时直接借用。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F20 涂装系统：Iris PBR 仅保留接口与降级日志，实际注册由 F32 完成"})
public final class PaintIrisPbr {

    private PaintIrisPbr() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void register() {
        CgcmOverrider.LOGGER.info(
                "[cgcmoverrider-debug] paint Iris PBR loader is not registered (F32 pending); composed normal/specular maps remain available via PaintResidentTexture");
    }
}
