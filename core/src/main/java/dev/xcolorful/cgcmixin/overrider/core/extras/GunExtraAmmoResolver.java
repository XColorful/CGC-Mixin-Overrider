package dev.xcolorful.cgcmixin.overrider.core.extras;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.underbarrel.GunUnderBarrelResolver;
import dev.xcolorful.customgun.core.api.item.IAmmo;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.ammo.IAmmoGetter;
import dev.xcolorful.customgun.core.api.item.attachment.AttachmentCategory;
import dev.xcolorful.customgun.core.api.item.attachment.MagazineCategory;
import dev.xcolorful.customgun.core.api.item.gun.IGunGetter;
import dev.xcolorful.customgun.core.api.resource.ResourceApi;
import dev.xcolorful.customgun.core.api.resource.ResourceTag;
import dev.xcolorful.customgun.core.resource.data.data.GunData;
import dev.xcolorful.customgun.core.resource.data.data.gun._BulletData;
import dev.xcolorful.customgun.core.resource.instance.data.AttachmentIndexInstance;
import dev.xcolorful.customgun.core.resource.instance.data.GunIndexInstance;
import dev.xcolorful.customgun.core.util.NBTUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * F03 多弹种解析：合并枪械与已安装/内置配件 {@code extras.ammo_types}，并按当前临时弹种
 * （{@code Extras.ExtraAmmo}）解析当前弹药、弹容量、扩展弹匣与弹丸数据。
 * <p>
 * 字段优先级对应上游 TaCZ Arcana：非继承的当前 extra -> 覆盖基础弹种的 base override ->
 * {@code GunData} 默认值。{@code reference} 指向的外部 {@code AMMO_DATA} 尚未解析，
 * 因此 {@code ammoLocation == null} 的条目会被跳过。
 */
@NeedHumanReview
@PureAiGenerated
public final class GunExtraAmmoResolver {

    private GunExtraAmmoResolver() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable GunData getGunData(ItemStack gunItem) {
        @Nullable IGun iGun = IGunGetter.fromItemStack(gunItem);
        if (iGun == null) {
            return null;
        }
        GunIndexInstance gunIndexInstance = ResourceApi.getGunIndexInstance(iGun.getGunLocation(gunItem));
        return gunIndexInstance == null ? null : gunIndexInstance.getGunData();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static List<GunExtraAmmo> getExtraAmmoList(@Nullable GunData gunData, ItemStack gunItem) {
        List<GunExtraAmmo> result = new ArrayList<>();
        @Nullable IGun iGun = IGunGetter.fromItemStack(gunItem);
        if (iGun != null) {
            for (AttachmentCategory category : AttachmentCategory.values()) {
                if (category == AttachmentCategory.NONE) {
                    continue;
                }
                var attachmentLocation = iGun.getAttachmentLocation(gunItem, category);
                if (attachmentLocation.equals(ResourceTag.NULL_LOCATION)) {
                    attachmentLocation = iGun.getBuiltinAttachmentLocation(gunItem, category);
                }
                if (attachmentLocation.equals(ResourceTag.NULL_LOCATION)) {
                    continue;
                }
                AttachmentExtraHolder attachmentExtras = ExtrasLookup.getAttachmentExtras(attachmentLocation);
                appendValidAmmo(result, attachmentExtras.ammoTypes());
            }
        }
        GunExtraHolder gunExtras = gunData == null ? Extras.getGunExtras(null) : Extras.getGunExtras(gunData);
        appendValidAmmo(result, gunExtras.ammoTypes());
        return result;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void appendValidAmmo(List<GunExtraAmmo> result, @Nullable List<GunExtraAmmo> ammoTypes) {
        if (ammoTypes == null) {
            return;
        }
        for (GunExtraAmmo ammo : ammoTypes) {
            if (ammo != null && ammo.ammoLocation() != null) {
                result.add(ammo);
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static SwitchAmmoCondition getSwitchAmmoCondition(@Nullable GunData gunData, ItemStack gunItem) {
        SwitchAmmoCondition result = SwitchAmmoCondition.NONE;
        @Nullable IGun iGun = IGunGetter.fromItemStack(gunItem);
        if (iGun != null) {
            for (AttachmentCategory category : AttachmentCategory.values()) {
                if (category == AttachmentCategory.NONE) {
                    continue;
                }
                var attachmentLocation = iGun.getAttachmentLocation(gunItem, category);
                if (attachmentLocation.equals(ResourceTag.NULL_LOCATION)) {
                    attachmentLocation = iGun.getBuiltinAttachmentLocation(gunItem, category);
                }
                if (attachmentLocation.equals(ResourceTag.NULL_LOCATION)) {
                    continue;
                }
                result = maxCondition(result, ExtrasLookup.getAttachmentExtras(attachmentLocation).switchAmmoCondition());
            }
        }
        GunExtraHolder gunExtras = gunData == null ? Extras.getGunExtras(null) : Extras.getGunExtras(gunData);
        return maxCondition(result, gunExtras.switchAmmoCondition());
    }

    @NeedHumanReview
    @PureAiGenerated
    private static SwitchAmmoCondition maxCondition(SwitchAmmoCondition a, @Nullable SwitchAmmoCondition b) {
        if (a == null) {
            a = SwitchAmmoCondition.NONE;
        }
        if (b == null) {
            return a;
        }
        return a.ordinal() >= b.ordinal() ? a : b;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable GunExtraAmmo getExtraAmmo(@Nullable GunData gunData, ItemStack gunItem,
                                                      @Nullable ResourceLocation ammoLocation, boolean includeBaseOverride) {
        if (ammoLocation == null) {
            return null;
        }
        for (GunExtraAmmo entry : getExtraAmmoList(gunData, gunItem)) {
            if (!ammoLocation.equals(entry.ammoLocation())) {
                continue;
            }
            if (entry.overrideGunBaseAmmo() && !includeBaseOverride) {
                continue;
            }
            return entry;
        }
        return null;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable GunExtraAmmo getCurrentExtraAmmo(@Nullable GunData gunData, ItemStack gunItem) {
        var currentExtraAmmoLocation = GunExtrasNbt.getCurrentExtraAmmoLocation(gunItem);
        if (currentExtraAmmoLocation == null) {
            return null;
        }
        return getExtraAmmo(gunData, gunItem, currentExtraAmmoLocation, false);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable GunExtraAmmo getCurrentBaseAmmo(@Nullable GunData gunData, ItemStack gunItem) {
        if (GunUnderBarrelResolver.isUsingUnderBarrel(gunItem)) {
            return null;
        }
        for (GunExtraAmmo entry : getExtraAmmoList(gunData, gunItem)) {
            if (entry.overrideGunBaseAmmo()) {
                return entry;
            }
        }
        return null;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable GunExtraAmmo getCurrentAmmo(@Nullable GunData gunData, ItemStack gunItem) {
        GunExtraAmmo extra = getCurrentExtraAmmo(gunData, gunItem);
        return extra != null ? extra : getCurrentBaseAmmo(gunData, gunItem);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable ResourceLocation getCurrentAmmoLocation(@Nullable GunData gunData, ItemStack gunItem) {
        if (gunData == null) {
            return null;
        }
        GunExtraAmmo current = getCurrentAmmo(gunData, gunItem);
        if (current != null && current.ammoLocation() != null) {
            return current.ammoLocation();
        }
        return gunData.getAmmoLocation();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable ResourceLocation getCurrentAmmoLocation(ItemStack gunItem) {
        return getCurrentAmmoLocation(getGunData(gunItem), gunItem);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static int getCurrentAmmoAmount(@Nullable GunData gunData, ItemStack gunItem) {
        if (gunData == null) {
            return 0;
        }
        GunExtraAmmo extra = getCurrentExtraAmmo(gunData, gunItem);
        if (extra != null && !extra.isInherit() && extra.ammoAmount() > 0) {
            return extra.ammoAmount();
        }
        GunExtraAmmo base = getCurrentBaseAmmo(gunData, gunItem);
        if (base != null && !base.isInherit() && base.ammoAmount() > 0) {
            return base.ammoAmount();
        }
        return Math.max(0, gunData.getDefaultMagSize());
    }

    @NeedHumanReview
    @PureAiGenerated
    public static int @Nullable [] getCurrentExtendedMagAmmoAmount(@Nullable GunData gunData, ItemStack gunItem) {
        if (gunData == null) {
            return null;
        }
        GunExtraAmmo extra = getCurrentExtraAmmo(gunData, gunItem);
        if (extra != null && !extra.isInherit() && extra.extendedMagAmmoAmount() != null) {
            return extra.extendedMagAmmoAmount();
        }
        GunExtraAmmo base = getCurrentBaseAmmo(gunData, gunItem);
        if (base != null && !base.isInherit() && base.extendedMagAmmoAmount() != null) {
            return base.extendedMagAmmoAmount();
        }
        return gunData.getExtendedMagAmmoSize();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable _BulletData getCurrentBulletData(@Nullable GunData gunData, ItemStack gunItem) {
        if (gunData == null) {
            return null;
        }
        GunExtraAmmo extra = getCurrentExtraAmmo(gunData, gunItem);
        if (extra != null && !extra.isInherit() && extra.bulletData() != null) {
            return extra.bulletData();
        }
        GunExtraAmmo base = getCurrentBaseAmmo(gunData, gunItem);
        if (base != null && !base.isInherit() && base.bulletData() != null) {
            return base.bulletData();
        }
        return gunData.getBulletData();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isValidAmmoLocation(@Nullable GunData gunData, ItemStack gunItem, @Nullable ResourceLocation ammoLocation) {
        if (gunData == null || ammoLocation == null) {
            return false;
        }
        if (getCurrentBaseAmmo(gunData, gunItem) == null && gunData.getAmmoLocation().equals(ammoLocation)) {
            return true;
        }
        return getExtraAmmo(gunData, gunItem, ammoLocation, true) != null;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isMatchedAmmo(@Nullable IGun iGun, ItemStack gunItem, ItemStack ammoItem) {
        @Nullable IGun actualGun = iGun != null ? iGun : IGunGetter.fromItemStack(gunItem);
        if (actualGun == null) {
            return false;
        }
        @Nullable IAmmo iAmmo = IAmmoGetter.fromItemStack(ammoItem);
        if (iAmmo == null) {
            return false;
        }
        GunData gunData = getGunData(gunItem);
        if (gunData == null) {
            return false;
        }
        CompoundTag customData = NBTUtils.getCustomData(ammoItem);
        if (customData == null) {
            return false;
        }
        CompoundTag customDataTag = NBTUtils.getCustomDataTag(customData);
        var currentAmmoLocation = getCurrentAmmoLocation(gunData, gunItem);
        return iAmmo.getAmmoLocation(customDataTag).equals(currentAmmoLocation)
                || iAmmo.isAlmightyAmmo(customDataTag);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static int getMagAmmoLimit(IGun iGun, GunData gunData, ItemStack gunItem) {
        MagazineCategory magazineCategory = MagazineCategory.NONE;
        var attachmentLocation = iGun.getAttachmentLocation(gunItem, AttachmentCategory.MAGAZINE);
        AttachmentIndexInstance attachmentIndexInstance = ResourceApi.getAttachmentIndexInstance(attachmentLocation);
        if (attachmentIndexInstance != null) {
            magazineCategory = attachmentIndexInstance.getAttachmentData().getMagazineCategory();
        }
        if (magazineCategory == null || magazineCategory == MagazineCategory.NONE) {
            return getCurrentAmmoAmount(gunData, gunItem);
        }
        int[] extendedMagAmmoAmount = getCurrentExtendedMagAmmoAmount(gunData, gunItem);
        if (extendedMagAmmoAmount == null) {
            return 0;
        }
        int index = magazineCategory.getIndex() - 1;
        if (index < 0 || index >= extendedMagAmmoAmount.length) {
            return 0;
        }
        return Math.max(0, extendedMagAmmoAmount[index]);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static List<ResourceLocation> getSelectableAmmoLocations(ItemStack gunItem) {
        Set<ResourceLocation> result = new LinkedHashSet<>();
        GunData gunData = getGunData(gunItem);
        if (gunData == null) {
            return new ArrayList<>();
        }
        GunExtraAmmo currentBaseAmmo = getCurrentBaseAmmo(gunData, gunItem);
        var baseAmmoLocation = currentBaseAmmo != null && currentBaseAmmo.ammoLocation() != null
                ? currentBaseAmmo.ammoLocation() : gunData.getAmmoLocation();
        if (baseAmmoLocation != null && !baseAmmoLocation.equals(ResourceTag.NULL_LOCATION)) {
            result.add(baseAmmoLocation);
        }
        for (GunExtraAmmo entry : getExtraAmmoList(gunData, gunItem)) {
            if (entry == null || entry.ammoLocation() == null || entry.isHide()) {
                continue;
            }
            result.add(entry.ammoLocation());
        }
        return new ArrayList<>(result);
    }
}
