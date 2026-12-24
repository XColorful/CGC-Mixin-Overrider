package dev.xcolorful.cgcmixin.overrider.forge.mixin;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.bullet.BulletBallisticsHandler;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 重定向 CGC 子弹爆炸（{@code _TempExplode.ProjectileExplosion#explode}）中的
 * {@code EntityUtils.hurt} 调用，发布子弹爆炸伤害/击杀事件并允许取消或修改伤害
 * （对应上游 {@code MixinProjectileExplosion}）。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(targets = "dev.xcolorful.customgun.core.projectile.impact._TempExplode$ProjectileExplosion")
public abstract class TempExplodeProjectileExplosionMixin {

    @Shadow(remap = false)
    @Final
    private Entity exploder;

    @Shadow(remap = false)
    @Final
    private Entity owner;

    @NeedHumanReview
    @PureAiGenerated
    @Redirect(method = "explode",
            at = @At(value = "INVOKE", target = "Ldev/xcolorful/customgun/core/util/EntityUtils;hurt(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/damagesource/DamageSource;F)Z", remap = false))
    private boolean cgcmoverrider$onExplosionHurt(Entity victim, DamageSource source, float amount) {
        return BulletBallisticsHandler.handleExplosionHurt(this.exploder, this.owner, victim, source, amount);
    }
}
