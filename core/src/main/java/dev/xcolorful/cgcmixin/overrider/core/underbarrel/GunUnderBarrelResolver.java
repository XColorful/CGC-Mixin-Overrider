package dev.xcolorful.cgcmixin.overrider.core.underbarrel;

import dev.xcolorful.cgcmixin.overrider.client.underbarrel.GunUnderBarrelClientBridge;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.extras.Extras;
import dev.xcolorful.cgcmixin.overrider.core.extras.ExtrasLookup;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtraHolder;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtrasNbt;
import dev.xcolorful.cgcmixin.overrider.core.extras.UnderBarrel;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.core.api.item.GunProperty;
import dev.xcolorful.customgun.core.api.item.attachment.AttachmentCategory;
import dev.xcolorful.customgun.core.api.item.attachment.AttachmentNBTAccessor;
import dev.xcolorful.customgun.core.api.resource.ResourceApi;
import dev.xcolorful.customgun.core.api.resource.ResourceTag;
import dev.xcolorful.customgun.core.resource.data.data.GunData;
import dev.xcolorful.customgun.core.resource.instance.data.AttachmentIndexInstance;
import dev.xcolorful.customgun.core.resource.instance.data.GunIndexInstance;
import dev.xcolorful.customgun.core.util.NBTUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * F04 下挂枪解析：按“握把已安装配件 -> 握把内置配件 -> 枪械自身”的顺序读取
 * {@code extras.under_barrel}，并在启用状态下把当前枪械位置/显示位置切换到下挂枪。
 * <p>
 * 下挂枪状态保存在 {@code Extras.UnderBarrelRoot}，主枪状态保持在物品根标签原处，
 * 两者通过 {@code Extras.UsingUnderBarrel} 切换。
 */
@NeedHumanReview
@PureAiGenerated
public final class GunUnderBarrelResolver {

    private GunUnderBarrelResolver() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static ResourceLocation getBaseGunLocation(ItemStack gunItem) {
        ResourceLocation location = NBTUtils.getResourceLocation(gunItem, GunProperty.GUN_LOCATION.getTagName());
        return location == null ? ResourceTag.NULL_LOCATION : location;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable GunData getBaseGunData(ItemStack gunItem) {
        GunIndexInstance gunIndexInstance = ResourceApi.getGunIndexInstance(getBaseGunLocation(gunItem));
        return gunIndexInstance == null ? null : gunIndexInstance.getGunData();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable UnderBarrel getUnderBarrel(ItemStack gunItem) {
        ResourceLocation installedGrip = getRawAttachmentLocation(gunItem, AttachmentCategory.GRIP);
        UnderBarrel fromInstalledGrip = getAttachmentUnderBarrel(installedGrip);
        if (fromInstalledGrip != null) {
            return fromInstalledGrip;
        }
        GunData baseGunData = getBaseGunData(gunItem);
        if (baseGunData != null) {
            ResourceLocation builtinGrip = baseGunData.getBuiltinAttachments().get(AttachmentCategory.GRIP);
            UnderBarrel fromBuiltinGrip = getAttachmentUnderBarrel(builtinGrip);
            if (fromBuiltinGrip != null) {
                return fromBuiltinGrip;
            }
            GunExtraHolder gunExtras = Extras.getGunExtras(baseGunData);
            if (gunExtras.underBarrel() != null) {
                return gunExtras.underBarrel();
            }
        }
        return ExtrasLookup.getGunExtras(getBaseGunLocation(gunItem)).underBarrel();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable UnderBarrel getValidUnderBarrel(ItemStack gunItem) {
        UnderBarrel underBarrel = getUnderBarrel(gunItem);
        if (underBarrel == null || underBarrel.gunId() == null) {
            return null;
        }
        if (ResourceApi.getGunIndexInstance(underBarrel.gunId()) == null) {
            return null;
        }
        return underBarrel;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isUsingUnderBarrel(ItemStack gunItem) {
        return GunExtrasNbt.getUsingUnderBarrel(gunItem) && getValidUnderBarrel(gunItem) != null;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static ResourceLocation getActiveGunLocation(ItemStack gunItem) {
        if (isUsingUnderBarrel(gunItem)) {
            UnderBarrel underBarrel = getValidUnderBarrel(gunItem);
            if (underBarrel != null && underBarrel.gunId() != null) {
                return underBarrel.gunId();
            }
        }
        return getBaseGunLocation(gunItem);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable GunData getActiveGunData(ItemStack gunItem) {
        GunIndexInstance gunIndexInstance = ResourceApi.getGunIndexInstance(getActiveGunLocation(gunItem));
        return gunIndexInstance == null ? null : gunIndexInstance.getGunData();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static ResourceLocation getOriginalDisplayLocation(ItemStack gunItem) {
        ResourceLocation displayLocation = NBTUtils.getResourceLocation(gunItem, GunProperty.GUN_DISPLAY_LOCATION.getTagName());
        if (displayLocation != null) {
            return displayLocation;
        }
        GunIndexInstance baseGunIndex = ResourceApi.getGunIndexInstance(getBaseGunLocation(gunItem));
        if (baseGunIndex == null) {
            return ResourceTag.NULL_LOCATION;
        }
        ResourceLocation indexDisplay = baseGunIndex.getPojo().getDisplayIndexLocation();
        return indexDisplay == null ? ResourceTag.NULL_LOCATION : indexDisplay;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static ResourceLocation getDisplayLocation(ItemStack gunItem) {
        ResourceLocation original = getOriginalDisplayLocation(gunItem);
        if (!isUsingUnderBarrel(gunItem)) {
            return original;
        }
        UnderBarrel underBarrel = getValidUnderBarrel(gunItem);
        if (underBarrel == null) {
            return original;
        }
        ResourceLocation candidate = underBarrel.getDisplayId(original);
        if (candidate == null) {
            return original;
        }
        if (CustomGun.getSideExecutor().getLogicalSide().isClient()
                && !GunUnderBarrelClientBridge.exists(candidate)) {
            return original;
        }
        return candidate;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static ResourceLocation getRawAttachmentLocation(ItemStack gunItem, AttachmentCategory category) {
        CompoundTag attachmentTag = NBTUtils.getCompoundTag(gunItem, category.getTagName());
        if (attachmentTag == null) {
            return ResourceTag.NULL_LOCATION;
        }
        ResourceLocation location = AttachmentNBTAccessor.INSTANCE.getAttachmentLocation(attachmentTag);
        return location == null ? ResourceTag.NULL_LOCATION : location;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static @Nullable UnderBarrel getAttachmentUnderBarrel(@Nullable ResourceLocation attachmentLocation) {
        if (attachmentLocation == null || attachmentLocation.equals(ResourceTag.NULL_LOCATION)) {
            return null;
        }
        AttachmentIndexInstance attachmentIndexInstance = ResourceApi.getAttachmentIndexInstance(attachmentLocation);
        if (attachmentIndexInstance == null) {
            return null;
        }
        return Extras.getAttachmentExtras(attachmentIndexInstance.getAttachmentData()).underBarrel();
    }
}
