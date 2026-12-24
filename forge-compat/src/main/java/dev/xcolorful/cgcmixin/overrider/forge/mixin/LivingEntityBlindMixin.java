package dev.xcolorful.cgcmixin.overrider.forge.mixin;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.blind.BlindManager;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 致盲实体无法进行视线判定（对应上游 {@code MixinLivingEntity} 对 {@code hasLineOfSight} 的拦截）。
 * <p>
 * 上游在 RETURN 处同时检查粒子视野阻挡（F19），此处尚未迁移，仅处理致盲计时。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(LivingEntity.class)
public abstract class LivingEntityBlindMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "hasLineOfSight", at = @At("HEAD"), cancellable = true)
    private void cgcmoverrider$blockLineOfSightWhenBlind(Entity target, CallbackInfoReturnable<Boolean> cir) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (BlindManager.isBlind(self)) {
            cir.setReturnValue(false);
        }
    }
}
