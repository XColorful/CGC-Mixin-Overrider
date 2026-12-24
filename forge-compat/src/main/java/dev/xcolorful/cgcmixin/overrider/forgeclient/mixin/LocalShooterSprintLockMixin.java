package dev.xcolorful.cgcmixin.overrider.forgeclient.mixin;

import dev.xcolorful.cgcmixin.overrider.client.input.ClientActionLockState;
import dev.xcolorful.cgcmixin.overrider.core.action.ActionLockAction;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.entity.shooter.LocalShooterSprint;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * F15 客户端疾跑锁：{@code SPRINT}/{@code WALK} 锁定时阻止 CGC 处理疾跑状态。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = LocalShooterSprint.class, remap = false)
public abstract class LocalShooterSprintLockMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "onSprint", at = @At("HEAD"), cancellable = true, remap = false)
    private void cgcmoverrider$blockLockedSprint(boolean isSprint, CallbackInfoReturnable<Boolean> cir) {
        if (isSprint && (ClientActionLockState.isLocked(ActionLockAction.SPRINT)
                || ClientActionLockState.isLocked(ActionLockAction.WALK))) {
            cir.setReturnValue(false);
        }
    }
}
