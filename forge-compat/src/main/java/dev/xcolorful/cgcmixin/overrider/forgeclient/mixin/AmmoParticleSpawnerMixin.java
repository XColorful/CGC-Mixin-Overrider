package dev.xcolorful.cgcmixin.overrider.forgeclient.mixin;

import dev.xcolorful.cgcmixin.overrider.client.config.ClientConfig;
import dev.xcolorful.cgcmixin.overrider.client.render.hook.RenderOverrideHooks;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.entity.IGunProjectile;
import dev.xcolorful.customgun.client.particle.AmmoParticleSpawner;
import net.minecraft.world.entity.projectile.Projectile;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * F26 弹药粒子渲染覆盖接入：允许扩展钩子取消或接管飞行中的弹药粒子生成。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = AmmoParticleSpawner.class, remap = false)
public abstract class AmmoParticleSpawnerMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "addParticle", at = @At("HEAD"), cancellable = true, remap = false)
    private static void cgcmoverrider$beforeAmmoParticle(IGunProjectile iGunProjectile,
                                                         Projectile gunProjectile,
                                                         CallbackInfo ci) {
        if (ClientConfig.getEnableRenderFunc()
                && RenderOverrideHooks.dispatchAmmoParticle(iGunProjectile, gunProjectile)) {
            ci.cancel();
        }
    }
}
