package dev.xcolorful.cgcmixin.overrider.forgeclient.mixin;

import dev.xcolorful.cgcmixin.overrider.client.input.ClientActionLockState;
import dev.xcolorful.cgcmixin.overrider.core.action.ActionLockAction;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.entity.shooter.LocalShooterInspect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * F15 客户端检视锁（对应上游 {@code MixinLocalPlayerInspect}）。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = LocalShooterInspect.class, remap = false)
public abstract class LocalShooterInspectLockMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "inspect", at = @At("HEAD"), cancellable = true, remap = false)
    private void cgcmoverrider$blockLockedInspect(CallbackInfo ci) {
        if (ClientActionLockState.isLocked(ActionLockAction.INSPECT)) {
            ci.cancel();
        }
    }
}
