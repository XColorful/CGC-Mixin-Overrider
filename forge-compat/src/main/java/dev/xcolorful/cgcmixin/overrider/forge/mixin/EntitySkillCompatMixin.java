package dev.xcolorful.cgcmixin.overrider.forge.mixin;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.skill.action.IgniteManager;
import dev.xcolorful.cgcmixin.overrider.core.skill.action.SummonOwnerManager;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * F14 Ignite 额外燃烧伤害与 Summon owner 盟友判定（对应上游 {@code MixinEntity}）。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(Entity.class)
public abstract class EntitySkillCompatMixin {

    @Shadow
    private int remainingFireTicks;

    @NeedHumanReview
    @PureAiGenerated
    @Redirect(method = "baseTick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;hurt(Lnet/minecraft/world/damagesource/DamageSource;F)Z"))
    private boolean cgcmoverrider$igniteExtraDamage(Entity instance, DamageSource source, float amount) {
        boolean result = instance.hurt(source, amount);
        if (result && source == instance.level().damageSources().onFire()) {
            float extra = IgniteManager.getExtraDamage(instance);
            if (extra > 0.0f) {
                instance.hurt(source, amount + extra);
                if (this.remainingFireTicks - 1 <= 0) {
                    IgniteManager.clear(instance);
                }
            }
        }
        return result;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "isAlliedTo(Lnet/minecraft/world/entity/Entity;)Z", at = @At("RETURN"), cancellable = true)
    private void cgcmoverrider$summonOwnerAllied(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (Boolean.TRUE.equals(cir.getReturnValue())) {
            return;
        }
        Entity self = (Entity) (Object) this;
        if (SummonOwnerManager.isOwner(self, entity)) {
            cir.setReturnValue(true);
        }
    }
}
