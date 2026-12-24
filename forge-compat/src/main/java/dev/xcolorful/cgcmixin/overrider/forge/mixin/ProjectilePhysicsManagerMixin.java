package dev.xcolorful.cgcmixin.overrider.forge.mixin;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.bullet.BulletBallisticsHandler;
import dev.xcolorful.customgun.core.api.entity.IGunProjectile;
import dev.xcolorful.customgun.core.api.projectile.process.IProjectileProcessRuntime;
import dev.xcolorful.customgun.core.projectile.physics.ProjectilePhysicsManager;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 在 CGC {@code ProjectilePhysicsManager#physicTick} 尾部挂接 F08 扩展弹道处理：
 * 近炸引信目标注入与方块抗性（穿透/衰减/破坏/累积进度/偏转）流程。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = ProjectilePhysicsManager.class, remap = false)
public abstract class ProjectilePhysicsManagerMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "physicTick", at = @At("TAIL"), remap = false)
    private void cgcmoverrider$afterPhysicTick(IProjectileProcessRuntime.TickContext tickContext,
                                               IGunProjectile iGunProjectile, Entity gunProjectile,
                                               CallbackInfo ci) {
        BulletBallisticsHandler.afterPhysicTick(tickContext, iGunProjectile, gunProjectile);
    }
}
