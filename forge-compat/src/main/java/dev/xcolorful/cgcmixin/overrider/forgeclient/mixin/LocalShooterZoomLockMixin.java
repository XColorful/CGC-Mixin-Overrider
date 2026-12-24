package dev.xcolorful.cgcmixin.overrider.forgeclient.mixin;

import dev.xcolorful.cgcmixin.overrider.client.input.ClientActionLockState;
import dev.xcolorful.cgcmixin.overrider.client.input.ClientGunSwitchState;
import dev.xcolorful.cgcmixin.overrider.core.action.ActionLockAction;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.entity.shooter.LocalShooterZoom;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * F15 客户端倍镜切换锁：{@code ZOOM} 锁定时阻止本地缩放请求。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = LocalShooterZoom.class, remap = false)
public abstract class LocalShooterZoomLockMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "zoom", at = @At("HEAD"), cancellable = true, remap = false)
    private void cgcmoverrider$blockLockedZoom(int offset, boolean cycle, CallbackInfo ci) {
        if (ClientActionLockState.isLocked(ActionLockAction.ZOOM) || ClientGunSwitchState.isLocked()) {
            ci.cancel();
        }
    }
}
