package dev.xcolorful.cgcmixin.overrider.forgeclient.mixin;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.metadata.IndexMetadata;
import dev.xcolorful.customgun.client.gui.screen.GunRefitScreen;
import dev.xcolorful.customgun.core.api.item.attachment.AttachmentCategory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 修正追加在 {@code NONE} 之后的 {@code MODULE} 分类在改装界面可选配件列表中的横向对齐：
 * 按钮绘制循环跳过 {@code NONE} 不递增 x，因此 {@code MODULE} 实际位于第 {@code NONE.ordinal()} 栏，
 * 而不是其自身 ordinal 栏。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = GunRefitScreen.class, remap = false)
public abstract class GunRefitScreenMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Redirect(method = "_addInventoryAttachmentButtons",
            at = @At(value = "INVOKE",
                    target = "Ldev/xcolorful/customgun/core/api/item/attachment/AttachmentCategory;ordinal()I"),
            remap = false)
    private int cgcmoverrider$moduleColumn(AttachmentCategory category) {
        if (IndexMetadata.isModuleCategory(category)) {
            return AttachmentCategory.NONE.ordinal();
        }
        return category.ordinal();
    }
}
