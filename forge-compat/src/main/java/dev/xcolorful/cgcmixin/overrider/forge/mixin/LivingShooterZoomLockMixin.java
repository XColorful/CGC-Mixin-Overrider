package dev.xcolorful.cgcmixin.overrider.forge.mixin;

import dev.xcolorful.cgcmixin.overrider.core.action.ActionLockAction;
import dev.xcolorful.cgcmixin.overrider.core.action.ActionLockManager;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.entity.shooter.LivingShooterZoom;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * F15 服务端权威倍镜切换锁：{@code ZOOM} 锁定时丢弃客户端缩放请求。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = LivingShooterZoom.class, remap = false)
public abstract class LivingShooterZoomLockMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "zoom", at = @At("HEAD"), cancellable = true, remap = false)
    private void cgcmoverrider$blockLockedZoom(int fromScopeViewIndex, int toScopeViewIndex, CallbackInfo ci) {
        LivingEntity livingShooter = ((LivingShooterAspectAccessor) this).cgcmoverrider$getLivingShooter();
        if (livingShooter instanceof ServerPlayer player
                && ActionLockManager.shouldCancel(player, ActionLockAction.ZOOM)) {
            ci.cancel();
        }
    }
}
