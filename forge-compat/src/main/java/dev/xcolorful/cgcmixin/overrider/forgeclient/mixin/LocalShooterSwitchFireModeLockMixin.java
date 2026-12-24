package dev.xcolorful.cgcmixin.overrider.forgeclient.mixin;

import dev.xcolorful.cgcmixin.overrider.client.input.ClientGunSwitchState;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.entity.shooter.LocalShooterSwitchFireMode;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * F04 下挂切换动画锁定期间阻止客户端切换开火模式。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = LocalShooterSwitchFireMode.class, remap = false)
public abstract class LocalShooterSwitchFireModeLockMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "switchFireMode", at = @At("HEAD"), cancellable = true, remap = false)
    private void cgcmoverrider$blockSwitchFireModeWhileLocked(CallbackInfo ci) {
        if (ClientGunSwitchState.isLocked()) {
            ci.cancel();
        }
    }
}
