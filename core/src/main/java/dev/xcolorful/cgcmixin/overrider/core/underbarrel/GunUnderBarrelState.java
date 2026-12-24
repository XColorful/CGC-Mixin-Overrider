package dev.xcolorful.cgcmixin.overrider.core.underbarrel;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtrasNbt;
import dev.xcolorful.cgcmixin.overrider.core.extras.UnderBarrel;
import dev.xcolorful.customgun.core.api.item.GunProperty;
import dev.xcolorful.customgun.core.api.item.gun.FireModeType;
import dev.xcolorful.customgun.core.api.resource.ResourceApi;
import dev.xcolorful.customgun.core.resource.data.data.GunData;
import dev.xcolorful.customgun.core.resource.instance.data.GunIndexInstance;
import dev.xcolorful.customgun.core.util.NBTUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * F04 下挂枪独立状态 NBT 读写：启用下挂时读写 {@code Extras.UnderBarrelRoot}，
 * 未启用时读写枪械物品根标签（与 CGC 原版位置一致）。
 */
@NeedHumanReview
@PureAiGenerated
public final class GunUnderBarrelState {

    private GunUnderBarrelState() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable CompoundTag getStateRoot(ItemStack gunItem, boolean create) {
        if (GunUnderBarrelResolver.isUsingUnderBarrel(gunItem)) {
            return create ? GunExtrasNbt.getOrCreateUnderBarrelRootTag(gunItem)
                    : GunExtrasNbt.getUnderBarrelRootTag(gunItem);
        }
        return create ? gunItem.getOrCreateTag() : gunItem.getTag();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable String getString(ItemStack gunItem, String key, @Nullable String defaultValue) {
        CompoundTag root = getStateRoot(gunItem, false);
        if (root == null || !root.contains(key)) {
            return defaultValue;
        }
        return root.getString(key);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setString(ItemStack gunItem, String key, @Nullable String value) {
        CompoundTag root = getStateRoot(gunItem, true);
        NBTUtils.setString(root, key, value);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static int getInt(ItemStack gunItem, String key, int defaultValue) {
        CompoundTag root = getStateRoot(gunItem, false);
        if (root == null || !root.contains(key)) {
            return defaultValue;
        }
        return root.getInt(key);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setInt(ItemStack gunItem, String key, int value) {
        NBTUtils.setInt(getStateRoot(gunItem, true), key, value);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static float getFloat(ItemStack gunItem, String key, float defaultValue) {
        CompoundTag root = getStateRoot(gunItem, false);
        if (root == null || !root.contains(key)) {
            return defaultValue;
        }
        return root.getFloat(key);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setFloat(ItemStack gunItem, String key, float value) {
        NBTUtils.setFloat(getStateRoot(gunItem, true), key, value);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean getBoolean(ItemStack gunItem, String key, boolean defaultValue) {
        CompoundTag root = getStateRoot(gunItem, false);
        if (root == null || !root.contains(key)) {
            return defaultValue;
        }
        return root.getBoolean(key);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setBoolean(ItemStack gunItem, String key, boolean value) {
        NBTUtils.setBoolean(getStateRoot(gunItem, true), key, value);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean hasKey(ItemStack gunItem, String key) {
        CompoundTag root = getStateRoot(gunItem, false);
        return root != null && root.contains(key);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void removeKey(ItemStack gunItem, String key) {
        CompoundTag root = getStateRoot(gunItem, false);
        if (root != null) {
            NBTUtils.removeKey(root, key);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable CompoundTag getCompoundTag(ItemStack gunItem, String key) {
        CompoundTag root = getStateRoot(gunItem, false);
        return NBTUtils.getCompoundTag(root, key);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setCompoundTag(ItemStack gunItem, String key, @Nullable CompoundTag value) {
        NBTUtils.setCompoundTag(getStateRoot(gunItem, true), key, value);
    }

    /**
     * 首次启用下挂时初始化独立开火模式：保留有效旧值，否则使用下挂枪默认/首个可用模式。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void ensureInitialized(ItemStack gunItem, UnderBarrel underBarrel) {
        CompoundTag root = GunExtrasNbt.getOrCreateUnderBarrelRootTag(gunItem);
        GunIndexInstance gunIndexInstance = ResourceApi.getGunIndexInstance(underBarrel.gunLocation());
        if (gunIndexInstance == null) {
            return;
        }
        GunData underBarrelData = gunIndexInstance.getGunData();
        String key = GunProperty.FIRE_MODE_TYPE.getTagName();
        FireModeType current = FireModeType.fromString(NBTUtils.getString(root, key));
        List<FireModeType> fireModeTypes = underBarrelData.getFireModeTypes();
        if (current != null && (fireModeTypes == null || fireModeTypes.isEmpty() || fireModeTypes.contains(current))) {
            return;
        }
        FireModeType defaultType = underBarrelData.getDefaultFireModeType();
        if (defaultType == null || (fireModeTypes != null && !fireModeTypes.isEmpty() && !fireModeTypes.contains(defaultType))) {
            defaultType = fireModeTypes != null && !fireModeTypes.isEmpty() ? fireModeTypes.get(0) : FireModeType.DEFAULT;
        }
        NBTUtils.setString(root, key, defaultType.getTagName());
    }
}
