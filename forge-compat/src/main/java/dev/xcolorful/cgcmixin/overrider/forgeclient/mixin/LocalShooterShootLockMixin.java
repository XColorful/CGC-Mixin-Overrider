package dev.xcolorful.cgcmixin.overrider.forgeclient.mixin;

import dev.xcolorful.cgcmixin.overrider.client.input.ClientActionLockState;
import dev.xcolorful.cgcmixin.overrider.client.input.ClientGunSwitchState;
import dev.xcolorful.cgcmixin.overrider.core.action.ActionLockAction;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.entity.shooter.LocalShooterShoot;
import dev.xcolorful.customgun.core.api.entity.ShootResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * F15 客户端射击/蓄力锁（对应上游 {@code MixinLocalPlayerShoot}）。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = LocalShooterShoot.class, remap = false)
public abstract class LocalShooterShootLockMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "shoot", at = @At("HEAD"), cancellable = true, remap = false)
    private void cgcmoverrider$blockLockedShoot(CallbackInfoReturnable<ShootResult> cir) {
        if (isFireLocked()) {
            cir.setReturnValue(ShootResult.STATE_LOCK);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "doCharge_isChargeEnough", at = @At("HEAD"), cancellable = true, remap = false)
    private void cgcmoverrider$blockLockedCharge(boolean doShoot, CallbackInfoReturnable<Boolean> cir) {
        if (doShoot && isFireLocked()) {
            cir.setReturnValue(false);
        }
    }

    private static boolean isFireLocked() {
        return ClientActionLockState.isLocked(ActionLockAction.FIRE)
                || ClientActionLockState.isLocked(ActionLockAction.SHOOT_KEY)
                || ClientGunSwitchState.isLocked();
    }
}
