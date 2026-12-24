package dev.xcolorful.cgcmixin.overrider.forge.mixin;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.metadata.IndexMetadata;
import dev.xcolorful.customgun.core.api.item.attachment.AttachmentCategory;
import dev.xcolorful.customgun.core.api.minecraft.tab.AttachmentTab;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/**
 * 从 CGC 配件分类创造页中过滤索引元数据 {@code misc: true} 的配件（改为仅在 Overrider 杂项页显示，对应上游
 * {@code MixinAttachmentItem#rewriteFillCondition}）。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = AttachmentTab.class, remap = false)
public abstract class AttachmentTabMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "buildAttachmentItems", at = @At("RETURN"), remap = false)
    private static void cgcmoverrider$filterMisc(AttachmentCategory attachmentCategory,
                                                 CallbackInfoReturnable<List<ItemStack>> cir) {
        List<ItemStack> items = cir.getReturnValue();
        if (items != null) {
            items.removeIf(IndexMetadata::isMiscAttachment);
        }
    }
}
