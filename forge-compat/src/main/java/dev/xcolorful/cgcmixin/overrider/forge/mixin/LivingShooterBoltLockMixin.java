package dev.xcolorful.cgcmixin.overrider.forge.mixin;

import dev.xcolorful.cgcmixin.overrider.core.action.ActionLockAction;
import dev.xcolorful.cgcmixin.overrider.core.action.ActionLockManager;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.entity.shooter.LivingShooterBolt;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * F15 服务端权威拉栓锁：{@code RELOAD} 锁定时丢弃客户端拉栓请求。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = LivingShooterBolt.class, remap = false)
public abstract class LivingShooterBoltLockMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "bolt", at = @At("HEAD"), cancellable = true, remap = false)
    private void cgcmoverrider$blockLockedBolt(CallbackInfo ci) {
        LivingEntity livingShooter = ((LivingShooterAspectAccessor) this).cgcmoverrider$getLivingShooter();
        if (livingShooter instanceof ServerPlayer player
                && ActionLockManager.shouldCancel(player, ActionLockAction.RELOAD)) {
            ci.cancel();
        }
    }
}
