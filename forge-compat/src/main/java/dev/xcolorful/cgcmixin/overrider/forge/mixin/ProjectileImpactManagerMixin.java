package dev.xcolorful.cgcmixin.overrider.forge.mixin;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.bullet.BulletBallisticsHandler;
import dev.xcolorful.customgun.core.api.entity.IGunProjectile;
import dev.xcolorful.customgun.core.projectile.impact.ProjectileImpactManager;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 通过重定向 CGC 默认方块命中弹孔的 {@code ServerLevel#sendParticles} 调用，应用子弹
 * {@code extras.render_normal_bullet_hole} 开关（对应上游 {@code redirectSendParticles}）。
 * <p>
 * 穿透与偏转弹孔由 {@link BulletBallisticsHandler} 自行发送并单独受
 * {@code render_penetration_bullet_hole} / {@code render_deflection_bullet_hole} 控制。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = ProjectileImpactManager.class)
public abstract class ProjectileImpactManagerMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Redirect(method = "cgc$onProjectileImpact(Lnet/minecraft/world/phys/BlockHitResult;Ldev/xcolorful/customgun/core/api/entity/IGunProjectile;Lnet/minecraft/world/entity/Entity;)Z",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;sendParticles(Lnet/minecraft/core/particles/ParticleOptions;DDDIDDDD)I"))
    private static int cgcmoverrider$toggleNormalBulletHole(ServerLevel level, ParticleOptions particle,
                                                           double x, double y, double z, int count,
                                                           double xOffset, double yOffset, double zOffset,
                                                           double speed,
                                                           BlockHitResult blockHitResult,
                                                           IGunProjectile iGunProjectile,
                                                           Entity gunProjectile) {
        if (!BulletBallisticsHandler.shouldRenderNormalBulletHole(iGunProjectile, gunProjectile)) {
            return 0;
        }
        return level.sendParticles(particle, x, y, z, count, xOffset, yOffset, zOffset, speed);
    }
}
