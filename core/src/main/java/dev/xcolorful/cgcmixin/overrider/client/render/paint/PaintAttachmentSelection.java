package dev.xcolorful.cgcmixin.overrider.client.render.paint;

import org.jetbrains.annotations.Nullable;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.item.IAttachment;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.attachment.AttachmentCategory;
import dev.xcolorful.customgun.core.api.item.attachment.IAttachmentGetter;
import dev.xcolorful.customgun.core.api.item.gun.IGunGetter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * F20 已安装配件表面选择（对应上游 {@code PaintAttachmentSelection} 的降级版本）。
 * <p>
 * CGC 没有 TaCZ 的配件变体/槽位适配器组合与外部模型快照，这里只枚举已安装配件
 * （含内置配件）的附件位置，用于涂装可编辑区域查询与组合材质标识。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F20 涂装系统：CGC 基础配件位置枚举（降级：无变体/槽位适配器）"})
public final class PaintAttachmentSelection {

    private PaintAttachmentSelection() {
    }

    @NeedHumanReview
    @PureAiGenerated
    static List<ResourceLocation> installedAttachments(ItemStack gun) {
        @Nullable IGun accessor = IGunGetter.fromItemStack(gun);
        if (accessor == null) {
            return List.of();
        }
        List<ResourceLocation> result = new ArrayList<>();
        for (AttachmentCategory category : AttachmentCategory.values()) {
            if (category == AttachmentCategory.NONE) {
                continue;
            }
            ItemStack attachmentItem = accessor.getAttachment(gun, category);
            if (attachmentItem.isEmpty()) {
                attachmentItem = accessor.getBuiltinAttachment(gun, category);
            }
            if (attachmentItem.isEmpty()) {
                continue;
            }
            @Nullable IAttachment attachment = IAttachmentGetter.fromItemStack(attachmentItem);
            if (attachment == null) {
                continue;
            }
            var location = attachment.getAttachmentLocation(attachmentItem);
            if (location != null) {
                result.add(location);
            }
        }
        return result;
    }
}
