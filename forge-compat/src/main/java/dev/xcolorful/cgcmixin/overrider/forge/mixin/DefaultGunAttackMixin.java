package dev.xcolorful.cgcmixin.overrider.forge.mixin;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.melee.MeleeDamageEvent;
import dev.xcolorful.cgcmixin.overrider.core.melee.MeleeEventManager;
import dev.xcolorful.customgun.core.gun.attack._DefaultGunAttack;
import dev.xcolorful.customgun.core.resource.data.data.attachment.melee._TargetEffectData;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.List;

/**
 * 在 CGC 默认近战命中结算 {@code _doMelee} 调用 {@code _doPerLivingHurt} 前发布
 * {@link dev.xcolorful.cgcmixin.overrider.core.melee.MeleeHitEvent} / {@link MeleeDamageEvent}，
 * 并在目标被本次伤害击杀后发布
 * {@link dev.xcolorful.cgcmixin.overrider.core.melee.MeleeKillEvent}（对应上游 {@code MixinModernKineticGunItem}）。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = _DefaultGunAttack.class, remap = false)
public abstract class DefaultGunAttackMixin {

    @Shadow
    private static void _doPerLivingHurt(LivingEntity livingShooter, LivingEntity victimEntity,
                                         float knockback, float damage,
                                         List<_TargetEffectData> targetEffects) {
        throw new AssertionError();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Redirect(method = "_doMelee",
            at = @At(value = "INVOKE",
                    target = "Ldev/xcolorful/customgun/core/gun/attack/_DefaultGunAttack;_doPerLivingHurt(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/LivingEntity;FFLjava/util/List;)V"),
            remap = false)
    private static void cgcmoverrider$dispatchMeleeEvents(LivingEntity user, LivingEntity target,
                                                          float knockback, float damage,
                                                          List<_TargetEffectData> targetEffects) {
        if (user.equals(target)) {
            return;
        }
        MeleeDamageEvent damageEvent = MeleeEventManager.dispatchMeleeHit(user, target, damage);
        if (damageEvent.isCanceled()) {
            return;
        }
        boolean wasAlive = target.isAlive();
        _doPerLivingHurt(user, target, knockback, damageEvent.getDamage(), targetEffects);
        if (wasAlive && !target.isAlive()) {
            MeleeEventManager.dispatchMeleeKill(user, target, damageEvent.getDamage());
        }
    }
}
