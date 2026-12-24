package dev.xcolorful.cgcmixin.overrider.forgeclient.mixin;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.metadata.IndexMetadata;
import dev.xcolorful.customgun.client.api.minecraft.texture.CustomTexture;
import dev.xcolorful.customgun.client.gui.screen.refit.AttachmentCategorySlot;
import dev.xcolorful.customgun.core.api.item.attachment.AttachmentCategory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * CGC 配件分类槽位贴图只有 7 栏（0–6），为追加的 {@code MODULE} 分类复用 {@code NONE}（未知配件）贴图，
 * 避免 ordinal 7 越界采样。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = AttachmentCategorySlot.class, remap = false)
public abstract class AttachmentCategorySlotMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "getSlotTextureXOffset", at = @At("HEAD"), cancellable = true, remap = false)
    private static void cgcmoverrider$moduleSlotOffset(AttachmentCategory attachmentCategory,
                                                       CallbackInfoReturnable<Integer> cir) {
        if (IndexMetadata.isModuleCategory(attachmentCategory)) {
            cir.setReturnValue(CustomTexture.ATTACHMENT_CATEGORIES.getHeight() * AttachmentCategory.NONE.ordinal());
        }
    }
}
