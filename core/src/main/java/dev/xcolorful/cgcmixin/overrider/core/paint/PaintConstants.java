package dev.xcolorful.cgcmixin.overrider.core.paint;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;

/**
 * F20 涂装常量（对应上游 {@code PaintConstants}）。
 * <p>
 * {@code MODULE} 对应 {@code AttachmentCategoryMixin} 追加的模块配件分类；
 * 涂装状态保存在该分类配件的自定义数据标签的 {@code Extras.Paint} 下。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F20 涂装系统：模块配件分类与 NBT 键常量"})
public final class PaintConstants {

    public static final String MODULE = "MODULE";

    private PaintConstants() {
    }
}
