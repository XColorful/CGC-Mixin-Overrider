package dev.xcolorful.cgcmixin.overrider.forgeclient.mixin;

import dev.xcolorful.cgcmixin.overrider.client.input.ClientActionLockState;
import dev.xcolorful.cgcmixin.overrider.client.input.ClientGunSwitchState;
import dev.xcolorful.cgcmixin.overrider.core.action.ActionLockAction;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.entity.shooter.LocalShooterReload;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * F15 客户端换弹锁（对应上游 {@code MixinLocalPlayerReload}）。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = LocalShooterReload.class, remap = false)
public abstract class LocalShooterReloadLockMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "reload", at = @At("HEAD"), cancellable = true, remap = false)
    private void cgcmoverrider$blockLockedReload(CallbackInfo ci) {
        if (ClientActionLockState.isLocked(ActionLockAction.RELOAD) || ClientGunSwitchState.isLocked()) {
            ci.cancel();
        }
    }
}
