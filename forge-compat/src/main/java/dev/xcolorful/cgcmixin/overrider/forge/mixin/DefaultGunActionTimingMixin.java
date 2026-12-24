package dev.xcolorful.cgcmixin.overrider.forge.mixin;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtrasNbt;
import dev.xcolorful.customgun.core.api.entity.ILivingShooter;
import dev.xcolorful.customgun.core.api.entity.ReloadState;
import dev.xcolorful.customgun.core.api.entity.ShooterProperty;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.resource.ResourceApi;
import dev.xcolorful.customgun.core.gun.action._DefaultGunAction;
import dev.xcolorful.customgun.core.resource.data.data.GunData;
import dev.xcolorful.customgun.core.resource.data.data.gun._ReloadData;
import dev.xcolorful.customgun.core.resource.data.data.gun.reload._ReloadCooldownData;
import dev.xcolorful.customgun.core.resource.data.data.gun.reload._ReloadFeedData;
import dev.xcolorful.customgun.core.resource.instance.data.GunIndexInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 在 CGC 默认换弹/拉栓时间计算中叠乘 F11 的 {@code ReloadTimeModifier} / {@code BoltSpeedModifier}
 * （对应上游 {@code MixinModernKineticGunItem#defaultTickReload/defaultTickBolt}）。
 * <p>
 * 仅在乘数有效且不为 1 时接管默认实现；脚本自定义的 {@code TICK_RELOAD}/{@code TICK_BOLT}
 * 不经过本 mixin，可在脚本中调用 {@code getReloadTimeModifier()}/{@code getBoltTimeModifier()} 自行应用。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = _DefaultGunAction.class, remap = false)
public abstract class DefaultGunActionTimingMixin {

    @Shadow
    private static void _defaultReloadFeed(GunData gunData, IGun iGun, ItemStack gunItem,
                                           ILivingShooter iLivingShooter, LivingEntity livingShooter,
                                           boolean isTactical) {
        throw new AssertionError();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "tickBolt", at = @At("HEAD"), cancellable = true, remap = false)
    private static void cgcmoverrider$tickBoltWithModifier(ShooterProperty shooterProperty,
                                                          IGun iGun, ItemStack gunItem,
                                                          ILivingShooter iLivingShooter, LivingEntity livingShooter,
                                                          CallbackInfoReturnable<Boolean> cir) {
        float modifier = GunExtrasNbt.getBoltTimeModifier(livingShooter, gunItem);
        if (!(modifier > 0.0f) || !Float.isFinite(modifier) || modifier == 1.0f) {
            return;
        }
        cir.setReturnValue(cgcmoverrider$tickBoltModified(shooterProperty, iGun, gunItem, livingShooter, modifier));
        cir.cancel();
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean cgcmoverrider$tickBoltModified(ShooterProperty shooterProperty,
                                                         IGun iGun, ItemStack gunItem,
                                                         LivingEntity livingShooter, float modifier) {
        var gunLocation = iGun.getGunLocation(gunItem);
        @Nullable GunIndexInstance gunIndexInstance = ResourceApi.getGunIndexInstance(gunLocation);
        if (gunIndexInstance == null) return false;

        GunData gunData = gunIndexInstance.getGunData();
        float rawBoltFeedTime = gunData.getBoltFeedTime();
        long boltActionTimeMs = (long) (gunData.getBoltActionTime() * modifier * 1000);
        long boltFeedTime = rawBoltFeedTime <= 0 ? boltActionTimeMs : (long) (rawBoltFeedTime * modifier * 1000);

        float boltTime = shooterProperty.isBolting ? System.currentTimeMillis() - shooterProperty.boltTimestamp : 0;
        if (boltTime < boltFeedTime) {
            return true;
        }

        if (!iGun.hasBarrelAmmo(gunItem)) {
            int boltAmmoCount = iGun.boltBarrelAmmo(livingShooter, gunItem);
            if (boltAmmoCount <= 0) return false;
        }

        if (boltTime >= gunData.getBoltActionTime()) {
            return false;
        }

        return true;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "tickReload", at = @At("HEAD"), cancellable = true, remap = false)
    private static void cgcmoverrider$tickReloadWithModifier(ShooterProperty shooterProperty,
                                                            IGun iGun, ItemStack gunItem,
                                                            ILivingShooter iLivingShooter, LivingEntity livingShooter,
                                                            CallbackInfoReturnable<ReloadState> cir) {
        float modifier = GunExtrasNbt.getReloadTimeModifier(livingShooter, gunItem);
        if (!(modifier > 0.0f) || !Float.isFinite(modifier) || modifier == 1.0f) {
            return;
        }
        cir.setReturnValue(cgcmoverrider$tickReloadModified(shooterProperty, iGun, gunItem, iLivingShooter, livingShooter, modifier));
        cir.cancel();
    }

    @NeedHumanReview
    @PureAiGenerated
    private static ReloadState cgcmoverrider$tickReloadModified(ShooterProperty shooterProperty,
                                                               IGun iGun, ItemStack gunItem,
                                                               ILivingShooter iLivingShooter, LivingEntity livingShooter,
                                                               float modifier) {
        ReloadState reloadState = new ReloadState();

        var gunLocation = iGun.getGunLocation(gunItem);
        @Nullable GunIndexInstance gunIndexInstance = ResourceApi.getGunIndexInstance(gunLocation);
        if (gunIndexInstance == null) {
            reloadState.setStateType(ReloadState.StateType.NOT_RELOADING);
            return reloadState;
        }

        GunData gunData = gunIndexInstance.getGunData();
        _ReloadData reloadData = gunData.getReloadData();
        ReloadState.StateType stateType = ReloadState.StateType.NOT_RELOADING;
        ReloadState.StateType oldStateType = shooterProperty.reloadStateType;
        long countDown = ReloadState.NOT_RELOADING_COUNTDOWN;
        long progressMs = shooterProperty.reloadTimestamp > 0 ? System.currentTimeMillis() - shooterProperty.reloadTimestamp : 0;

        ReloadState.StateCategory stateCategory = oldStateType.getCategory();
        boolean finished = false;
        switch (stateCategory) {
            case EMPTY_RELOAD, TACTICAL_RELOAD -> {
                long feedTimeMs;
                long finishingTimeMs;
                _ReloadFeedData reloadFeedData = reloadData.getReloadFeed();
                _ReloadCooldownData reloadCooldownData = reloadData.getReloadCooldown();

                if (stateCategory == ReloadState.StateCategory.EMPTY_RELOAD) {
                    feedTimeMs = (long) (reloadFeedData.getEmpty() * modifier * 1000);
                    finishingTimeMs = (long) (reloadCooldownData.getEmpty() * modifier * 1000);
                } else {
                    feedTimeMs = (long) (reloadFeedData.getTactical() * modifier * 1000);
                    finishingTimeMs = (long) (reloadCooldownData.getTactical() * modifier * 1000);
                }

                if (progressMs < feedTimeMs) {
                    stateType = stateCategory == ReloadState.StateCategory.EMPTY_RELOAD
                            ? ReloadState.StateType.EMPTY_RELOAD_FEEDING
                            : ReloadState.StateType.TACTICAL_RELOAD_FEEDING;
                    countDown = feedTimeMs - progressMs;
                } else if (progressMs < finishingTimeMs) {
                    stateType = stateCategory == ReloadState.StateCategory.EMPTY_RELOAD
                            ? ReloadState.StateType.EMPTY_RELOAD_FINISHING
                            : ReloadState.StateType.TACTICAL_RELOAD_FINISHING;
                    countDown = finishingTimeMs - progressMs;
                } else {
                    finished = true;
                    stateType = ReloadState.StateType.NOT_RELOADING;
                    countDown = ReloadState.NOT_RELOADING_COUNTDOWN;
                }
            }
            case NOT_RELOADING -> {
                stateType = ReloadState.StateType.NOT_RELOADING;
                countDown = ReloadState.NOT_RELOADING_COUNTDOWN;
            }
        }

        if ((!oldStateType.isReloading() || oldStateType.isReloadFeeding())
                && (stateType.isReloadFinishing() || finished)) {
            _defaultReloadFeed(gunData, iGun, gunItem, iLivingShooter, livingShooter, stateType.isReloadingTactical());
        }

        reloadState.setStateType(stateType);
        reloadState.setCountDown(countDown);
        return reloadState;
    }
}
