package dev.xcolorful.cgcmixin.overrider.forge.mixin;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.missile.MissileManager;
import dev.xcolorful.customgun.core.api.entity.IGunProjectile;
import dev.xcolorful.customgun.core.api.projectile.process.IProjectileProcessRuntime;
import dev.xcolorful.customgun.core.projectile.physics.ProjectilePhysicsManager;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * F09 导弹制导：在 CGC {@code ProjectilePhysicsManager#physicTick} 入口更新导弹速度/方向，
 * 近炸引信起爆时取消本次物理射线。与 F08 在 {@code physicTick} TAIL 的方块/近炸后处理不冲突。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = ProjectilePhysicsManager.class, remap = false)
public abstract class ProjectileMissileMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "physicTick", at = @At("HEAD"), cancellable = true, remap = false)
    private void cgcmoverrider$beforePhysicTick(IProjectileProcessRuntime.TickContext tickContext,
                                                IGunProjectile iGunProjectile, Entity gunProjectile,
                                                CallbackInfo ci) {
        if (MissileManager.onMissilePhysicTickHead(tickContext, iGunProjectile, gunProjectile)) {
            ci.cancel();
        }
    }
}
