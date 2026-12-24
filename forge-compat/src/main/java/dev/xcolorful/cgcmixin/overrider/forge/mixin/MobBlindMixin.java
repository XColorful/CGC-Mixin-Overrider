package dev.xcolorful.cgcmixin.overrider.forge.mixin;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.blind.BlindManager;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 致盲生物无法将目标设为新的攻击目标（对应上游 {@code MixinMob} 对 {@code setTarget} 的拦截）。
 * <p>
 * 上游同时检查粒子视野阻挡（F19），此处尚未迁移；清空目标（{@code target == null}）不受影响。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(Mob.class)
public abstract class MobBlindMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "setTarget", at = @At("HEAD"), cancellable = true)
    private void cgcmoverrider$blockTargetWhenBlind(LivingEntity target, CallbackInfo ci) {
        if (target == null) {
            return;
        }
        Mob self = (Mob) (Object) this;
        if (BlindManager.isBlind(self)) {
            ci.cancel();
        }
    }
}
