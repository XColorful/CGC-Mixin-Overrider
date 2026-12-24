package dev.xcolorful.cgcmixin.overrider.core.bullet;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.extras.BulletExtraHolder;
import dev.xcolorful.cgcmixin.overrider.core.extras.Extras;
import dev.xcolorful.customgun.core.api.entity.IGunProjectile;
import dev.xcolorful.customgun.core.api.resource.ResourceApi;
import dev.xcolorful.customgun.core.resource.data.data.GunData;
import dev.xcolorful.customgun.core.resource.data.data.gun._BulletData;
import dev.xcolorful.customgun.core.resource.instance.data.GunIndexInstance;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

/**
 * 从运行中的枪射物读取当前子弹数据与 {@code extras}（子弹数据位于枪械 {@code GunData.bulletData}）。
 */
@NeedHumanReview
@PureAiGenerated
public final class BulletExtrasLookup {

    private BulletExtrasLookup() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable _BulletData getBulletData(Entity gunProjectile, @Nullable IGunProjectile iGunProjectile) {
        GunIndexInstance gunIndexInstance = iGunProjectile != null ? iGunProjectile.getGunIndexInstanceCache() : null;
        if (gunIndexInstance == null && iGunProjectile != null) {
            gunIndexInstance = ResourceApi.getGunIndexInstance(iGunProjectile.getGunLocation(gunProjectile));
        }
        if (gunIndexInstance == null) {
            return null;
        }
        GunData gunData = gunIndexInstance.getGunData();
        return gunData == null ? null : gunData.getBulletData();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static BulletExtraHolder getBulletExtras(Entity gunProjectile, @Nullable IGunProjectile iGunProjectile) {
        return Extras.getBulletExtras(getBulletData(gunProjectile, iGunProjectile));
    }
}
