package dev.xcolorful.cgcmixin.overrider.core.skill;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.skill.context.SkillContext;
import dev.xcolorful.customgun.core.api.event.CustomEventType;
import dev.xcolorful.customgun.core.api.event.ICustomEvent;
import dev.xcolorful.customgun.core.api.event.ICustomEventHandler;
import dev.xcolorful.customgun.core.api.event.gun.GunEvent;
import dev.xcolorful.customgun.core.api.event.projectile.GunProjectileEvent;
import dev.xcolorful.customgun.core.api.event.projectile.ProjectileHitBlockEvent;
import dev.xcolorful.customgun.core.api.event.projectile.ProjectileHitEntityEvent;
import dev.xcolorful.customgun.core.api.event.projectile.ProjectileHitEntityFinishEvent;
import dev.xcolorful.customgun.core.api.event.projectile.ProjectileKillEntityEvent;
import dev.xcolorful.customgun.core.api.event.shooter.LivingShooterEvent;
import dev.xcolorful.customgun.core.api.event.shooter.ShooterDrawEvent;
import dev.xcolorful.customgun.core.api.event.shooter.ShooterFireEvent;
import dev.xcolorful.customgun.core.api.event.shooter.ShooterGunModifierCacheEvent;
import dev.xcolorful.customgun.core.api.event.shooter.ShooterInspectEvent;
import dev.xcolorful.customgun.core.api.event.shooter.ShooterMeleeEvent;
import dev.xcolorful.customgun.core.api.event.shooter.ShooterReloadEvent;
import dev.xcolorful.customgun.core.api.event.shooter.ShooterReloadFinishEvent;
import dev.xcolorful.customgun.core.api.item.gun.IGunGetter;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;

/**
 * 技能系统 CGC 自定义事件处理器：将射击、换弹、瞄准、切枪、近战、弹丸命中/击杀/gun modifier 缓存等
 * CGC 公开事件映射到技能触发器。
 */
@NeedHumanReview
@PureAiGenerated
public final class SkillCustomEventHandler implements ICustomEventHandler {

    static final SkillCustomEventHandler INSTANCE = new SkillCustomEventHandler();

    private SkillCustomEventHandler() {
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public String getEventHandlerName() {
        return "cgcmoverrider-skill-custom";
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void handleEvent(CustomEventType eventType, ICustomEvent event) {
        switch (eventType) {
            case SHOOTER_FIRE_EVENT -> {
                if (event instanceof ShooterFireEvent fire && fire.getLivingShooter() instanceof ServerPlayer player) {
                    SkillManager.trigger(TriggerType.ON_SHOOT, new SkillContext(player).setSourceEvent(event));
                }
            }
            case SHOOTER_SWITCH_AIM_EVENT -> {
                if (event instanceof dev.xcolorful.customgun.core.api.event.shooter.ShooterSwitchAimEvent aim
                        && aim.getLivingShooter() instanceof ServerPlayer player) {
                    SkillPlayerTracker.onAimEvent(player, aim.getIsAiming());
                }
            }
            case SHOOTER_RELOAD_EVENT -> {
                if (event instanceof ShooterReloadEvent reload
                        && !(reload instanceof ShooterReloadFinishEvent)
                        && reload.getLivingShooter() instanceof ServerPlayer player) {
                    SkillManager.trigger(TriggerType.ON_PRE_RELOAD, new SkillContext(player).setSourceEvent(event));
                }
            }
            case SHOOTER_RELOAD_FINISH_EVENT -> {
                if (event instanceof LivingShooterEvent reload && reload.getLivingShooter() instanceof ServerPlayer player) {
                    SkillManager.trigger(TriggerType.ON_POST_RELOAD, new SkillContext(player).setSourceEvent(event));
                }
            }
            case SHOOTER_SWITCH_FIRE_MODE_EVENT -> {
                if (event instanceof LivingShooterEvent switchMode
                        && switchMode.getLivingShooter() instanceof ServerPlayer player) {
                    SkillManager.trigger(TriggerType.ON_SWITCH_FIREMODE, new SkillContext(player).setSourceEvent(event));
                }
            }
            case SHOOTER_INSPECT_EVENT -> {
                if (event instanceof ShooterInspectEvent inspect
                        && inspect.getLivingShooter() instanceof ServerPlayer player) {
                    SkillManager.trigger(TriggerType.ON_INSPECT, new SkillContext(player).setSourceEvent(event));
                }
            }
            case SHOOTER_PREPARE_MELEE_EVENT -> {
                if (event instanceof ShooterMeleeEvent melee && melee.getLivingShooter() instanceof ServerPlayer player) {
                    SkillManager.trigger(TriggerType.ON_MELEE_ATTACK, new SkillContext(player).setSourceEvent(event));
                }
            }
            case SHOOTER_DRAW_EVENT -> {
                if (event instanceof ShooterDrawEvent draw && draw.getLivingShooter() instanceof ServerPlayer player) {
                    ItemStack current = draw.getCurrentItem();
                    if (!current.isEmpty() && IGunGetter.fromItemStack(current) != null) {
                        SkillManager.triggerReverse(TriggerType.ON_SWITCH_TO_GUN, new SkillContext(player));
                        SkillManager.trigger(TriggerType.ON_SWITCH_TO_GUN, new SkillContext(player));
                    } else {
                        SkillManager.triggerReverse(TriggerType.ON_SWITCH_TO_GUN, new SkillContext(player));
                    }
                }
            }
            case SHOOTER_GUN_MODIFIER_CACHE_EVENT -> {
                if (event instanceof ShooterGunModifierCacheEvent cache
                        && cache.getLivingShooter() instanceof ServerPlayer player) {
                    SkillPlayerTracker.onAttachmentCacheEvent(player);
                }
            }
            case PROJECTILE_HIT_ENTITY_EVENT -> {
                if (event instanceof ProjectileHitEntityEvent hit
                        && !(hit instanceof ProjectileKillEntityEvent)
                        && !(hit instanceof ProjectileHitEntityFinishEvent)) {
                    handleProjectileHitEntity(hit, false);
                }
            }
            case PROJECTILE_KILL_ENTITY_EVENT -> {
                if (event instanceof ProjectileKillEntityEvent kill) {
                    handleProjectileHitEntity(kill, true);
                }
            }
            case PROJECTILE_HIT_BLOCK_EVENT -> {
                if (event instanceof ProjectileHitBlockEvent block) {
                    ServerPlayer shooter = resolveShooter(block);
                    if (shooter != null) {
                        SkillManager.trigger(TriggerType.ON_HIT_BLOCK,
                                new SkillContext(shooter)
                                        .setBullet(block.getGunProjectile())
                                        .setBlockHitResult(block.getBlockHitResult())
                                        .setSourceEvent(block));
                    }
                }
            }
            default -> {
            }
        }
    }

    private static void handleProjectileHitEntity(ProjectileHitEntityEvent hit, boolean kill) {
        Entity projectile = hit.getGunProjectile();
        Entity victim = hit.context.getVictimEntity();
        if (victim == null) {
            victim = hit.getHitResult_VictimEntity();
        }
        Entity attacker = hit.context.getCausingEntity();
        if (attacker == null) {
            attacker = resolveOwner(projectile);
        }
        if (kill) {
            if (attacker instanceof ServerPlayer shooter) {
                SkillManager.trigger(TriggerType.ON_KILL_ENTITY, hitContext(shooter, victim, projectile, hit));
            }
            return;
        }
        if (attacker instanceof ServerPlayer shooter) {
            SkillContext context = hitContext(shooter, victim, projectile, hit);
            SkillManager.trigger(TriggerType.ON_HIT_ENTITY, context);
            applyModifiedBaseDamage(context, hit);
        }
        if (victim instanceof ServerPlayer victimPlayer) {
            SkillContext context = hitContext(victimPlayer, attacker, projectile, hit);
            SkillManager.trigger(TriggerType.ON_HIT_BY_TARGET, context);
            applyModifiedBaseDamage(context, hit);
        }
    }

    private static SkillContext hitContext(ServerPlayer self, Entity target, Entity projectile, ProjectileHitEntityEvent hit) {
        return new SkillContext(self)
                .setTarget(target)
                .setBullet(projectile)
                .setDamageSource(hit.context.getBulletDamage())
                .setDamageAmount(hit.context.getBaseDamage())
                .setSourceEvent(hit)
                .captureModifyBaseDamage(hit.context.getBaseDamage());
    }

    private static void applyModifiedBaseDamage(SkillContext context, ProjectileHitEntityEvent hit) {
        if (context.hasModifyBaseDamage()) {
            hit.context.setBaseDamage(context.getModifyBaseDamage());
        }
    }

    private static ServerPlayer resolveShooter(GunProjectileEvent event) {
        Entity owner = resolveOwner(event.getGunProjectile());
        return owner instanceof ServerPlayer player ? player : null;
    }

    private static Entity resolveOwner(Entity projectile) {
        if (projectile instanceof Projectile vanillaProjectile) {
            return vanillaProjectile.getOwner();
        }
        if (projectile instanceof LivingEntity living) {
            return living;
        }
        return null;
    }
}
