package dev.xcolorful.cgcmixin.overrider.core.flashlight;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.extras.AttachmentExtraHolder;
import dev.xcolorful.cgcmixin.overrider.core.extras.ExtrasLookup;
import dev.xcolorful.cgcmixin.overrider.core.extras.Flashlight;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtrasNbt;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.attachment.AttachmentCategory;
import dev.xcolorful.customgun.core.api.item.gun.IGunGetter;
import dev.xcolorful.customgun.core.api.resource.ResourceTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * F22 手电筒解析：按配件分类顺序读取已安装/内置配件的 {@code extras.flashlight}，
 * 返回首个 {@code enable=true} 的配置（对应上游 {@code IAccessorAttachmentData.getFlashlight}）。
 */
@NeedHumanReview
@PureAiGenerated
public final class FlashlightResolver {

    private FlashlightResolver() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable ResourceLocation getFlashlightLocation(ItemStack gunItem) {
        IGun iGun = IGunGetter.fromItemStack(gunItem);
        if (iGun == null) {
            return null;
        }
        for (AttachmentCategory category : AttachmentCategory.values()) {
            if (category == AttachmentCategory.NONE) {
                continue;
            }
            ResourceLocation attachmentLocation = iGun.getAttachmentLocation(gunItem, category);
            if (attachmentLocation.equals(ResourceTag.NULL_LOCATION)) {
                attachmentLocation = iGun.getBuiltinAttachmentLocation(gunItem, category);
            }
            if (attachmentLocation.equals(ResourceTag.NULL_LOCATION)) {
                continue;
            }
            AttachmentExtraHolder extras = ExtrasLookup.getAttachmentExtras(attachmentLocation);
            if (extras.flashlight().enable()) {
                return attachmentLocation;
            }
        }
        return null;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable Flashlight getFlashlight(ItemStack gunItem) {
        ResourceLocation location = getFlashlightLocation(gunItem);
        if (location == null) {
            return null;
        }
        AttachmentExtraHolder extras = ExtrasLookup.getAttachmentExtras(location);
        return extras.flashlight().enable() ? extras.flashlight() : null;
    }

    /**
     * 当前主手枪械是否处于可渲染手电筒状态（NBT 开关开启且存在启用 flashlight 的配件）。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static boolean isActive(ItemStack gunItem) {
        return GunExtrasNbt.getFlashlight(gunItem) && getFlashlight(gunItem) != null;
    }
}
