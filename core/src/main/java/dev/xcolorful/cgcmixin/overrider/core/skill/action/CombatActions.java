package dev.xcolorful.cgcmixin.overrider.core.skill.action;

import dev.xcolorful.cgcmixin.overrider.core.action.ActionLockAction;
import dev.xcolorful.cgcmixin.overrider.core.action.ActionLockManager;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.blind.BlindManager;
import dev.xcolorful.cgcmixin.overrider.core.bullet.BulletEvent;
import dev.xcolorful.cgcmixin.overrider.core.bullet.BulletRuntimeStates;
import dev.xcolorful.cgcmixin.overrider.core.bullet.BulletTriggerType;
import dev.xcolorful.cgcmixin.overrider.core.dash.DashManager;
import dev.xcolorful.cgcmixin.overrider.core.dash.DashMode;
import dev.xcolorful.cgcmixin.overrider.core.dash.DashSpec;
import dev.xcolorful.cgcmixin.overrider.core.event.OverriderEventBus;
import dev.xcolorful.cgcmixin.overrider.core.extras.BulletExtraHolder;
import dev.xcolorful.cgcmixin.overrider.core.extras.Extras;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtrasNbt;
import dev.xcolorful.cgcmixin.overrider.core.hud.HudManager;
import dev.xcolorful.cgcmixin.overrider.core.missile.MissileManager;
import dev.xcolorful.cgcmixin.overrider.core.rotation.ForceRotationSpec;
import dev.xcolorful.cgcmixin.overrider.core.rotation.RotationManager;
import dev.xcolorful.cgcmixin.overrider.core.rotation.RotationSpec;
import dev.xcolorful.cgcmixin.overrider.core.shield.ShieldManager;
import dev.xcolorful.cgcmixin.overrider.core.skill.Skill;
import dev.xcolorful.cgcmixin.overrider.core.skill.TriggerType;
import dev.xcolorful.cgcmixin.overrider.core.skill.context.SkillContext;
import dev.xcolorful.cgcmixin.overrider.core.skill.expression.ExpressionData;
import dev.xcolorful.cgcmixin.overrider.core.skill.expression.SelectorData;
import dev.xcolorful.cgcmixin.overrider.core.skill.expression.SelectorInstance;
import dev.xcolorful.cgcmixin.overrider.core.skill.yaml.YamlNode;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.core.api.entity.ILivingShooter;
import dev.xcolorful.customgun.core.api.entity.ShooterProperty;
import dev.xcolorful.customgun.core.api.entity.shooter.ILivingShooterGetter;
import dev.xcolorful.customgun.core.api.entity.IGunProjectile;
import dev.xcolorful.customgun.core.api.entity.projectile.IGunProjectileGetter;
import dev.xcolorful.customgun.core.api.resource.ResourceApi;
import dev.xcolorful.customgun.core.api.resource.ResourceTag;
import dev.xcolorful.customgun.core.entity.projectile.GunProjectile;
import dev.xcolorful.customgun.core.init.registry.ModDamageTypes;
import dev.xcolorful.customgun.core.init.registry.ModEntities;
import dev.xcolorful.customgun.core.resource.data.data.GunData;
import dev.xcolorful.customgun.core.resource.data.data.gun._BulletData;
import dev.xcolorful.customgun.core.resource.instance.data.GunIndexInstance;
import dev.xcolorful.customgun.core.sound.SoundManager;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * F14 战斗/运动/状态类技能动作：Dash / ForceRotation / ForceFire / CancelAction /
 * DisableItem / FlashEmitter / Frostbite / Hurt / Ignite / GenerateBullet。
 */
@NeedHumanReview
@PureAiGenerated
public final class CombatActions {

    private CombatActions() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static final class Dash implements Action {
        private final DashMode mode;
        private final ExpressionData yaw;
        private final ExpressionData pitch;
        private final ExpressionData speed;
        private final ExpressionData drag;
        private final boolean applyEnvironmentModifiers;
        private final ExpressionData impactDamage;
        private final ExpressionData selfImpactDamage;
        private final String damageType;
        private final SelectorData selector;
        private final int delay;

        public Dash(@Nullable YamlNode config) {
            String modeText = ActionSupport.stringField(config, "mode", "omni_directional");
            DashMode parsedMode = DashMode.fromString(modeText);
            this.mode = parsedMode == null ? DashMode.OMNI_DIRECTIONAL : parsedMode;
            this.yaw = ExpressionData.fromYaml(ActionSupport.field(config, "yaw"));
            this.pitch = ExpressionData.fromYaml(ActionSupport.field(config, "pitch"));
            this.speed = ExpressionData.fromYaml(ActionSupport.field(config, "speed"));
            this.drag = ExpressionData.fromYaml(ActionSupport.field(config, "drag"));
            this.applyEnvironmentModifiers = ActionSupport.boolField(config, "applyEnvironmentModifiers", false);
            this.impactDamage = ExpressionData.fromYaml(ActionSupport.field(config, "impactDamage"));
            this.selfImpactDamage = ExpressionData.fromYaml(ActionSupport.field(config, "selfImpactDamage"));
            this.damageType = ActionSupport.stringField(config, "damageType", "minecraft:in_wall");
            this.selector = ActionSupport.selector(config, "selector");
            this.delay = ActionSupport.intField(config, "delay", 0);
        }

        @Override
        @NeedHumanReview
        @PureAiGenerated
        public int getDelay() {
            return this.delay;
        }

        @Override
        @NeedHumanReview
        @PureAiGenerated
        public void execute(Skill skill, SkillContext context) {
            ResourceLocation parsedDamageType = ResourceLocation.tryParse(this.damageType);
            if (parsedDamageType == null) {
                parsedDamageType = CustomGun.getMcRegistry().createResourceLocation("minecraft:in_wall");
            }
            ExpressionInstanceHolder values = new ExpressionInstanceHolder(this.yaw, this.pitch, this.speed,
                    this.drag, this.impactDamage, this.selfImpactDamage).prepare(context);
            SelectorInstance selectorInstance = new SelectorInstance(this.selector);
            selectorInstance.prepare(context);
            for (Entity target : selectorInstance.getTargets(context)) {
                if (!(target instanceof LivingEntity living)) {
                    continue;
                }
                float yaw = (float) values.value(0, context, target).asDouble();
                float pitch = (float) values.value(1, context, target).asDouble();
                double speed = values.value(2, context, target).asDouble();
                double drag = values.value(3, context, target).asDouble();
                float impact = (float) values.value(4, context, target).asDouble();
                float selfImpact = (float) values.value(5, context, target).asDouble();
                Vec3 direction = DashManager.getDashDirection(this.mode, yaw,
                        this.mode == DashMode.OMNI_DIRECTIONAL ? pitch : 0.0f);
                DashManager.startDash(living, new DashSpec(this.mode, direction, speed, drag, 0, 0,
                        this.applyEnvironmentModifiers, parsedDamageType, impact, selfImpact));
            }
        }
    }

    /**
     * 表达式实例缓存辅助，避免每个动作重复编写 6 次表达式准备代码。
     */
    @NeedHumanReview
    @PureAiGenerated
    private static final class ExpressionInstanceHolder {
        private final List<ExpressionData> data;
        private List<dev.xcolorful.cgcmixin.overrider.core.skill.expression.ExpressionInstance> instances = List.of();

        private ExpressionInstanceHolder(ExpressionData... data) {
            this.data = List.of(data);
        }

        @NeedHumanReview
        @PureAiGenerated
        private ExpressionInstanceHolder prepare(SkillContext context) {
            this.instances = ExpressionData.createList(this.data, context);
            return this;
        }

        @NeedHumanReview
        @PureAiGenerated
        private dev.xcolorful.cgcmixin.overrider.core.skill.expression.ExpressionValue value(
                int index, SkillContext context, @Nullable Entity target) {
            return this.instances.get(index).get(context, target);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static final class ForceRotation implements Action {
        private final float yaw;
        private final float pitch;
        private final boolean relative;
        private final SelectorData selector;
        private final int delay;

        public ForceRotation(@Nullable YamlNode config) {
            this.yaw = ActionSupport.floatField(config, "yaw", 0.0f);
            this.pitch = ActionSupport.floatField(config, "pitch", 0.0f);
            this.relative = ActionSupport.boolField(config, "relative", false);
            this.selector = ActionSupport.selector(config, "selector");
            this.delay = ActionSupport.intField(config, "delay", 0);
        }

        @Override
        @NeedHumanReview
        @PureAiGenerated
        public int getDelay() {
            return this.delay;
        }

        @Override
        @NeedHumanReview
        @PureAiGenerated
        public void execute(Skill skill, SkillContext context) {
            SelectorInstance selectorInstance = new SelectorInstance(this.selector);
            selectorInstance.prepare(context);
            for (Entity target : selectorInstance.getTargets(context)) {
                if (target instanceof ServerPlayer player) {
                    RotationManager.forceRotation(player, ForceRotationSpec.instant(this.yaw, this.pitch, this.relative));
                }
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static final class ForceFire implements Action {
        @NeedHumanReview
        @PureAiGenerated
        public enum Mode {
            SHOOT,
            MELEE_ATTACK
        }

        private final Mode mode;
        private final boolean triggerAnimation;
        private final SelectorData selector;
        private final int delay;
        private boolean warnedAnimation;

        public ForceFire(@Nullable YamlNode config) {
            Mode parsed = ActionSupport.parseEnum(Mode.class, ActionSupport.stringField(config, "mode", "shoot"));
            this.mode = parsed == null ? Mode.SHOOT : parsed;
            this.triggerAnimation = ActionSupport.boolField(config, "triggerAnimation", true);
            this.selector = ActionSupport.selector(config, "selector");
            this.delay = ActionSupport.intField(config, "delay", 0);
        }

        @Override
        @NeedHumanReview
        @PureAiGenerated
        public int getDelay() {
            return this.delay;
        }

        @Override
        @NeedHumanReview
        @PureAiGenerated
        public void execute(Skill skill, SkillContext context) {
            if (!this.triggerAnimation && !this.warnedAnimation) {
                this.warnedAnimation = true;
                CustomGun.LOGGER.warn("[cgcmoverrider] ForceFire triggerAnimation=false cannot suppress CGC animation; using normal fire path");
            }
            SelectorInstance selectorInstance = new SelectorInstance(this.selector);
            selectorInstance.prepare(context);
            for (Entity target : selectorInstance.getTargets(context)) {
                if (!(target instanceof ServerPlayer player)) {
                    continue;
                }
                ILivingShooter shooter = ILivingShooterGetter.cgc$fromLivingEntity(player);
                if (this.mode == Mode.MELEE_ATTACK) {
                    shooter.cgc$melee();
                } else {
                    ShooterProperty property = shooter.cgc$getShooterProperty();
                    long fromBase = System.currentTimeMillis() - property.serverBaseTimestamp;
                    shooter.cgc$shoot(() -> player.getXRot(), () -> player.getYRot(), fromBase, 0.0f);
                }
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static final class CancelAction implements Action {
        private final ActionLockAction action;
        private final @Nullable Integer duration;
        private final @Nullable TriggerType status;
        private final @Nullable String identifier;
        private final boolean remove;
        private final SelectorData selector;
        private final int delay;
        private final @Nullable RotationSpec rotation;

        public CancelAction(@Nullable YamlNode config) {
            String actionName = ActionSupport.stringField(config, "action", "");
            ActionLockAction parsed = ActionLockAction.fromName(actionName);
            if (parsed == null) {
                throw new IllegalArgumentException("Unknown CancelAction action '" + actionName + "'");
            }
            this.action = parsed;
            YamlNode durationNode = ActionSupport.field(config, "duration");
            this.duration = durationNode == null ? Integer.valueOf(1) : (durationNode.isNull() ? null : Integer.valueOf(durationNode.asInt(1)));
            String statusText = ActionSupport.stringOrNull(config, "status");
            this.status = statusText == null || statusText.isBlank() ? null : TriggerType.fromString(statusText);
            this.identifier = ActionSupport.stringOrNull(config, "identifier");
            this.remove = ActionSupport.boolField(config, "remove", false);
            this.selector = ActionSupport.selector(config, "selector");
            this.delay = ActionSupport.intField(config, "delay", 0);
            this.rotation = parseRotation(ActionSupport.field(config, "rotation"));
            if (this.rotation != null && this.action != ActionLockAction.ROTATE) {
                throw new IllegalArgumentException("CancelAction rotation is only valid for Rotate");
            }
        }

        @NeedHumanReview
        @PureAiGenerated
        private static @Nullable RotationSpec parseRotation(@Nullable YamlNode node) {
            if (node == null || node.isNull()) {
                return null;
            }
            if (!node.isMap()) {
                throw new IllegalArgumentException("CancelAction rotation must be a map");
            }
            double yawMin = ActionSupport.doubleField(node, "yawMin", -180.0);
            double yawMax = ActionSupport.doubleField(node, "yawMax", 180.0);
            double pitchMin = ActionSupport.doubleField(node, "pitchMin", -90.0);
            double pitchMax = ActionSupport.doubleField(node, "pitchMax", 90.0);
            String yawReference = ActionSupport.stringField(node, "yawReference", "CURRENT").toUpperCase(Locale.ROOT);
            String pitchReference = ActionSupport.stringField(node, "pitchReference", "HORIZONTAL").toUpperCase(Locale.ROOT);
            double yawCenter = ActionSupport.doubleField(node, "yawCenter", 0.0);
            double pitchCenter = ActionSupport.doubleField(node, "pitchCenter", 0.0);
            boolean releaseOnMove = ActionSupport.boolField(node, "releaseOnMove", false);
            boolean releaseOnPoseChange = ActionSupport.boolField(node, "releaseOnPoseChange", false);
            boolean releaseOnItemChange = ActionSupport.boolField(node, "releaseOnItemChange", false);
            return new RotationSpec(yawMin, yawMax, pitchMin, pitchMax, yawReference, pitchReference,
                    yawCenter, pitchCenter, releaseOnMove, releaseOnPoseChange, releaseOnItemChange);
        }

        @Override
        @NeedHumanReview
        @PureAiGenerated
        public int getDelay() {
            return this.delay;
        }

        @Override
        @NeedHumanReview
        @PureAiGenerated
        public void execute(Skill skill, SkillContext context) {
            String sourceIdentifier = this.identifier != null ? this.identifier
                    : "cgcmoverrider_anon_" + Integer.toHexString(System.identityHashCode(this));
            SelectorInstance selectorInstance = new SelectorInstance(this.selector);
            selectorInstance.prepare(context);
            List<Entity> targets = selectorInstance.getTargets(context);
            if (this.action == ActionLockAction.ROTATE) {
                if (handleRotation(targets, sourceIdentifier)) {
                    return;
                }
            }
            for (Entity target : targets) {
                if (!(target instanceof ServerPlayer player)) {
                    continue;
                }
                if (this.status != null) {
                    if (this.remove) {
                        ActionLockManager.removeCancel(player, this.action, this.status.name(), sourceIdentifier);
                    } else {
                        ActionLockManager.cancelAction(player, this.action, this.status.name(), sourceIdentifier);
                    }
                } else if (this.duration != null) {
                    if (this.remove) {
                        ActionLockManager.removeCancel(player, this.action, sourceIdentifier);
                    } else if (this.duration >= 0) {
                        ActionLockManager.cancelAction(player, this.action, this.duration, sourceIdentifier);
                    }
                }
            }
        }

        @NeedHumanReview
        @PureAiGenerated
        private boolean handleRotation(List<Entity> targets, String sourceIdentifier) {
            if (this.status == null && this.duration == null) {
                return this.rotation != null;
            }
            if (this.status == null && !this.remove && this.duration != null && this.duration < 0) {
                return this.rotation != null;
            }
            boolean consumed = this.rotation != null && !this.remove
                    && !(this.status == null && this.duration != null && this.duration == 0);
            boolean removeLimit = this.rotation == null || this.remove
                    || (this.status == null && this.duration != null && this.duration == 0);
            for (Entity target : targets) {
                if (!(target instanceof ServerPlayer player)) {
                    continue;
                }
                if (removeLimit) {
                    if (this.status == null) {
                        RotationManager.removeLimit(player, sourceIdentifier);
                    } else {
                        RotationManager.removeStatusLimit(player, this.status.name(), sourceIdentifier);
                    }
                    continue;
                }
                if (this.status == null) {
                    RotationManager.applyLimit(player, this.rotation, this.duration == null ? 0 : this.duration, sourceIdentifier);
                } else if (ActionLockManager.hasStatus(player, this.status.name())) {
                    RotationManager.applyStatusLimit(player, this.rotation, this.status.name(), sourceIdentifier);
                }
            }
            return consumed;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static final class DisableItem implements Action {
        private final ExpressionData time;
        private final SelectorData selector;
        private final int delay;

        public DisableItem(@Nullable YamlNode config) {
            YamlNode timeNode = ActionSupport.field(config, "time");
            this.time = timeNode == null ? ExpressionData.of("100") : ExpressionData.fromYaml(timeNode);
            this.selector = ActionSupport.selector(config, "selector");
            this.delay = ActionSupport.intField(config, "delay", 0);
        }

        @Override
        @NeedHumanReview
        @PureAiGenerated
        public int getDelay() {
            return this.delay;
        }

        @Override
        @NeedHumanReview
        @PureAiGenerated
        public void execute(Skill skill, SkillContext context) {
            SelectorInstance selectorInstance = new SelectorInstance(this.selector);
            selectorInstance.prepare(context);
            var expression = this.time.create(context);
            for (Entity target : selectorInstance.getTargets(context)) {
                if (!(target instanceof ServerPlayer player)) {
                    continue;
                }
                int ticks = (int) expression.get(context, player).asDouble();
                if (ticks > 0) {
                    player.getCooldowns().addCooldown(player.getMainHandItem().getItem(), ticks);
                }
                if (ShieldManager.getShield(player) != null) {
                    dev.xcolorful.cgcmixin.overrider.core.skill.SkillManager.trigger(
                            TriggerType.ON_SHIELD_DISABLED, new SkillContext(player));
                }
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static final class FlashEmitter implements Action {
        private final int duration;
        private final int fadeIn;
        private final int fadeOut;
        private final int strength;
        private final SelectorData selector;
        private final int delay;

        public FlashEmitter(@Nullable YamlNode config) {
            this.duration = ActionSupport.intField(config, "duration", 100);
            this.fadeIn = ActionSupport.intField(config, "fadeIn", 4);
            this.fadeOut = ActionSupport.intField(config, "fadeOut", 20);
            this.strength = ActionSupport.intField(config, "strength", 100);
            this.selector = ActionSupport.selector(config, "selector");
            this.delay = ActionSupport.intField(config, "delay", 0);
        }

        @Override
        @NeedHumanReview
        @PureAiGenerated
        public int getDelay() {
            return this.delay;
        }

        @Override
        @NeedHumanReview
        @PureAiGenerated
        public void execute(Skill skill, SkillContext context) {
            SelectorInstance selectorInstance = new SelectorInstance(this.selector);
            selectorInstance.prepare(context);
            for (Entity target : selectorInstance.getTargets(context)) {
                if (target instanceof ServerPlayer player) {
                    HudManager.sendFlash(player, this.duration * 50L, this.fadeIn * 50L,
                            this.fadeOut * 50L, this.strength);
                } else if (target instanceof Mob mob) {
                    mob.setTarget(null);
                    mob.getSensing().tick();
                    BlindManager.setBlindTime(mob, this.duration);
                }
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static final class Frostbite implements Action {
        private final int time;
        private final boolean cancelWalk;
        private final boolean cancelJump;
        private final boolean cancelRotation;
        private final boolean showOverlay;
        private final SelectorData selector;
        private final int delay;

        public Frostbite(@Nullable YamlNode config) {
            this.time = ActionSupport.intField(config, "time", 0);
            this.cancelWalk = ActionSupport.boolField(config, "cancelWalk", true);
            this.cancelJump = ActionSupport.boolField(config, "cancelJump", true);
            this.cancelRotation = ActionSupport.boolField(config, "cancelRotation", true);
            this.showOverlay = ActionSupport.boolField(config, "showOverlay", true);
            this.selector = ActionSupport.selector(config, "selector");
            this.delay = ActionSupport.intField(config, "delay", 0);
        }

        @Override
        @NeedHumanReview
        @PureAiGenerated
        public int getDelay() {
            return this.delay;
        }

        @Override
        @NeedHumanReview
        @PureAiGenerated
        public void execute(Skill skill, SkillContext context) {
            SelectorInstance selectorInstance = new SelectorInstance(this.selector);
            selectorInstance.prepare(context);
            for (Entity target : selectorInstance.getTargets(context)) {
                if (!(target instanceof ServerPlayer player)) {
                    continue;
                }
                String identifier = UUID.randomUUID().toString();
                if (this.cancelWalk) {
                    ActionLockManager.cancelAction(player, ActionLockAction.WALK, this.time, identifier);
                }
                if (this.cancelJump) {
                    ActionLockManager.cancelAction(player, ActionLockAction.JUMP, this.time, identifier);
                }
                if (this.cancelRotation) {
                    ActionLockManager.cancelAction(player, ActionLockAction.ROTATE, this.time, identifier);
                }
                if (this.showOverlay) {
                    HudManager.sendFrostbite(player, this.time);
                }
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static final class Hurt implements Action {
        @NeedHumanReview
        @PureAiGenerated
        public enum Modifier {
            VALUE,
            PERCENTAGE
        }

        private final String type;
        private final Modifier modifier;
        private final ExpressionData amount;
        private final @Nullable String cooldownGroup;
        private final int cooldown;
        private final SelectorData indirectFrom;
        private final SelectorData directFrom;
        private final SelectorData selector;
        private final int delay;

        public Hurt(@Nullable YamlNode config) {
            this.type = ActionSupport.stringField(config, "type", "tacz:bullet");
            Modifier parsed = ActionSupport.parseEnum(Modifier.class, ActionSupport.stringField(config, "modifier", "value"));
            this.modifier = parsed == null ? Modifier.VALUE : parsed;
            YamlNode amountNode = ActionSupport.field(config, "amount");
            this.amount = amountNode == null ? ExpressionData.of("1.0") : ExpressionData.fromYaml(amountNode);
            this.cooldownGroup = ActionSupport.stringOrNull(config, "cooldownGroup");
            this.cooldown = ActionSupport.intField(config, "cooldown", 0);
            this.indirectFrom = ActionSupport.selector(config, "indirectFrom");
            this.directFrom = ActionSupport.selector(config, "directFrom");
            this.selector = ActionSupport.selector(config, "selector");
            this.delay = ActionSupport.intField(config, "delay", 0);
        }

        @Override
        @NeedHumanReview
        @PureAiGenerated
        public int getDelay() {
            return this.delay;
        }

        @Override
        @NeedHumanReview
        @PureAiGenerated
        public void execute(Skill skill, SkillContext context) {
            SelectorInstance selectorInstance = new SelectorInstance(this.selector);
            selectorInstance.prepare(context);
            SelectorInstance directInstance = new SelectorInstance(this.directFrom);
            directInstance.prepare(context);
            SelectorInstance indirectInstance = new SelectorInstance(this.indirectFrom);
            indirectInstance.prepare(context);
            var amountInstance = this.amount.create(context);
            ResourceLocation parsedType = ResourceLocation.tryParse(this.type);
            for (Entity target : selectorInstance.getTargets(context)) {
                if (this.cooldownGroup != null
                        && !HurtCooldownManager.tryAcquire(target, this.cooldownGroup, this.cooldown)) {
                    continue;
                }
                var registry = target.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE);
                var holder = parsedType == null ? null
                        : registry.getHolder(ResourceKey.create(Registries.DAMAGE_TYPE, parsedType)).orElse(null);
                if (holder == null) {
                    holder = registry.getHolder(ModDamageTypes.BULLET)
                            .orElseGet(() -> registry.getHolderOrThrow(ModDamageTypes.BULLET));
                }
                DamageSource source = new DamageSource(holder, directInstance.getTarget(context),
                        indirectInstance.getTarget(context));
                float parsedAmount = (float) amountInstance.get(context, target).asDouble();
                float damage = this.modifier == Modifier.VALUE ? parsedAmount
                        : Math.max(0.0f, parsedAmount * (target instanceof LivingEntity living ? living.getHealth() : 0.0f));
                target.hurt(source, damage);
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static final class Ignite implements Action {
        private final int time;
        private final float extraDamage;
        private final SelectorData selector;
        private final int delay;

        public Ignite(@Nullable YamlNode config) {
            this.time = ActionSupport.intField(config, "time", 0);
            this.extraDamage = ActionSupport.floatField(config, "extraDamage", 0.0f);
            this.selector = ActionSupport.selector(config, "selector");
            this.delay = ActionSupport.intField(config, "delay", 0);
        }

        @Override
        @NeedHumanReview
        @PureAiGenerated
        public int getDelay() {
            return this.delay;
        }

        @Override
        @NeedHumanReview
        @PureAiGenerated
        public void execute(Skill skill, SkillContext context) {
            SelectorInstance selectorInstance = new SelectorInstance(this.selector);
            selectorInstance.prepare(context);
            for (Entity target : selectorInstance.getTargets(context)) {
                target.setRemainingFireTicks(this.time);
                IgniteManager.setExtraDamage(target, this.extraDamage);
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static final class GenerateBullet implements Action {
        private final String gunId;
        private final SelectorData shooter;
        private final String x;
        private final String y;
        private final String z;
        private final String yaw;
        private final String pitch;
        private final String inaccuracy;
        private final boolean isTracer;
        private final boolean bypassSpawnTrigger;
        private final int soundDistance;
        private final boolean silenceSound;
        private final boolean setLockingTarget;
        private final SelectorData missileTarget;
        private final boolean isTV;
        private final @Nullable List<String> args;
        private final int delay;

        public GenerateBullet(@Nullable YamlNode config) {
            this.gunId = ActionSupport.stringField(config, "gunId", "");
            this.shooter = ActionSupport.selector(config, "shooter");
            this.x = ActionSupport.stringField(config, "x", "");
            this.y = ActionSupport.stringField(config, "y", "");
            this.z = ActionSupport.stringField(config, "z", "");
            this.yaw = ActionSupport.stringField(config, "yaw", "");
            this.pitch = ActionSupport.stringField(config, "pitch", "");
            this.inaccuracy = ActionSupport.stringField(config, "inaccuracy", "");
            this.isTracer = ActionSupport.boolField(config, "isTracer", false);
            this.bypassSpawnTrigger = ActionSupport.boolField(config, "bypassSpawnTrigger", false);
            this.soundDistance = ActionSupport.intField(config, "soundDistance", 0);
            this.silenceSound = ActionSupport.boolField(config, "silenceSound", false);
            this.setLockingTarget = ActionSupport.boolField(config, "setLockingTarget", false);
            this.missileTarget = ActionSupport.selector(config, "missileTarget");
            this.isTV = ActionSupport.boolField(config, "isTV", false);
            this.args = ActionSupport.stringListOrNull(config, "args");
            this.delay = ActionSupport.intField(config, "delay", 0);
        }

        @Override
        @NeedHumanReview
        @PureAiGenerated
        public int getDelay() {
            return this.delay;
        }

        @Override
        @NeedHumanReview
        @PureAiGenerated
        public void execute(Skill skill, SkillContext context) {
            ResourceLocation gunId = ResourceLocation.tryParse(this.gunId);
            if (gunId == null) {
                CustomGun.LOGGER.warn("[cgcmoverrider] GenerateBullet invalid gunId '{}'", this.gunId);
                return;
            }
            GunIndexInstance gunIndex = ResourceApi.getGunIndexInstance(gunId);
            if (gunIndex == null) {
                CustomGun.LOGGER.warn("[cgcmoverrider] GenerateBullet unknown gun '{}'", this.gunId);
                return;
            }
            GunData gunData = gunIndex.getGunData();
            _BulletData bulletData = gunData.getBulletData();
            SelectorInstance shooterSelector = new SelectorInstance(this.shooter);
            shooterSelector.prepare(context);
            SelectorInstance missileSelector = new SelectorInstance(this.missileTarget);
            missileSelector.prepare(context);
            ResourceLocation displayLocation = gunIndex.getPojo().getDisplayIndexLocation();
            if (displayLocation == null) {
                displayLocation = ResourceTag.NULL_LOCATION;
            }
            ResourceLocation ammoLocation = gunData.getAmmoLocation();
            if (ammoLocation == null) {
                ammoLocation = ResourceTag.NULL_LOCATION;
            }
            for (Entity target : shooterSelector.getTargets(context)) {
                if (!(target instanceof LivingEntity living)) {
                    continue;
                }
                if (!(target.level() instanceof ServerLevel level)) {
                    continue;
                }
                if (this.setLockingTarget) {
                    if (!(target instanceof ServerPlayer player)) {
                        continue;
                    }
                    MissileManager.setLockingTargetBuffer(player, missileSelector.getTarget(context));
                }
                if (this.isTV) {
                    if (!(target instanceof ServerPlayer player)) {
                        continue;
                    }
                    if (!MissileManager.beginTvGuidance(player)) {
                        continue;
                    }
                }
                double posX = parseDoubleOr(ActionSupport.parseArgs(this.x, this.args, context, target), 0.0);
                double posY = parseDoubleOr(ActionSupport.parseArgs(this.y, this.args, context, target), 0.0);
                double posZ = parseDoubleOr(ActionSupport.parseArgs(this.z, this.args, context, target), 0.0);
                float yawValue = (float) parseDoubleOr(ActionSupport.parseArgs(this.yaw, this.args, context, target), 0.0);
                float pitchValue = (float) parseDoubleOr(ActionSupport.parseArgs(this.pitch, this.args, context, target), 0.0);
                float inaccuracyValue = (float) parseDoubleOr(ActionSupport.parseArgs(this.inaccuracy, this.args, context, target), 0.0);
                float speed = Mth.clamp(bulletData.getBulletSpeed() / 20.0f, 0.0f, Float.MAX_VALUE);
                Vec3 spawnPos = new Vec3(posX, posY, posZ);
                // 以 null 射手构造，避免将射手主手配件/脚本修饰带入直接生成的子弹；
                // 构造完成后再写入 owner，保持与上游使用 gunData.bulletData 基础数据的行为一致。
                GunProjectile projectile = GunProjectile.create(ModEntities.GUN_PROJECTILE.get(), level,
                        spawnPos, null, gunId, displayLocation, ammoLocation);
                projectile.setOwner(living);
                IGunProjectile iGunProjectile = IGunProjectileGetter.fromGunProjectile(projectile);
                if (iGunProjectile == null) {
                    continue;
                }
                projectile.setPos(posX, posY, posZ);
                iGunProjectile.setShootPos(projectile, spawnPos);
                iGunProjectile.setIsTracer(projectile, this.isTracer);
                float spread = dev.xcolorful.customgun.core.projectile.physics.ProjectilePhysicsManager.VANILLA_SPREAD_SCALE
                        * inaccuracyValue;
                var random = living.getRandom();
                Vec2 spreadOffset = new Vec2((float) random.triangle(0.0, spread), (float) random.triangle(0.0, spread));
                iGunProjectile.shootFromRotation(living, projectile, pitchValue, yawValue, 0.0f, speed, spreadOffset);
                level.addFreshEntity(projectile);
                if (this.soundDistance > 0) {
                    String soundType = this.silenceSound ? SoundManager.SILENCE_3P_SOUND : SoundManager.SHOOT_3P_SOUND;
                    SoundManager.sendSoundToNearby(living, this.soundDistance, gunId, displayLocation,
                            soundType, 0.8f, 0.9f + random.nextFloat() * 0.125f);
                }
                BulletExtraHolder extras = Extras.getBulletExtras(bulletData);
                int penetration = extras == null ? 0 : extras.penetration();
                BulletRuntimeStates.markSpawnEventFired(projectile, penetration);
                if (!this.bypassSpawnTrigger) {
                    OverriderEventBus.post(new BulletEvent(BulletTriggerType.ON_BULLET_SPAWN, projectile,
                            null, null, living, null, 0.0f));
                }
            }
        }

        @NeedHumanReview
        @PureAiGenerated
        private static double parseDoubleOr(String text, double fallback) {
            if (text == null || text.isBlank()) {
                return fallback;
            }
            try {
                return Double.parseDouble(text.trim());
            } catch (NumberFormatException ignored) {
                return fallback;
            }
        }
    }
}
