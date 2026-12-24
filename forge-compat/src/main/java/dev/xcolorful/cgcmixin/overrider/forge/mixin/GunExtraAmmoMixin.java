package dev.xcolorful.cgcmixin.overrider.forge.mixin;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtraAmmoResolver;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.item.gun.GunItem;
import dev.xcolorful.customgun.core.resource.data.data.GunData;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;

/**
 * F03：向 CGC {@link GunItem} 覆写 {@code GunDataAccessor} 默认方法，使弹药匹配与弹匣容量
 * 跟随当前临时弹种（{@code Extras.ExtraAmmo} 与附件 {@code ammo_types} 覆盖）。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = GunItem.class, remap = false)
public abstract class GunExtraAmmoMixin {

    @NeedHumanReview
    @PureAiGenerated
    public boolean isMatchedAmmo(ItemStack gunItem, ItemStack ammoItem) {
        return GunExtraAmmoResolver.isMatchedAmmo((IGun) (Object) this, gunItem, ammoItem);
    }

    @NeedHumanReview
    @PureAiGenerated
    public int getMagAmmoLimit(ItemStack gunItem) {
        IGun iGun = (IGun) (Object) this;
        GunData gunData = GunExtraAmmoResolver.getGunData(gunItem);
        if (gunData == null) {
            return 0;
        }
        return GunExtraAmmoResolver.getMagAmmoLimit(iGun, gunData, gunItem);
    }
}
