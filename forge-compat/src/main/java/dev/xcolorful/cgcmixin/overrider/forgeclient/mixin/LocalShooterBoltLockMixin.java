package dev.xcolorful.cgcmixin.overrider.forgeclient.mixin;

import dev.xcolorful.cgcmixin.overrider.client.input.ClientActionLockState;
import dev.xcolorful.cgcmixin.overrider.client.input.ClientGunSwitchState;
import dev.xcolorful.cgcmixin.overrider.core.action.ActionLockAction;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.entity.shooter.LocalShooterBolt;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * F15 客户端拉栓锁：{@code RELOAD} 锁定时阻止手动/自动拉栓。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = LocalShooterBolt.class, remap = false)
public abstract class LocalShooterBoltLockMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "bolt", at = @At("HEAD"), cancellable = true, remap = false)
    private void cgcmoverrider$blockLockedBolt(CallbackInfo ci) {
        if (ClientActionLockState.isLocked(ActionLockAction.RELOAD) || ClientGunSwitchState.isLocked()) {
            ci.cancel();
        }
    }
}
