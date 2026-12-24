package dev.xcolorful.cgcmixin.overrider.forge.mixin;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.bullet.BulletBallisticsHandler;
import dev.xcolorful.customgun.core.api.entity.IGunProjectile;
import dev.xcolorful.customgun.core.api.projectile.process.IProjectileProcessRuntime;
import dev.xcolorful.customgun.core.projectile.impact._TempExplode;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 在 CGC 爆炸引信 tick 入口（{@code _TempExplode#preExplode}）应用
 * {@code extras.start_explosion_delay_on_impact}：为真且尚未命中时抑制引信超时爆炸。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = _TempExplode.class, remap = false)
public abstract class TempExplodeMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "preExplode", at = @At("HEAD"), cancellable = true, remap = false)
    private static void cgcmoverrider$suppressFuseExplosion(IProjectileProcessRuntime.TickContext tickContext,
                                                            IGunProjectile iGunProjectile, Entity gunProjectile,
                                                            CallbackInfo ci) {
        if (BulletBallisticsHandler.shouldSuppressFuseExplosion(iGunProjectile, gunProjectile)) {
            ci.cancel();
        }
    }
}
