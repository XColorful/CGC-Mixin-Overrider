package dev.xcolorful.cgcmixin.overrider.core.skill;

import dev.xcolorful.cgcmixin.overrider.core.ammo.GunAmmoSwitchEvent;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.bullet.BulletEvent;
import dev.xcolorful.cgcmixin.overrider.core.bullet.BulletTriggerType;
import dev.xcolorful.cgcmixin.overrider.core.event.OverriderEventBus;
import dev.xcolorful.cgcmixin.overrider.core.hook.HookEvent;
import dev.xcolorful.cgcmixin.overrider.core.hook.HookTriggerType;
import dev.xcolorful.cgcmixin.overrider.core.melee.MeleeHitEvent;
import dev.xcolorful.cgcmixin.overrider.core.melee.MeleeKillEvent;
import dev.xcolorful.cgcmixin.overrider.core.shield.ShieldEvent;
import dev.xcolorful.cgcmixin.overrider.core.shield.ShieldTriggerType;
import dev.xcolorful.cgcmixin.overrider.core.skill.context.SkillContext;
import dev.xcolorful.cgcmixin.overrider.core.state.LivingEntityCrawlSetEvent;
import dev.xcolorful.cgcmixin.overrider.core.state.LivingEntityZoomSetEvent;
import dev.xcolorful.cgcmixin.overrider.core.underbarrel.UnderBarrelSwitchEvent;
import dev.xcolorful.customgun.core.api.event.CustomEventType;
import dev.xcolorful.customgun.core.api.event.EventPriority;
import dev.xcolorful.customgun.core.api.event.EventType;
import dev.xcolorful.customgun.core.api.event.ICustomEventRegister;
import dev.xcolorful.customgun.core.api.event.IEventRegister;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

/**
 * 技能系统事件注册入口：注册 CGC 事件处理器、Overrider 事件总线监听，并覆写 SignalManager 的信号触发。
 */
@NeedHumanReview
@PureAiGenerated
public final class SkillEventHandlers {

    private static boolean registered;

    private SkillEventHandlers() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static synchronized void registerAll(IEventRegister register) {
        if (registered) {
            return;
        }
        registered = true;
        register.register(SkillEventHandler.INSTANCE, EventType.SERVER_TICK_EVENT);
        register.register(SkillEventHandler.INSTANCE, EventType.SERVER_PLAYER_TICK_EVENT, EventPriority.NORMAL, false);
        register.register(SkillEventHandler.INSTANCE, EventType.PLAYER_RESPAWN_EVENT);
        register.register(SkillEventHandler.INSTANCE, EventType.ENTITY_TRAVEL_DIMENSION_EVENT);
        register.register(SkillEventHandler.INSTANCE, EventType.LIVING_HURT_EVENT);
        register.register(SkillEventHandler.INSTANCE, EventType.LIVING_DEATH_EVENT);
        register.register(SkillEventHandler.INSTANCE, EventType.LIVING_ATTACK_EVENT);
        register.register(SkillEventHandler.INSTANCE, EventType.ADD_SERVER_RELOAD_LISTENER_EVENT);

        if (register instanceof ICustomEventRegister custom) {
            custom.register(SkillCustomEventHandler.INSTANCE, CustomEventType.SHOOTER_FIRE_EVENT);
            custom.register(SkillCustomEventHandler.INSTANCE, CustomEventType.SHOOTER_SWITCH_AIM_EVENT);
            custom.register(SkillCustomEventHandler.INSTANCE, CustomEventType.SHOOTER_RELOAD_EVENT);
            custom.register(SkillCustomEventHandler.INSTANCE, CustomEventType.SHOOTER_RELOAD_FINISH_EVENT);
            custom.register(SkillCustomEventHandler.INSTANCE, CustomEventType.SHOOTER_SWITCH_FIRE_MODE_EVENT);
            custom.register(SkillCustomEventHandler.INSTANCE, CustomEventType.SHOOTER_INSPECT_EVENT);
            custom.register(SkillCustomEventHandler.INSTANCE, CustomEventType.SHOOTER_PREPARE_MELEE_EVENT);
            custom.register(SkillCustomEventHandler.INSTANCE, CustomEventType.SHOOTER_DRAW_EVENT);
            custom.register(SkillCustomEventHandler.INSTANCE, CustomEventType.SHOOTER_GUN_MODIFIER_CACHE_EVENT);
            custom.register(SkillCustomEventHandler.INSTANCE, CustomEventType.PROJECTILE_HIT_ENTITY_EVENT);
            custom.register(SkillCustomEventHandler.INSTANCE, CustomEventType.PROJECTILE_KILL_ENTITY_EVENT);
            custom.register(SkillCustomEventHandler.INSTANCE, CustomEventType.PROJECTILE_HIT_BLOCK_EVENT);
        }
        registerBusListeners();
    }

    private static void registerBusListeners() {
        OverriderEventBus.subscribe(BulletEvent.class, SkillEventHandlers::onBulletEvent);
        OverriderEventBus.subscribe(HookEvent.class, SkillEventHandlers::onHookEvent);
        OverriderEventBus.subscribe(ShieldEvent.class, SkillEventHandlers::onShieldEvent);
        OverriderEventBus.subscribe(GunAmmoSwitchEvent.class, event ->
                SkillManager.trigger(TriggerType.ON_SWITCH_AMMO, new SkillContext(event.player()).setSourceEvent(event)));
        OverriderEventBus.subscribe(UnderBarrelSwitchEvent.class, SkillEventHandlers::onUnderBarrelSwitch);
        OverriderEventBus.subscribe(LivingEntityCrawlSetEvent.class, event -> {
            if (event.getEntity() instanceof ServerPlayer player) {
                if (event.isCrawling()) {
                    SkillManager.trigger(TriggerType.ON_CRAWL, new SkillContext(player).setSourceEvent(event));
                } else {
                    SkillManager.triggerReverse(TriggerType.ON_CRAWL, new SkillContext(player).setSourceEvent(event));
                }
            }
        });
        OverriderEventBus.subscribe(LivingEntityZoomSetEvent.class, event -> {
            if (event.getEntity() instanceof ServerPlayer player) {
                SkillManager.trigger(TriggerType.ON_ZOOM_CHANGE,
                        new SkillContext(player).setZoom(event.getZoomNumber()).setSourceEvent(event));
                if (dev.xcolorful.cgcmixin.overrider.core.action.ActionLockManager.shouldCancel(player,
                        dev.xcolorful.cgcmixin.overrider.core.action.ActionLockAction.ZOOM)) {
                    event.setCanceled(true);
                }
            }
        });
        OverriderEventBus.subscribe(MeleeHitEvent.class, event -> {
            if (event.getUser() instanceof ServerPlayer player) {
                SkillContext context = new SkillContext(player).setTarget(event.getTarget())
                        .setDamageAmount(event.getDamage()).setSourceEvent(event)
                        .captureModifyBaseDamage(event.getDamage());
                SkillManager.trigger(TriggerType.ON_MELEE_HIT, context);
                event.setDamage(context.hasModifyBaseDamage()
                        ? context.getModifyBaseDamage() : context.getDamageAmount());
            }
        });
        OverriderEventBus.subscribe(MeleeKillEvent.class, event -> {
            if (event.getUser() instanceof ServerPlayer player) {
                SkillManager.trigger(TriggerType.ON_MELEE_KILL, new SkillContext(player)
                        .setTarget(event.getTarget()).setDamageAmount(event.getDamage()).setSourceEvent(event));
            }
        });
    }

    private static void onBulletEvent(BulletEvent event) {
        ServerPlayer shooter = resolveShooter(event.getCausingEntity(), event.getBullet());
        if (shooter == null) {
            return;
        }
        TriggerType type = switch (event.getTriggerType()) {
            case ON_BULLET_SPAWN -> TriggerType.ON_BULLET_SPAWN;
            case ON_BULLET_DISCARD -> TriggerType.ON_BULLET_DISCARD;
            case ON_BULLET_PENETRATE -> TriggerType.ON_BULLET_PENETRATE;
            case ON_BULLET_DEFLECT -> TriggerType.ON_BULLET_DEFLECT;
            case ON_BULLET_EXPLOSION_HURT -> TriggerType.ON_BULLET_EXPLOSION_HIT_ENTITY;
            case ON_BULLET_EXPLOSION_KILL -> TriggerType.ON_BULLET_EXPLOSION_KILL_ENTITY;
        };
        SkillContext context = new SkillContext(shooter)
                .setBullet(event.getBullet())
                .setTarget(event.getVictimEntity())
                .setBlockHitResult(event.getBlockHitResult())
                .setDamageSource(event.getDamageSource())
                .setDamageAmount(event.getDamageAmount())
                .setSourceEvent(event);
        SkillManager.trigger(type, context);
        if (event.getTriggerType() == BulletTriggerType.ON_BULLET_EXPLOSION_HURT) {
            event.setDamageAmount(context.getDamageAmount());
            if (Boolean.TRUE.equals(context.getBlocked())) {
                event.setCanceled(true);
            }
        }
    }

    private static void onHookEvent(HookEvent event) {
        if (!(event.getFrom() instanceof ServerPlayer player)) {
            return;
        }
        TriggerType type = TriggerType.fromString(event.getTriggerType().name());
        if (type == null) {
            return;
        }
        SkillContext context = new SkillContext(player)
                .setTarget(event.getToEntity())
                .setBlockHitResult(event.getBlockHitResult())
                .setBullet(event.getBullet())
                .setSourceEvent(event);
        SkillManager.trigger(type, context);
    }

    private static void onShieldEvent(ShieldEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        TriggerType type = TriggerType.fromString(event.getTriggerType().name());
        if (type == null) {
            return;
        }
        SkillContext context = new SkillContext(player)
                .setTarget(event.getSource() == null ? null : event.getSource().getEntity())
                .setDamageSource(event.getSource())
                .setDamageAmount(event.getDamageAmount())
                .setBlocked(event.isBlocked())
                .setBlockingFactor(event.getBlockingFactor())
                .setSourceEvent(event);
        SkillManager.trigger(type, context);
        if (context.getBlocked() != null) {
            event.setBlocked(context.getBlocked());
        }
        event.setBlockingFactor(context.getBlockingFactor());
        if (context.getDamageAmount() != event.getDamageAmount()) {
            event.setDamageAmount(context.getDamageAmount());
        }
    }

    private static void onUnderBarrelSwitch(UnderBarrelSwitchEvent event) {
        SkillContext context = new SkillContext(event.player()).setSourceEvent(event);
        if (event.usingUnderBarrel()) {
            SkillManager.triggerReverse(TriggerType.ON_SWITCH_TO_GUN, context);
            SkillManager.trigger(TriggerType.ON_SWITCH_TO_UNDER_BARREL, context);
        } else {
            SkillManager.triggerReverse(TriggerType.ON_SWITCH_TO_UNDER_BARREL, context);
            SkillManager.trigger(TriggerType.ON_SWITCH_TO_GUN, context);
        }
    }

    private static @Nullable ServerPlayer resolveShooter(@Nullable Entity causingEntity, Entity bullet) {
        if (causingEntity instanceof ServerPlayer player) {
            return player;
        }
        if (bullet instanceof net.minecraft.world.entity.projectile.Projectile projectile
                && projectile.getOwner() instanceof ServerPlayer player) {
            return player;
        }
        return null;
    }
}
