package dev.xcolorful.cgcmixin.overrider.core.metadata;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.extras.Extras;
import dev.xcolorful.customgun.core.api.item.IAttachment;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.attachment.AttachmentCategory;
import dev.xcolorful.customgun.core.api.item.attachment.IAttachmentGetter;
import dev.xcolorful.customgun.core.api.item.gun.IGunGetter;
import dev.xcolorful.customgun.core.api.resource.ResourceApi;
import dev.xcolorful.customgun.core.resource.data.index.GunIndex;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * F01 索引元数据（{@code misc} 等）与扩展配件分类 {@code MODULE} 的查询入口。
 */
@NeedHumanReview
@PureAiGenerated
public final class IndexMetadata {

    public static final String MODULE_CATEGORY_NAME = "module";

    private IndexMetadata() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isMiscGun(ItemStack gunItem) {
        IGun iGun = IGunGetter.fromItemStack(gunItem);
        if (iGun == null) {
            return false;
        }
        return Extras.getIndexExtras(ResourceApi.getGunIndex(iGun.getGunLocation(gunItem))).misc();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isMiscAttachment(ItemStack attachmentItem) {
        IAttachment iAttachment = IAttachmentGetter.fromItemStack(attachmentItem);
        if (iAttachment == null) {
            return false;
        }
        return Extras.getIndexExtras(ResourceApi.getAttachmentIndex(iAttachment.getAttachmentLocation(attachmentItem))).misc();
    }

    /**
     * 获取由 {@code AttachmentCategoryMixin} 注入的 {@code MODULE} 分类；Mixin 未生效时返回 null。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable AttachmentCategory getModuleCategory() {
        return AttachmentCategory.fromString(MODULE_CATEGORY_NAME);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isModuleCategory(@Nullable AttachmentCategory category) {
        AttachmentCategory module = getModuleCategory();
        return module != null && category == module;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static List<String> getGunTooltipHideFlags(ResourceLocation gunLocation) {
        GunIndex gunIndex = ResourceApi.getGunIndex(gunLocation);
        return Extras.getIndexExtras(gunIndex).tooltipHideFlags();
    }
}
