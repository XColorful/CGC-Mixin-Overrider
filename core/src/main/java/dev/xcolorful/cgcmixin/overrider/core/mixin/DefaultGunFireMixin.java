package dev.xcolorful.cgcmixin.overrider.core.mixin;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.durability.GunDurabilityManager;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtraAmmoResolver;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtrasNbt;
import dev.xcolorful.cgcmixin.overrider.core.extras.UnderBarrel;
import dev.xcolorful.cgcmixin.overrider.core.underbarrel.GunUnderBarrelResolver;
import dev.xcolorful.customgun.core.api.entity.ShooterProperty;
import dev.xcolorful.customgun.core.api.entity.ILivingShooter;
import dev.xcolorful.customgun.core.api.gun.attack.IGunAttackRuntime;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.config.GunConfig;
import dev.xcolorful.customgun.core.gun.attack._DefaultGunFire;
import dev.xcolorful.customgun.core.resource.data.data.GunData;
import dev.xcolorful.customgun.core.resource.data.data.gun._BulletData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Supplier;

/**
 * 在 CGC 默认开火流程入口拦截已损坏的枪械，避免连发后续子弹继续扣弹/生成子弹。
 * <p>
 * {@code ShooterFireEvent} 已在每次开火前拦截，但连发中间某一发导致损坏后，后续连发轮次仍需在此
 * 返回 {@code ERROR} 终止 {@code CycledEvent}（对应上游 {@code shootOnce} 返回 false）。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = _DefaultGunFire.class, remap = false)
public abstract class DefaultGunFireMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "doGunFire", at = @At("HEAD"), cancellable = true, remap = false)
    private static void cgcmoverrider$blockBrokenGun(IGunAttackRuntime.GunFirePropertyCache context,
                                                     IGun iGun, ItemStack gunItem,
                                                     ILivingShooter iLivingShooter, LivingEntity livingShooter,
                                                     Supplier<Float> pitch, Supplier<Float> yaw,
                                                     GunData gunData,
                                                     CallbackInfoReturnable<IGunAttackRuntime.GunFireResult> cir) {
        if (!GunDurabilityManager.isNotBroken(gunItem)) {
            cir.setReturnValue(IGunAttackRuntime.GunFireResult.ERROR);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "_getGunFireContext", at = @At("RETURN"), remap = false)
    private static void cgcmoverrider$applyExtraAmmo(@Nullable ShooterProperty shooterProperty,
                                                     IGun iGun, ItemStack gunItem,
                                                     ILivingShooter iLivingShooter, LivingEntity livingShooter,
                                                     GunData gunData,
                                                     CallbackInfoReturnable<IGunAttackRuntime.GunFirePropertyCache> cir) {
        IGunAttackRuntime.GunFirePropertyCache context = cir.getReturnValue();
        if (context == null) {
            return;
        }
        var currentAmmoLocation = GunExtraAmmoResolver.getCurrentAmmoLocation(gunData, gunItem);
        if (currentAmmoLocation != null) {
            context.ammoLocation = currentAmmoLocation;
        }
        _BulletData bulletData = GunExtraAmmoResolver.getCurrentBulletData(gunData, gunItem);
        if (bulletData != null) {
            int bulletSplitAmount = GunExtrasNbt.getOverrideBulletAmount(gunItem);
            if (bulletSplitAmount <= 0) {
                bulletSplitAmount = bulletData.getBulletSplitAmount();
            }
            context.bulletSplitAmount = Math.max(1, bulletSplitAmount);
        }
        UnderBarrel underBarrel = GunUnderBarrelResolver.getValidUnderBarrel(gunItem);
        if (GunUnderBarrelResolver.isUsingUnderBarrel(gunItem) && underBarrel != null && underBarrel.ignoreSilencer()) {
            int defaultDistance = GunConfig.DEFAULT_GUN_FIRE_SOUND_DISTANCE.get();
            context.soundDistance = defaultDistance * gunData.getFireSoundData().getNormalMultiplier();
            context.silenceSound = false;
        }
    }
}
