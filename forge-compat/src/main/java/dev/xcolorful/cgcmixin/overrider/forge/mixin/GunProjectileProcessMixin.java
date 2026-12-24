package dev.xcolorful.cgcmixin.overrider.forge.mixin;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.bullet.BulletBallisticsHandler;
import dev.xcolorful.customgun.core.api.entity.IGunProjectile;
import dev.xcolorful.customgun.core.api.projectile.process.IProjectileProcessRuntime;
import dev.xcolorful.customgun.core.entity.projectile.GunProjectile;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 在 CGC {@code GunProjectile#processTick} 入口初始化 F08 子弹运行时状态并在服务端首个 tick 发布
 * {@code ON_BULLET_SPAWN} 事件。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = GunProjectile.class, remap = false)
public abstract class GunProjectileProcessMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "processTick", at = @At("HEAD"), remap = false)
    private void cgcmoverrider$onProcessTickHead(IProjectileProcessRuntime.TickContext tickContext,
                                                 IGunProjectile iGunProjectile, Entity gunProjectile,
                                                 CallbackInfo ci) {
        BulletBallisticsHandler.onProcessTickHead(tickContext, iGunProjectile, gunProjectile);
    }
}
