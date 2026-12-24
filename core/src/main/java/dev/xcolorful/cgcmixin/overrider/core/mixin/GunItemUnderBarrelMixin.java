package dev.xcolorful.cgcmixin.overrider.core.mixin;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtrasNbt;
import dev.xcolorful.cgcmixin.overrider.core.underbarrel.GunUnderBarrelResolver;
import dev.xcolorful.cgcmixin.overrider.core.underbarrel.GunUnderBarrelState;
import dev.xcolorful.customgun.core.api.item.GunProperty;
import dev.xcolorful.customgun.core.api.item.IAttachment;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.attachment.AttachmentCategory;
import dev.xcolorful.customgun.core.api.item.attachment.IAttachmentGetter;
import dev.xcolorful.customgun.core.api.item.gun.FireModeType;
import dev.xcolorful.customgun.core.item.gun.GunItem;
import dev.xcolorful.customgun.core.util.NBTUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;

/**
 * F04 下挂枪状态路由：向 CGC {@link GunItem} 覆写 {@code GunDataAccessor} 默认方法，
 * 在 {@code UsingUnderBarrel} 生效时把枪械位置、显示位置、开火模式、热量、弹药、配件与经验
 * 全部读写路由到 {@code Extras.UnderBarrelRoot}，使 CGC 默认动作/换弹/开火/渲染流程自动使用下挂枪数据。
 * <p>
 * 未启用下挂时保持与 CGC 原实现一致（直接读写物品根标签）。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = GunItem.class, remap = false)
public abstract class GunItemUnderBarrelMixin {

    // --------IGunDataAccess--------

    public @Nullable String getManagerGroupTag(ItemStack gunItem) {
        return GunUnderBarrelState.getString(gunItem, GunProperty.MANAGER_GROUP.getTagName(), null);
    }

    public void setManagerGroupTag(ItemStack gunItem, @Nullable String managerGroupTag) {
        GunUnderBarrelState.setString(gunItem, GunProperty.MANAGER_GROUP.getTagName(), managerGroupTag);
    }

    public @NotNull ResourceLocation getGunLocation(ItemStack gunItem) {
        return GunUnderBarrelResolver.getActiveGunLocation(gunItem);
    }

    public void setGunLocation(ItemStack gunItem, ResourceLocation gunLocation) {
        NBTUtils.setResourceLocation(gunItem, GunProperty.GUN_LOCATION.getTagName(), gunLocation);
    }

    public @NotNull ResourceLocation getGunDisplayLocation(ItemStack gunItem) {
        return GunUnderBarrelResolver.getDisplayLocation(gunItem);
    }

    public void setGunDisplayLocation(ItemStack gunItem, ResourceLocation gunDisplayLocation) {
        NBTUtils.setResourceLocation(gunItem, GunProperty.GUN_DISPLAY_LOCATION.getTagName(), gunDisplayLocation);
    }

    // --------IGunStateAccess--------

    public @NotNull FireModeType getFireModeType(ItemStack gunItem) {
        if (gunItem.isEmpty()) {
            return FireModeType.DEFAULT;
        }
        FireModeType fireModeType = FireModeType.fromString(
                GunUnderBarrelState.getString(gunItem, GunProperty.FIRE_MODE_TYPE.getTagName(), null));
        return fireModeType != null ? fireModeType : FireModeType.DEFAULT;
    }

    public void setFireModeType(ItemStack gunItem, FireModeType fireModeType) {
        if (gunItem.isEmpty()) {
            return;
        }
        GunUnderBarrelState.setString(gunItem, GunProperty.FIRE_MODE_TYPE.getTagName(), fireModeType.getTagName());
    }

    public boolean hasHeat(ItemStack gunItem) {
        return GunUnderBarrelState.hasKey(gunItem, GunProperty.HEAT.getTagName());
    }

    public float getHeatCount(ItemStack gunItem) {
        return GunUnderBarrelState.getFloat(gunItem, GunProperty.HEAT.getTagName(), 0.0f);
    }

    public void setHeatCount(ItemStack gunItem, float amount) {
        GunUnderBarrelState.setFloat(gunItem, GunProperty.HEAT.getTagName(), amount);
    }

    public boolean hasOverheatLock(ItemStack gunItem) {
        return GunUnderBarrelState.getBoolean(gunItem, GunProperty.OVERHEAT_LOCK.getTagName(), false);
    }

    public void setOverheatLock(ItemStack gunItem, boolean locked) {
        GunUnderBarrelState.setBoolean(gunItem, GunProperty.OVERHEAT_LOCK.getTagName(), locked);
    }

    public boolean hasAttachmentLock(ItemStack gunItem) {
        return GunUnderBarrelState.getBoolean(gunItem, GunProperty.ATTACHMENT_LOCK.getTagName(), false);
    }

    public void setAttachmentLock(ItemStack gunItem, boolean value) {
        GunUnderBarrelState.setBoolean(gunItem, GunProperty.ATTACHMENT_LOCK.getTagName(), value);
    }

    public boolean hasLaserColor(ItemStack gunItem) {
        return GunUnderBarrelState.hasKey(gunItem, GunProperty.LASER_COLOR.getTagName());
    }

    public int getLaserColorInt(ItemStack gunItem) {
        return GunUnderBarrelState.getInt(gunItem, GunProperty.LASER_COLOR.getTagName(), 0);
    }

    public void setLaserColorInt(ItemStack gunItem, int colorInt) {
        GunUnderBarrelState.setInt(gunItem, GunProperty.LASER_COLOR.getTagName(), colorInt);
    }

    public boolean hasTooltipMask(ItemStack gunItem) {
        return GunUnderBarrelState.hasKey(gunItem, GunProperty.TOOLTIP_MASK.getTagName());
    }

    public int getTooltipMask(ItemStack gunItem) {
        return GunUnderBarrelState.getInt(gunItem, GunProperty.TOOLTIP_MASK.getTagName(), 0);
    }

    public void setTooltipMask(ItemStack gunItem, int tooltipMask) {
        GunUnderBarrelState.setInt(gunItem, GunProperty.TOOLTIP_MASK.getTagName(), tooltipMask);
    }

    // --------IGunAmmoDataAccess--------

    public boolean useDummyAmmo(ItemStack gunItem) {
        return GunUnderBarrelState.hasKey(gunItem, GunProperty.DUMMY_AMMO.getTagName());
    }

    public int getDummyAmmoCount(ItemStack gunItem) {
        return Math.max(0, GunUnderBarrelState.getInt(gunItem, GunProperty.DUMMY_AMMO.getTagName(), 0));
    }

    public void setDummyAmmoCount(ItemStack gunItem, int amount) {
        int clamped = this.hasDummyAmmoLimit(gunItem)
                ? Math.max(0, Math.min(amount, this.getDummyAmmoLimit(gunItem)))
                : Math.max(0, amount);
        GunUnderBarrelState.setInt(gunItem, GunProperty.DUMMY_AMMO.getTagName(), clamped);
    }

    public boolean hasDummyAmmoLimit(ItemStack gunItem) {
        return GunUnderBarrelState.hasKey(gunItem, GunProperty.DUMMY_AMMO_LIMIT.getTagName());
    }

    public int getDummyAmmoLimit(ItemStack gunItem) {
        return Math.max(0, GunUnderBarrelState.getInt(gunItem, GunProperty.DUMMY_AMMO_LIMIT.getTagName(), 0));
    }

    public void setDummyAmmoLimit(ItemStack gunItem, int max) {
        GunUnderBarrelState.setInt(gunItem, GunProperty.DUMMY_AMMO_LIMIT.getTagName(), max);
    }

    public int getMagAmmoCount(ItemStack gunItem) {
        return Math.max(0, GunUnderBarrelState.getInt(gunItem, GunProperty.MAG_AMMO.getTagName(), 0));
    }

    public void setMagAmmoCount(ItemStack gunItem, int count) {
        GunUnderBarrelState.setInt(gunItem, GunProperty.MAG_AMMO.getTagName(), count);
    }

    public int consumeMagAmmoOnce(ItemStack gunItem) {
        int current = this.getMagAmmoCount(gunItem);
        if (current <= 0) {
            return 0;
        }
        this.setMagAmmoCount(gunItem, current - 1);
        return 1;
    }

    public int getBarrelAmmoCount(ItemStack gunItem) {
        return Math.max(0, GunUnderBarrelState.getInt(gunItem, GunProperty.BARREL_AMMO.getTagName(), 0));
    }

    public void setBarrelAmmoCount(ItemStack gunItem, int amount) {
        GunUnderBarrelState.setInt(gunItem, GunProperty.BARREL_AMMO.getTagName(), amount);
    }

    // --------IGunAttachmentDataAccess--------

    public @Nullable CompoundTag getAttachmentCustomDataTag(ItemStack gunItem, AttachmentCategory attachmentCategory) {
        if (!((IGun) (Object) this).isAttachmentEnabled(gunItem, attachmentCategory)) {
            return null;
        }
        if (GunUnderBarrelResolver.isUsingUnderBarrel(gunItem)) {
            CompoundTag root = GunExtrasNbt.getUnderBarrelRootTag(gunItem);
            return NBTUtils.getCompoundTag(root, attachmentCategory.getTagName());
        }
        CompoundTag customData = NBTUtils.getCustomData(gunItem);
        if (customData == null) {
            return null;
        }
        return NBTUtils.getCompoundTag(customData, attachmentCategory.getTagName());
    }

    public void setAttachmentCustomDataTag(ItemStack gunItem, AttachmentCategory attachmentCategory,
                                           @Nullable CompoundTag attachmentCustomDataTag) {
        if (GunUnderBarrelResolver.isUsingUnderBarrel(gunItem)) {
            if (attachmentCustomDataTag == null && GunExtrasNbt.getUnderBarrelRootTag(gunItem) == null) {
                return;
            }
            CompoundTag root = attachmentCustomDataTag == null
                    ? GunExtrasNbt.getUnderBarrelRootTag(gunItem)
                    : GunExtrasNbt.getOrCreateUnderBarrelRootTag(gunItem);
            NBTUtils.setCompoundTag(root, attachmentCategory.getTagName(), attachmentCustomDataTag);
            return;
        }
        CompoundTag customData = NBTUtils.getCustomData(gunItem);
        if (customData == null && attachmentCustomDataTag == null) {
            return;
        }
        CompoundTag customDataTag = customData != null ? NBTUtils.getCustomDataTag(customData) : new CompoundTag();
        NBTUtils.setCompoundTag(customDataTag, attachmentCategory.getTagName(), attachmentCustomDataTag);
        NBTUtils.setCustomDataTag(gunItem, customDataTag);
    }

    public boolean installAttachment(ItemStack gunItem, ItemStack attachmentItem) {
        @Nullable IAttachment iAttachment = IAttachmentGetter.fromItemStack(attachmentItem);
        if (iAttachment == null) {
            return false;
        }
        IGun iGun = (IGun) (Object) this;
        if (!iGun.canInstallAttachment(gunItem, attachmentItem)) {
            return false;
        }
        CompoundTag customData = NBTUtils.getCustomData(attachmentItem);
        if (customData == null) {
            return false;
        }
        CompoundTag attachmentCustomDataTag = NBTUtils.getCustomDataTag(customData);
        AttachmentCategory category = iAttachment.getAttachmentCategory(attachmentItem);
        if (GunUnderBarrelResolver.isUsingUnderBarrel(gunItem)) {
            NBTUtils.setCompoundTag(GunExtrasNbt.getOrCreateUnderBarrelRootTag(gunItem),
                    category.getTagName(), attachmentCustomDataTag);
        } else {
            NBTUtils.setCompoundTag(gunItem, category.getTagName(), attachmentCustomDataTag);
        }
        return true;
    }

    public void removeAttachment(ItemStack gunItem, AttachmentCategory attachmentCategory) {
        if (GunUnderBarrelResolver.isUsingUnderBarrel(gunItem)) {
            CompoundTag root = GunExtrasNbt.getUnderBarrelRootTag(gunItem);
            if (root != null) {
                NBTUtils.removeKey(root, attachmentCategory.getTagName());
            }
        } else {
            NBTUtils.removeKey(gunItem, attachmentCategory.getTagName());
        }
    }

    // --------IGunExpAccess--------

    public int getGunExp(ItemStack gunItem) {
        return Math.max(0, GunUnderBarrelState.getInt(gunItem, GunProperty.GUN_EXP.getTagName(), 0));
    }

    public void setGunExp(ItemStack gunItem, int exp) {
        GunUnderBarrelState.setInt(gunItem, GunProperty.GUN_EXP.getTagName(), exp);
    }
}
