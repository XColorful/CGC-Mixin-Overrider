package dev.xcolorful.cgcmixin.overrider.client.render.hook;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.xcolorful.cgcmixin.overrider.CgcmOverrider;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.entity.IGunProjectile;
import dev.xcolorful.customgun.core.entity.projectile.GunProjectile;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.projectile.Projectile;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * F26 渲染覆盖钩子：弹药实体/子弹渲染与弹药粒子生成的扩展入口。
 * <p>
 * {@code beforeProjectileRender} 返回 {@code true} 可取消 CGC 原始弹药实体模型、曳光弹渲染并由扩展接管；
 * {@code beforeAmmoParticle} 返回 {@code true} 可跳过本次弹药粒子生成。
 * 配合 F20 / F23 / F32 的进一步联动，仅保留接口。
 */
@NeedHumanReview
@PureAiGenerated
public final class RenderOverrideHooks {

    @NeedHumanReview
    @PureAiGenerated
    public interface ProjectileRenderHook {
        @NeedHumanReview
        @PureAiGenerated
        default boolean beforeProjectileRender(GunProjectile projectile,
                                               float entityYaw,
                                               float partialTicks,
                                               PoseStack poseStack,
                                               MultiBufferSource bufferSource,
                                               int packedLight) {
            return false;
        }

        @NeedHumanReview
        @PureAiGenerated
        default void afterProjectileRender(GunProjectile projectile,
                                           float entityYaw,
                                           float partialTicks,
                                           PoseStack poseStack,
                                           MultiBufferSource bufferSource,
                                           int packedLight) {
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public interface AmmoParticleHook {
        @NeedHumanReview
        @PureAiGenerated
        default boolean beforeAmmoParticle(IGunProjectile gunProjectile, Projectile projectile) {
            return false;
        }
    }

    private static final List<ProjectileRenderHook> PROJECTILE_HOOKS = new CopyOnWriteArrayList<>();
    private static final List<AmmoParticleHook> AMMO_PARTICLE_HOOKS = new CopyOnWriteArrayList<>();
    private static final Set<Object> WARNED_HOOKS =
            Collections.synchronizedSet(Collections.newSetFromMap(new IdentityHashMap<>()));

    private RenderOverrideHooks() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void registerProjectileHook(ProjectileRenderHook hook) {
        PROJECTILE_HOOKS.add(hook);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean unregisterProjectileHook(ProjectileRenderHook hook) {
        return PROJECTILE_HOOKS.removeIf(entry -> entry == hook);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void registerAmmoParticleHook(AmmoParticleHook hook) {
        AMMO_PARTICLE_HOOKS.add(hook);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean unregisterAmmoParticleHook(AmmoParticleHook hook) {
        return AMMO_PARTICLE_HOOKS.removeIf(entry -> entry == hook);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean dispatchProjectileRenderBefore(GunProjectile projectile,
                                                         float entityYaw,
                                                         float partialTicks,
                                                         PoseStack poseStack,
                                                         MultiBufferSource bufferSource,
                                                         int packedLight) {
        boolean cancel = false;
        for (ProjectileRenderHook hook : PROJECTILE_HOOKS) {
            try {
                cancel |= hook.beforeProjectileRender(projectile, entityYaw, partialTicks,
                        poseStack, bufferSource, packedLight);
            } catch (RuntimeException error) {
                warnHook(hook, error);
            }
        }
        return cancel;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void dispatchProjectileRenderAfter(GunProjectile projectile,
                                                     float entityYaw,
                                                     float partialTicks,
                                                     PoseStack poseStack,
                                                     MultiBufferSource bufferSource,
                                                     int packedLight) {
        for (ProjectileRenderHook hook : PROJECTILE_HOOKS) {
            try {
                hook.afterProjectileRender(projectile, entityYaw, partialTicks,
                        poseStack, bufferSource, packedLight);
            } catch (RuntimeException error) {
                warnHook(hook, error);
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean dispatchAmmoParticle(IGunProjectile gunProjectile, Projectile projectile) {
        boolean cancel = false;
        for (AmmoParticleHook hook : AMMO_PARTICLE_HOOKS) {
            try {
                cancel |= hook.beforeAmmoParticle(gunProjectile, projectile);
            } catch (RuntimeException error) {
                warnHook(hook, error);
            }
        }
        return cancel;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void warnHook(Object hook, RuntimeException error) {
        if (WARNED_HOOKS.add(hook)) {
            CgcmOverrider.LOGGER.warn("[cgcmoverrider] Render override hook {} failed: {}",
                    hook.getClass().getName(), error.toString());
        }
    }
}
