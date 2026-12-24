package dev.xcolorful.cgcmixin.overrider.forge.mixin;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunAmmoScopes;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtraAmmoResolver;
import dev.xcolorful.customgun.core.api.entity.shooter.modifier.ShooterGunModifierCache;
import dev.xcolorful.customgun.core.entity.projectile.GunProjectile;
import dev.xcolorful.customgun.core.entity.projectile._GunProjectileConstructor;
import dev.xcolorful.customgun.core.resource.data.data.GunData;
import dev.xcolorful.customgun.core.resource.data.data.gun._BulletData;
import dev.xcolorful.customgun.core.resource.instance.data.GunIndexInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * F03：弹丸初始化时把 {@code GunData#getBulletData()} 替换为当前弹种解析出的弹丸数据
 * （包括内联 {@code bullet} 字段与 {@code OverrideBulletAmount} 之外的弹道/伤害参数）。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = _GunProjectileConstructor.class, remap = false)
public abstract class GunProjectileConstructorMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "constructInitData", at = @At("HEAD"), remap = false)
    private static void cgcmoverrider$pushBulletData(GunProjectile projectile,
                                                     @Nullable ShooterGunModifierCache shooterGunModifierCache,
                                                     CallbackInfo ci) {
        _BulletData override = null;
        Entity owner = projectile.getOwner();
        if (owner instanceof LivingEntity livingEntity) {
            ItemStack gunItem = livingEntity.getMainHandItem();
            GunIndexInstance gunIndexInstance = projectile.getGunIndexInstanceCache();
            if (gunIndexInstance != null) {
                override = GunExtraAmmoResolver.getCurrentBulletData(gunIndexInstance.getGunData(), gunItem);
            }
        }
        GunAmmoScopes.pushBulletData(override);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "constructInitData", at = @At("RETURN"), remap = false)
    private static void cgcmoverrider$popBulletData(GunProjectile projectile,
                                                    @Nullable ShooterGunModifierCache shooterGunModifierCache,
                                                    CallbackInfo ci) {
        GunAmmoScopes.popBulletData();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Redirect(method = "constructInitData",
            at = @At(value = "INVOKE",
                    target = "Ldev/xcolorful/customgun/core/resource/data/data/GunData;getBulletData()Ldev/xcolorful/customgun/core/resource/data/data/gun/_BulletData;"),
            remap = false)
    private static _BulletData cgcmoverrider$overrideBulletData(GunData gunData) {
        return GunAmmoScopes.peekBulletData(gunData.getBulletData());
    }
}
