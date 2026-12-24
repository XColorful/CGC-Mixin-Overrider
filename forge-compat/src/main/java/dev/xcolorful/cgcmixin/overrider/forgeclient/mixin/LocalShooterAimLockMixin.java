package dev.xcolorful.cgcmixin.overrider.forgeclient.mixin;

import dev.xcolorful.cgcmixin.overrider.client.input.ClientActionLockState;
import dev.xcolorful.cgcmixin.overrider.client.input.ClientGunSwitchState;
import dev.xcolorful.cgcmixin.overrider.core.action.ActionLockAction;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.api.entity.LocalShooterProperty;
import dev.xcolorful.customgun.client.entity.shooter.LocalShooterAim;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * F15 客户端瞄准锁（对应上游 {@code MixinLocalPlayerAim}）。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = LocalShooterAim.class, remap = false)
public abstract class LocalShooterAimLockMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "aim", at = @At("HEAD"), cancellable = true, remap = false)
    private void cgcmoverrider$blockLockedAim(boolean isAiming, CallbackInfo ci) {
        if (isAiming && (ClientActionLockState.isLocked(ActionLockAction.AIM) || ClientGunSwitchState.isLocked())) {
            ci.cancel();
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "tickAimingProgress", at = @At("HEAD"), remap = false)
    private void cgcmoverrider$enforceAimLock(CallbackInfo ci) {
        LocalShooterProperty property = ((LocalShooterAspectAccessor) this).cgcmoverrider$getLocalShooterProperty();
        if (property.clientIsAiming && (ClientActionLockState.isLocked(ActionLockAction.AIM) || ClientGunSwitchState.isLocked())) {
            ((LocalShooterAim) (Object) this).aim(false);
        }
    }
}
