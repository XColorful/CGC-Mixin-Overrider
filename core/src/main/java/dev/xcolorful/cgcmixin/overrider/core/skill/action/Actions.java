package dev.xcolorful.cgcmixin.overrider.core.skill.action;

import com.mojang.brigadier.ParseResults;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtrasNbt;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunKeys;
import dev.xcolorful.cgcmixin.overrider.core.melee.MeleeHitEvent;
import dev.xcolorful.cgcmixin.overrider.core.missile.MissileManager;
import dev.xcolorful.cgcmixin.overrider.core.network.message.skill.S2CMessageSudoAction;
import dev.xcolorful.cgcmixin.overrider.core.signal.SignalManager;
import dev.xcolorful.cgcmixin.overrider.core.skill.DefinitionScope;
import dev.xcolorful.cgcmixin.overrider.core.skill.Skill;
import dev.xcolorful.cgcmixin.overrider.core.skill.SkillManager;
import dev.xcolorful.cgcmixin.overrider.core.skill.SkillScheduler;
import dev.xcolorful.cgcmixin.overrider.core.skill.condition.Conditions;
import dev.xcolorful.cgcmixin.overrider.core.skill.condition.SkillCondition;
import dev.xcolorful.cgcmixin.overrider.core.skill.context.SkillContext;
import dev.xcolorful.cgcmixin.overrider.core.skill.expression.ExpressionData;
import dev.xcolorful.cgcmixin.overrider.core.skill.expression.ExpressionHelper;
import dev.xcolorful.cgcmixin.overrider.core.skill.expression.ExpressionInstance;
import dev.xcolorful.cgcmixin.overrider.core.skill.expression.ExpressionValue;
import dev.xcolorful.cgcmixin.overrider.core.skill.expression.SelectorData;
import dev.xcolorful.cgcmixin.overrider.core.skill.expression.SelectorInstance;
import dev.xcolorful.cgcmixin.overrider.core.skill.expression.Variables;
import dev.xcolorful.cgcmixin.overrider.core.skill.yaml.YamlNode;
import dev.xcolorful.cgcmixin.overrider.core.storage.DataStorage;
import dev.xcolorful.cgcmixin.overrider.core.storage.DataType;
import dev.xcolorful.cgcmixin.overrider.core.storage.FloatScoreData;
import dev.xcolorful.cgcmixin.overrider.core.storage.StringScoreData;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.core.api.entity.IGunProjectile;
import dev.xcolorful.customgun.core.api.entity.ShootState;
import dev.xcolorful.customgun.core.api.entity.projectile.IGunProjectileGetter;
import dev.xcolorful.customgun.core.api.event.projectile.ProjectileHitEntityEvent;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.gun.IGunGetter;
import dev.xcolorful.customgun.core.resource.data.data.gun.bullet._ExplosionData;
import dev.xcolorful.cgcmixin.overrider.core.util.SendUtils;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.Score;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * F12/F14 技能动作库与 YAML 动作解析器（对应上游 {@code config/action}）。
 * <p>
 * 注册全部 F14 动作类型；{@link UnsupportedAction} 仅用于未知动作类型并输出告警。
 * F19/F21/F23/F26 等尚未接入子系统的动作保留解析与注册，执行时记录限制告警。
 */
@NeedHumanReview
@PureAiGenerated
public final class Actions {

    static {
        ActionManager.register("TriggerSignal", TriggerSignal::new);
        ActionManager.register("Message", Message::new);
        ActionManager.register("RunCommand", RunCommand::new);
        ActionManager.register("Modify", ModifyAction::new);
        ActionManager.register("CancelSkill", CancelSkill::new);
        ActionManager.register("Chain", Chain::new);
        ActionManager.register("ChainAction", Chain::new);
        ActionManager.register("Branch", Branch::new);
        ActionManager.register("Timer", Timer::new);

        ActionManager.register("Animation", DisplayActions.Animation::new);
        ActionManager.register("CancelAction", CombatActions.CancelAction::new);
        ActionManager.register("CustomDisplay", DisplayActions.CustomDisplay::new);
        ActionManager.register("Dash", CombatActions.Dash::new);
        ActionManager.register("DisableItem", CombatActions.DisableItem::new);
        ActionManager.register("Effect", WorldActions.Effect::new);
        ActionManager.register("FlashEmitter", CombatActions.FlashEmitter::new);
        ActionManager.register("ForceFire", CombatActions.ForceFire::new);
        ActionManager.register("ForceRotation", CombatActions.ForceRotation::new);
        ActionManager.register("Frostbite", CombatActions.Frostbite::new);
        ActionManager.register("GenerateBullet", CombatActions.GenerateBullet::new);
        ActionManager.register("Hurt", CombatActions.Hurt::new);
        ActionManager.register("Ignite", CombatActions.Ignite::new);
        ActionManager.register("InvalidateCache", DisplayActions.InvalidateCache::new);
        ActionManager.register("MythicMobsSkill", WorldActions.MythicMobsSkill::new);
        ActionManager.register("NBTEdit", WorldActions.NBTEdit::new);
        ActionManager.register("ParticleEmitter", WorldActions.ParticleEmitter::new);
        ActionManager.register("ParticleUpdate", WorldActions.ParticleUpdate::new);
        ActionManager.register("RenderUtil", DisplayActions.RenderUtil::new);
        ActionManager.register("SetAmmoType", WorldActions.SetAmmoType::new);
        ActionManager.register("SetAttachment", WorldActions.SetAttachment::new);
        ActionManager.register("SetCamera", DisplayActions.SetCamera::new);
        ActionManager.register("SetHUD", DisplayActions.SetHUD::new);
        ActionManager.register("SetLockingPos", WorldActions.SetLockingPos::new);
        ActionManager.register("SetLockingTarget", WorldActions.SetLockingTarget::new);
        ActionManager.register("SetSurfaceCamera", WorldActions.SetSurfaceCamera::new);
        ActionManager.register("SetTexture", WorldActions.SetTexture::new);
        ActionManager.register("Shake", DisplayActions.Shake::new);
        ActionManager.register("Sound", DisplayActions.Sound::new);
        ActionManager.register("SudoAction", DisplayActions.SudoAction::new);
        ActionManager.register("Summon", WorldActions.Summon::new);
    }

    private Actions() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void applyModifyParameter(Entity target, String name, double value, @Nullable SkillContext context) {
        ModifyAction.Parameter.applyParameter(name, target, value, context);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static List<Action> parseList(@Nullable List<YamlNode> nodes) {
        if (nodes == null || nodes.isEmpty()) {
            return Collections.emptyList();
        }
        List<Action> result = new ArrayList<>(nodes.size());
        for (YamlNode node : nodes) {
            result.add(parseNode(node));
        }
        return result;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Action parseNode(YamlNode node) {
        if (node == null || !node.isMap()) {
            throw new IllegalArgumentException("Action entry must be a map");
        }
        Map<String, YamlNode> map = node.asMap();
        String typeName;
        YamlNode config;
        if (map.containsKey("type") || map.containsKey("Type")) {
            YamlNode typeNode = map.containsKey("type") ? map.get("type") : map.get("Type");
            typeName = typeNode.asString();
            config = node;
        } else if (map.size() == 1) {
            Map.Entry<String, YamlNode> entry = map.entrySet().iterator().next();
            typeName = entry.getKey();
            config = entry.getValue();
        } else {
            throw new IllegalArgumentException("Action entry must contain a type or exactly one action name");
        }
        return ActionManager.create(typeName, config);
    }

    private static @Nullable YamlNode field(@Nullable YamlNode node, String key) {
        if (node == null || !node.isMap()) {
            return null;
        }
        YamlNode exact = node.get(key);
        return exact != null ? exact : node.getIgnoreCase(key);
    }

    private static int intField(@Nullable YamlNode node, String key, int fallback) {
        YamlNode value = field(node, key);
        return value == null ? fallback : value.asInt(fallback);
    }

    private static boolean boolField(@Nullable YamlNode node, String key, boolean fallback) {
        YamlNode value = field(node, key);
        return value == null ? fallback : value.asBoolean(fallback);
    }

    private static String stringField(@Nullable YamlNode node, String key, String fallback) {
        YamlNode value = field(node, key);
        return value == null ? fallback : value.asString(fallback);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static final class TriggerSignal implements Action {
        private final String signal;
        private final int duration;
        private final int delay;

        TriggerSignal(@Nullable YamlNode config) {
            this.signal = stringField(config, "signal", "");
            this.duration = intField(config, "duration", 20);
            this.delay = intField(config, "delay", 0);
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
            if (!this.signal.isEmpty()) {
                SignalManager.dispatchSignal(this.signal, this.duration);
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public enum MessageType {
        CHAT,
        ACTIONBAR,
        TITLE,
        SUBTITLE;

        @NeedHumanReview
        @PureAiGenerated
        public static MessageType fromString(String value) {
            try {
                return valueOf(value.trim().toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException ignored) {
                return CHAT;
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static final class Message implements Action {
        private final MessageType type;
        private final String message;
        private final int fadeIn;
        private final int stay;
        private final int fadeOut;
        private final boolean rawJsonText;
        private final boolean expression;
        private final SelectorData selector;
        private final int delay;

        Message(@Nullable YamlNode config) {
            this.type = MessageType.fromString(stringField(config, "type", "CHAT"));
            this.message = stringField(config, "message", "");
            this.fadeIn = intField(config, "fadeIn", 0);
            this.stay = intField(config, "stay", 20);
            this.fadeOut = intField(config, "fadeOut", 0);
            this.rawJsonText = boolField(config, "isRawJsonText", false);
            this.expression = boolField(config, "isExpression", false);
            this.selector = SelectorData.orDefault(SelectorData.fromYaml(field(config, "selector")), SelectorData.SELF);
            this.delay = intField(config, "delay", 0);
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
            SelectorInstance instance = new SelectorInstance(this.selector);
            instance.prepare(context);
            for (Entity target : instance.getTargets(context)) {
                String rendered = this.expression
                        ? ExpressionHelper.evaluate(this.message, context, target, null, Map.of()).asString()
                        : this.message;
                Component component;
                if (this.rawJsonText) {
                    Component parsed = Component.Serializer.fromJsonLenient(rendered);
                    component = parsed != null ? parsed : Component.literal(rendered);
                } else {
                    component = Component.literal(rendered);
                }
                switch (this.type) {
                    case CHAT -> target.sendSystemMessage(component);
                    case ACTIONBAR -> {
                        if (target instanceof ServerPlayer player) {
                            player.sendSystemMessage(component, true);
                        }
                    }
                    case TITLE -> {
                        if (target instanceof ServerPlayer player) {
                            player.connection.send(new ClientboundSetTitlesAnimationPacket(this.fadeIn, this.stay, this.fadeOut));
                            player.connection.send(new ClientboundSetTitleTextPacket(component));
                        }
                    }
                    case SUBTITLE -> {
                        if (target instanceof ServerPlayer player) {
                            player.connection.send(new ClientboundSetSubtitleTextPacket(component));
                        }
                    }
                }
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static final class RunCommand implements Action {
        private final List<String> commands;
        private final @Nullable List<Action> succeeded;
        private final @Nullable List<Action> failed;
        private final int permission;
        private final SelectorData selector;
        private final List<ExpressionData> args;
        private final int delay;

        RunCommand(@Nullable YamlNode config) {
            List<String> parsedCommands = new ArrayList<>();
            String single = stringField(config, "command", "");
            if (!single.isEmpty()) {
                parsedCommands.add(single);
            }
            YamlNode commandsNode = field(config, "commands");
            if (commandsNode != null && commandsNode.isList()) {
                for (YamlNode entry : commandsNode.asList()) {
                    parsedCommands.add(entry.asString());
                }
            }
            this.commands = parsedCommands;
            YamlNode succeededNode = field(config, "succeeded");
            this.succeeded = succeededNode == null || succeededNode.isNull() ? null : parseList(succeededNode.asList());
            YamlNode failedNode = field(config, "failed");
            this.failed = failedNode == null || failedNode.isNull() ? null : parseList(failedNode.asList());
            this.permission = intField(config, "permission", 4);
            this.selector = SelectorData.orDefault(SelectorData.fromYaml(field(config, "selector")), SelectorData.SELF);
            List<ExpressionData> parsedArgs = new ArrayList<>();
            YamlNode argsNode = field(config, "args");
            if (argsNode != null && argsNode.isList()) {
                for (YamlNode arg : argsNode.asList()) {
                    parsedArgs.add(ExpressionData.fromYaml(arg));
                }
            }
            this.args = parsedArgs;
            this.delay = intField(config, "delay", 0);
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
            List<ExpressionInstance> argInstances = ExpressionData.createList(this.args, context);
            MinecraftServer server = context.getSelf().getServer();
            for (Entity target : selectorInstance.getTargets(context)) {
                for (String command : this.commands) {
                    String baseCommand = ExpressionHelper.parseNew(command, argInstances, context, target);
                    if (baseCommand == null) {
                        continue;
                    }
                    CommandSourceStack source = server.createCommandSourceStack()
                            .withEntity(target)
                            .withSuppressedOutput()
                            .withPermission(this.permission);
                    ParseResults<CommandSourceStack> parseResults = server.getCommands().getDispatcher().parse(baseCommand, source);
                    int result = server.getCommands().performCommand(parseResults, baseCommand);
                    List<Action> followUp = result > 0 ? this.succeeded : this.failed;
                    if (followUp != null) {
                        for (Action action : followUp) {
                            ActionManager.performAction(action, skill, context);
                        }
                    }
                }
            }
        }
    }

    /**
     * 参数修改动作（对应上游 {@code Modify}）：覆盖 Damage、实体/枪械/子弹状态、枪械扩展键与
     * VarFloat_/VarString_/Var_ 持久化变量；未知参数与只读内置变量记录告警。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static final class ModifyAction implements Action {
        private static final UUID MOVEMENT_SPEED_MODIFIER_UUID =
                UUID.fromString("0aa62249-9247-4d11-968a-6aa04c97fd8b");

        private final List<Parameter> parameters;
        private final int delay;

        ModifyAction(@Nullable YamlNode config) {
            List<Parameter> parsed = new ArrayList<>();
            YamlNode paramsNode = field(config, "params");
            if (paramsNode != null && paramsNode.isList()) {
                for (YamlNode paramNode : paramsNode.asList()) {
                    parsed.add(Parameter.parse(paramNode));
                }
            }
            this.parameters = parsed;
            this.delay = intField(config, "delay", 0);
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
            for (Parameter parameter : this.parameters) {
                try {
                    parameter.execute(skill, context);
                } catch (RuntimeException exception) {
                    CustomGun.LOGGER.warn("[cgcmoverrider] Modify parameter '{}' failed in skill '{}'",
                            parameter.name, skill.getConfig().getName(), exception);
                }
            }
        }

        @NeedHumanReview
        @PureAiGenerated
        public static final class Parameter {
            private final String name;
            private final String action;
            private final SelectorData selector;
            private final ExpressionData expression;
            private final @Nullable List<String> entities;

            Parameter(String name, String action, SelectorData selector, ExpressionData expression,
                      @Nullable List<String> entities) {
                this.name = name;
                this.action = action;
                this.selector = selector;
                this.expression = expression;
                this.entities = entities;
            }

            @NeedHumanReview
            @PureAiGenerated
            static Parameter parse(YamlNode node) {
                if (node == null || !node.isMap()) {
                    throw new IllegalArgumentException("Modify parameter must be a map");
                }
                String name = stringField(node, "name", "");
                if (name.isEmpty()) {
                    throw new IllegalArgumentException("Modify parameter requires name");
                }
                String action = stringField(node, "action", "set");
                if (!"set".equalsIgnoreCase(action)
                        && !("reset".equalsIgnoreCase(action) && "Damage".equals(name))) {
                    throw new IllegalArgumentException("Unknown Modify action " + action
                            + " (only Damage supports reset)");
                }
                SelectorData selector = SelectorData.orDefault(SelectorData.fromYaml(field(node, "selector")), SelectorData.SELF);
                ExpressionData expression = ExpressionData.fromYaml(field(node, "expression"));
                YamlNode entitiesNode = field(node, "entities");
                List<String> entities = null;
                if (entitiesNode != null && !entitiesNode.isNull()) {
                    if (!entitiesNode.isList()) {
                        throw new IllegalArgumentException("Modify entities must be a list");
                    }
                    entities = new ArrayList<>();
                    for (YamlNode item : entitiesNode.asList()) {
                        entities.add(item.asString());
                    }
                }
                return new Parameter(name, action.toLowerCase(Locale.ROOT), selector, expression, entities);
            }

            @NeedHumanReview
            @PureAiGenerated
            void execute(Skill skill, SkillContext context) {
                SelectorInstance selectorInstance = new SelectorInstance(this.selector);
                selectorInstance.prepare(context);
                ExpressionInstance expressionInstance = this.expression.create(context);
                for (Entity target : selectorInstance.getTargets(context)) {
                    ExpressionValue value = expressionInstance.get(context, target);
                    applyParameter(this.name, this.action, target, value, context, this.entities);
                }
            }

            /**
             * 兼容 F11 脚本 API 的数值入口：等价于 action=set 且无实体类型过滤。
             */
            @NeedHumanReview
            @PureAiGenerated
            static void applyParameter(String name, Entity target, double value, @Nullable SkillContext context) {
                applyParameter(name, "set", target, ExpressionValue.of(value), context, null);
            }

            @NeedHumanReview
            @PureAiGenerated
            static void applyParameter(String name, String action, Entity target, ExpressionValue value,
                                       @Nullable SkillContext context, @Nullable List<String> entityTypes) {
                double numberValue = value.asDouble();
                switch (name) {
                    case "Damage" -> applyDamage(action, value, context, entityTypes);
                    case "HP" -> {
                        if (target instanceof LivingEntity living) {
                            living.setHealth((float) numberValue);
                        }
                    }
                    case "MaxHP" -> {
                        if (target instanceof LivingEntity living) {
                            var attribute = living.getAttribute(Attributes.MAX_HEALTH);
                            if (attribute != null) {
                                attribute.setBaseValue(numberValue);
                            }
                        }
                    }
                    case "Hunger" -> {
                        if (target instanceof ServerPlayer player) {
                            player.getFoodData().setFoodLevel((int) numberValue);
                        }
                    }
                    case "DeltaSpeed" -> {
                        Vec3 movement = target.getDeltaMovement();
                        target.hasImpulse = true;
                        Vec3 delta = movement.lengthSqr() < 1.0e-12 ? Vec3.ZERO : movement.normalize().scale(numberValue);
                        target.setDeltaMovement(delta);
                        if (target instanceof ServerPlayer player) {
                            SendUtils.sendMessageToPlayer(player,
                                    S2CMessageSudoAction.velocity(delta.x, delta.y, delta.z));
                        }
                    }
                    case "AmmoCount" -> {
                        if (target instanceof LivingEntity living) {
                            ItemStack gunItem = living.getMainHandItem();
                            @Nullable IGun iGun = IGunGetter.fromItemStack(gunItem);
                            if (iGun != null) {
                                iGun.setMagAmmoCount(gunItem, (int) numberValue);
                                broadcast(living);
                            }
                        }
                    }
                    case "RPMModifier", "ReloadTimeModifier", "AimTimeModifier", "DrawTimeModifier",
                            "BoltTimeModifier", "JumpSpreadModifier" -> {
                        if (target instanceof LivingEntity living) {
                            setGunFloat(living, gunFloatKey(name), (float) numberValue);
                        }
                    }
                    case "AllRecoilModifier", "StandRecoilModifier", "MoveRecoilModifier",
                            "SneakRecoilModifier", "LieRecoilModifier", "AimRecoilModifier" -> {
                        if (target instanceof LivingEntity living) {
                            String key = GunKeys.getRecoilKey(stateForModifier(name));
                            setGunFloat(living, key, (float) numberValue);
                        }
                    }
                    case "AllSpreadModifier", "StandSpreadModifier", "MoveSpreadModifier",
                            "SneakSpreadModifier", "LieSpreadModifier", "AimSpreadModifier" -> {
                        if (target instanceof LivingEntity living) {
                            String key = GunKeys.getSpreadKey(stateForModifier(name));
                            setGunFloat(living, key, (float) numberValue);
                        }
                    }
                    case "GunNightVision" -> {
                        if (target instanceof LivingEntity living) {
                            setGunBooleanNullable(living, GunKeys.OVERRIDE_NIGHT_VISION,
                                    optionalBoolean(numberValue));
                        }
                    }
                    case "GunThermalImaging" -> {
                        if (target instanceof LivingEntity living) {
                            setGunBooleanNullable(living, GunKeys.OVERRIDE_THERMAL_IMAGING,
                                    optionalBoolean(numberValue));
                        }
                    }
                    case "GunMonochrome" -> {
                        if (target instanceof LivingEntity living) {
                            setGunBooleanNullable(living, GunKeys.OVERRIDE_MONOCHROME,
                                    optionalBoolean(numberValue));
                        }
                    }
                    case "GunFlightProfileType" -> {
                        if (target instanceof LivingEntity living) {
                            ItemStack gunItem = living.getMainHandItem();
                            if (IGunGetter.fromItemStack(gunItem) != null) {
                                GunExtrasNbt.setMissileFlightProfileType(gunItem, (int) numberValue);
                                broadcast(living);
                            }
                        }
                    }
                    case "GunEnforcingSimpleLocking" -> {
                        if (target instanceof LivingEntity living) {
                            ItemStack gunItem = living.getMainHandItem();
                            if (IGunGetter.fromItemStack(gunItem) != null) {
                                GunExtrasNbt.setEnforcingSimpleLocking(gunItem, numberValue != 0.0);
                                broadcast(living);
                            }
                        }
                    }
                    case "GunBulletAmount" -> {
                        if (target instanceof LivingEntity living) {
                            ItemStack gunItem = living.getMainHandItem();
                            if (IGunGetter.fromItemStack(gunItem) != null) {
                                int intValue = (int) numberValue;
                                GunExtrasNbt.setOverrideBulletAmount(gunItem, intValue < 0 ? null : intValue);
                                broadcast(living);
                            }
                        }
                    }
                    case "GunShieldBlockingPower" -> {
                        if (target instanceof LivingEntity living) {
                            ItemStack gunItem = living.getMainHandItem();
                            if (IGunGetter.fromItemStack(gunItem) != null) {
                                if (numberValue < 0.0) {
                                    GunExtrasNbt.removeGunKey(gunItem, GunKeys.OVERRIDE_BLOCKING_POWER);
                                } else {
                                    GunExtrasNbt.setGunFloat(gunItem, GunKeys.OVERRIDE_BLOCKING_POWER,
                                            (float) numberValue);
                                }
                                broadcast(living);
                            }
                        }
                    }
                    case "BulletLife" -> {
                        Entity bullet = context == null ? null : context.getBullet();
                        if (bullet != null) {
                            bullet.tickCount = (int) numberValue;
                        }
                    }
                    case "BulletSpeed" -> {
                        Entity bullet = context == null ? null : context.getBullet();
                        IGunProjectile projectile = IGunProjectileGetter.fromEntity(bullet);
                        if (bullet != null && projectile != null) {
                            projectile.setBulletSpeed(bullet, (float) numberValue);
                        }
                    }
                    case "BulletDeltaSpeed" -> {
                        Entity bullet = context == null ? null : context.getBullet();
                        if (bullet != null) {
                            Vec3 movement = bullet.getDeltaMovement();
                            bullet.setDeltaMovement(movement.lengthSqr() < 1.0e-12
                                    ? Vec3.ZERO : movement.normalize().scale(numberValue));
                        }
                    }
                    case "BulletGravity" -> {
                        Entity bullet = context == null ? null : context.getBullet();
                        IGunProjectile projectile = IGunProjectileGetter.fromEntity(bullet);
                        if (bullet != null && projectile != null) {
                            projectile.setGravity(bullet, (float) numberValue);
                        }
                    }
                    case "BulletFriction" -> {
                        Entity bullet = context == null ? null : context.getBullet();
                        IGunProjectile projectile = IGunProjectileGetter.fromEntity(bullet);
                        if (bullet != null && projectile != null) {
                            projectile.setFriction(bullet, (float) numberValue);
                        }
                    }
                    case "BulletExplosion" -> {
                        Entity bullet = context == null ? null : context.getBullet();
                        _ExplosionData explosion = explosionData(bullet);
                        if (explosion != null) {
                            explosion.setEnableExplode(numberValue != 0.0);
                        }
                    }
                    case "BulletExplosionDamage" -> {
                        Entity bullet = context == null ? null : context.getBullet();
                        _ExplosionData explosion = explosionData(bullet);
                        if (explosion != null) {
                            explosion.setExplodeDamage((float) numberValue);
                        }
                    }
                    case "BulletExplosionRadius" -> {
                        Entity bullet = context == null ? null : context.getBullet();
                        _ExplosionData explosion = explosionData(bullet);
                        if (explosion != null) {
                            explosion.setExplodeScale((float) numberValue);
                        }
                    }
                    case "BulletExplosionDelay" -> {
                        Entity bullet = context == null ? null : context.getBullet();
                        _ExplosionData explosion = explosionData(bullet);
                        if (explosion != null) {
                            // 上游 explosionDelayCount = value * 20 tick；CGC 以 maxDelaySeconds * 20 换算，
                            // 因此这里直接把秒值写入 maxDelaySeconds。
                            explosion.setMaxDelaySeconds((float) numberValue);
                        }
                    }
                    case "BulletFlightProfileType" -> {
                        Entity bullet = context == null ? null : context.getBullet();
                        if (bullet != null && !MissileManager.setBulletFlightProfileType(bullet, (int) numberValue)) {
                            CustomGun.LOGGER.warn("[cgcmoverrider] Modify BulletFlightProfileType invalid index {}",
                                    (int) numberValue);
                        }
                    }
                    case "MovementSpeed" -> {
                        if (target instanceof LivingEntity living) {
                            var attribute = living.getAttribute(Attributes.MOVEMENT_SPEED);
                            if (attribute != null) {
                                attribute.removeModifier(MOVEMENT_SPEED_MODIFIER_UUID);
                                attribute.addTransientModifier(new AttributeModifier(
                                        MOVEMENT_SPEED_MODIFIER_UUID, "cgcmoverrider_modify",
                                        numberValue, AttributeModifier.Operation.MULTIPLY_BASE));
                            }
                        }
                    }
                    case "Locking" -> {
                        if (target instanceof ServerPlayer player) {
                            Entity lockingTarget = player.level().getEntity((int) numberValue);
                            MissileManager.setLockingTargetState(player, lockingTarget);
                        }
                    }
                    case "LockingTime" -> {
                        if (target instanceof ServerPlayer player) {
                            int lockingTime = Math.max(0, (int) numberValue);
                            MissileManager.setLockingTimeState(player, lockingTime);
                            SendUtils.sendMessageToPlayer(player, S2CMessageSudoAction.of(
                                    S2CMessageSudoAction.Action.BIND_CURRENT_LOCKING_TIME, lockingTime));
                        }
                    }
                    case "CurrentDurabilityDamage" -> {
                        if (target instanceof LivingEntity living) {
                            ItemStack gunItem = living.getMainHandItem();
                            if (IGunGetter.fromItemStack(gunItem) != null) {
                                GunExtrasNbt.setDurabilityDamage(gunItem, (int) numberValue);
                                broadcast(living);
                            }
                        }
                    }
                    case "IsBlocked" -> {
                        if (context != null) {
                            context.setBlocked((int) numberValue == 1);
                        }
                    }
                    case "BlockingFactor" -> {
                        if (context != null) {
                            context.setBlockingFactor((float) numberValue);
                        }
                    }
                    default -> applyVariable(name, target, value);
                }
            }

            @NeedHumanReview
            @PureAiGenerated
            private static void applyDamage(String action, ExpressionValue value,
                                            @Nullable SkillContext context, @Nullable List<String> entityTypes) {
                if (context == null || context.getSourceEvent() == null) {
                    return;
                }
                if (entityTypes != null && !entityTypes.isEmpty()) {
                    if (!passesEntityFilter(entityTypes, context)) {
                        return;
                    }
                }
                if ("set".equalsIgnoreCase(action)) {
                    context.setModifyBaseDamage((float) value.asDouble());
                } else {
                    context.resetModifyBaseDamage();
                }
            }

            @NeedHumanReview
            @PureAiGenerated
            private static boolean passesEntityFilter(List<String> entityTypes, SkillContext context) {
                Object sourceEvent = context.getSourceEvent();
                Entity checked;
                if (sourceEvent instanceof ProjectileHitEntityEvent hit) {
                    Entity victim = hit.context.getVictimEntity();
                    if (victim == null) {
                        victim = hit.getHitResult_VictimEntity();
                    }
                    checked = victim == context.getSelf() ? context.getSelf() : context.getTarget();
                } else if (sourceEvent instanceof MeleeHitEvent melee) {
                    checked = melee.getTarget();
                } else {
                    return false;
                }
                if (checked == null) {
                    return false;
                }
                EntityType<?> checkedType = checked.getType();
                for (String id : entityTypes) {
                    var location = ResourceLocation.tryParse(id);
                    if (location == null) {
                        throw new IllegalArgumentException("Unknown target entity type " + id);
                    }
                    EntityType<?> resolved = CustomGun.getMcRegistry().getEntityType(location);
                    if (resolved == null) {
                        throw new IllegalArgumentException("Unknown target entity type " + location);
                    }
                    if (resolved == checkedType) {
                        return true;
                    }
                }
                return false;
            }

            @NeedHumanReview
            @PureAiGenerated
            private static void setGunFloat(LivingEntity living, String key, float value) {
                ItemStack gunItem = living.getMainHandItem();
                if (IGunGetter.fromItemStack(gunItem) == null) {
                    return;
                }
                GunExtrasNbt.setGunFloat(gunItem, key, value);
                GunExtrasNbt.refreshModifierCache(gunItem, living);
                broadcast(living);
            }

            @NeedHumanReview
            @PureAiGenerated
            private static void setGunBooleanNullable(LivingEntity living, String key, @Nullable Boolean value) {
                ItemStack gunItem = living.getMainHandItem();
                if (IGunGetter.fromItemStack(gunItem) == null) {
                    return;
                }
                if (value == null) {
                    GunExtrasNbt.removeGunKey(gunItem, key);
                } else {
                    GunExtrasNbt.setGunBoolean(gunItem, key, value);
                }
                broadcast(living);
            }

            @NeedHumanReview
            @PureAiGenerated
            private static void broadcast(LivingEntity living) {
                if (living instanceof ServerPlayer player) {
                    player.inventoryMenu.broadcastChanges();
                }
            }

            @NeedHumanReview
            @PureAiGenerated
            private static @Nullable Boolean optionalBoolean(double numberValue) {
                int intValue = (int) numberValue;
                if (intValue == 0) {
                    return Boolean.FALSE;
                }
                if (intValue > 0) {
                    return Boolean.TRUE;
                }
                return null;
            }

            @NeedHumanReview
            @PureAiGenerated
            private static String gunFloatKey(String name) {
                return switch (name) {
                    case "RPMModifier" -> GunKeys.RPM_MODIFIER;
                    case "ReloadTimeModifier" -> GunKeys.RELOAD_TIME_MODIFIER;
                    case "AimTimeModifier" -> GunKeys.AIM_TIME_MODIFIER;
                    case "DrawTimeModifier" -> GunKeys.DRAW_TIME_MODIFIER;
                    case "BoltTimeModifier" -> GunKeys.BOLT_TIME_MODIFIER;
                    case "JumpSpreadModifier" -> GunKeys.JUMP_SPREAD_MODIFIER;
                    default -> name;
                };
            }

            @NeedHumanReview
            @PureAiGenerated
            private static @Nullable ShootState stateForModifier(String name) {
                return switch (name) {
                    case "StandRecoilModifier", "StandSpreadModifier" -> ShootState.STAND;
                    case "MoveRecoilModifier", "MoveSpreadModifier" -> ShootState.MOVE;
                    case "SneakRecoilModifier", "SneakSpreadModifier" -> ShootState.SNEAK;
                    case "LieRecoilModifier", "LieSpreadModifier" -> ShootState.PRONE;
                    case "AimRecoilModifier", "AimSpreadModifier" -> ShootState.AIM;
                    default -> null;
                };
            }

            @NeedHumanReview
            @PureAiGenerated
            private static @Nullable _ExplosionData explosionData(@Nullable Entity bullet) {
                if (bullet == null) {
                    return null;
                }
                IGunProjectile projectile = IGunProjectileGetter.fromEntity(bullet);
                return projectile == null ? null : projectile.getExplosionData(bullet);
            }

            @NeedHumanReview
            @PureAiGenerated
            private static void applyVariable(String name, Entity target, ExpressionValue value) {
                if (name.startsWith("VarFloat_")) {
                    String objectiveName = name.substring("VarFloat_".length());
                    FloatScoreData scoreData = DataStorage.get().getOrCreateScore(DataType.FLOAT, objectiveName);
                    scoreData.setValue(target, (float) value.asDouble());
                    return;
                }
                if (name.startsWith("VarString_")) {
                    String objectiveName = name.substring("VarString_".length());
                    StringScoreData scoreData = DataStorage.get().getOrCreateScore(DataType.STRING, objectiveName);
                    scoreData.setValue(target, value.asString());
                    return;
                }
                if (name.startsWith("Var_")) {
                    MinecraftServer server = CustomGun.getMinecraftServer();
                    if (server == null) {
                        return;
                    }
                    Scoreboard scoreboard = server.getScoreboard();
                    String objectiveName = "tacz_" + name.substring("Var_".length());
                    if (!scoreboard.hasObjective(objectiveName)) {
                        scoreboard.addObjective(objectiveName, ObjectiveCriteria.DUMMY,
                                Component.literal(objectiveName), ObjectiveCriteria.DUMMY.getDefaultRenderType());
                    }
                    Objective objective = scoreboard.getOrCreateObjective(objectiveName);
                    if (objective != null) {
                        Score score = scoreboard.getOrCreatePlayerScore(target.getScoreboardName(), objective);
                        score.setScore(value.asInt());
                    }
                    return;
                }
                if (Variables.has(name)) {
                    CustomGun.LOGGER.warn("[cgcmoverrider] Modify builtin variable '{}' is read-only in CGC F14; "
                            + "cannot be changed through Modify", name);
                    return;
                }
                CustomGun.LOGGER.warn("[cgcmoverrider] Modify unknown variable '{}'", name);
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static final class CancelSkill implements Action {
        private final @Nullable String skillName;
        private final int duration;
        private final boolean runRemainingTasks;
        private final SelectorData selector;
        private final int delay;

        CancelSkill(@Nullable YamlNode config) {
            String nameText = stringField(config, "skillName", "");
            this.skillName = nameText.isEmpty() ? null : nameText;
            this.duration = intField(config, "duration", 0);
            this.runRemainingTasks = boolField(config, "runRemainingTasks", false);
            this.selector = SelectorData.orDefault(SelectorData.fromYaml(field(config, "selector")), SelectorData.SELF);
            this.delay = intField(config, "delay", 0);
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
            String resolvedName = this.skillName == null ? skill.getConfig().getName() : this.skillName;
            for (Entity target : selectorInstance.getTargets(context)) {
                if (target instanceof ServerPlayer player) {
                    SkillManager.cancelSkill(player, resolvedName, this.duration, this.runRemainingTasks);
                }
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static final class Chain implements Action {
        private final List<Action> actions;
        private final @Nullable String from;
        private final int repeat;
        private final int repeatDelay;
        private final int delay;
        private final @Nullable String definitionScope;

        Chain(@Nullable YamlNode config) {
            YamlNode actionsNode = field(config, "actions");
            this.actions = actionsNode == null || actionsNode.isNull() ? List.of() : parseList(actionsNode.asList());
            String fromText = stringField(config, "from", "");
            this.from = fromText.isEmpty() ? null : fromText;
            this.repeat = intField(config, "repeat", 0);
            this.repeatDelay = intField(config, "repeatDelay", 0);
            this.delay = intField(config, "delay", 0);
            this.definitionScope = DefinitionScope.getCurrent();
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
            Runnable block = () -> {
                for (Action action : this.actions) {
                    ActionManager.performAction(action, skill, context);
                }
                if (this.from != null) {
                    ActionConfig config = SkillManager.resolveChainAction(this.from, this.definitionScope);
                    if (config != null) {
                        for (Action action : config.getActions()) {
                            ActionManager.performAction(action, skill, context);
                        }
                    }
                }
            };
            if (this.repeat <= 0) {
                block.run();
            } else if (this.repeatDelay <= 0) {
                for (int i = 0; i < this.repeat; i++) {
                    block.run();
                }
            } else {
                final int[] remaining = {this.repeat};
                Runnable[] runner = new Runnable[1];
                runner[0] = () -> {
                    block.run();
                    remaining[0]--;
                    if (remaining[0] > 0) {
                        SkillScheduler.schedule(skill, context.getSelf(), this.repeatDelay, runner[0]);
                    }
                };
                SkillScheduler.schedule(skill, context.getSelf(), this.repeatDelay, runner[0]);
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static final class Branch implements Action {
        private final SkillCondition condition;
        private final @Nullable List<Action> succeeded;
        private final @Nullable List<Action> failed;
        private final int delay;

        Branch(@Nullable YamlNode config) {
            YamlNode conditionNode = field(config, "chainCondition");
            if (conditionNode == null) {
                conditionNode = field(config, "condition");
            }
            if (conditionNode == null || !conditionNode.isMap()) {
                throw new IllegalArgumentException("Branch requires chainCondition map");
            }
            YamlNode wrapped = conditionNode;
            if (!conditionNode.has("ChainCondition") && !conditionNode.has("chaincondition")
                    && !conditionNode.has("type") && !conditionNode.has("Type")) {
                Map<String, YamlNode> wrapper = new LinkedHashMap<>();
                wrapper.put("ChainCondition", conditionNode);
                wrapped = YamlNode.map(wrapper);
            }
            this.condition = Conditions.parseNode(wrapped);
            YamlNode succeededNode = field(config, "succeeded");
            this.succeeded = succeededNode == null || succeededNode.isNull() ? null : parseList(succeededNode.asList());
            YamlNode failedNode = field(config, "failed");
            this.failed = failedNode == null || failedNode.isNull() ? null : parseList(failedNode.asList());
            this.delay = intField(config, "delay", 0);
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
            List<Action> branch = this.condition.check(context) ? this.succeeded : this.failed;
            if (branch != null) {
                for (Action action : branch) {
                    ActionManager.performAction(action, skill, context);
                }
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static final class Timer implements Action {
        private final ExpressionData timeExpression;
        private final boolean recalculateEveryTick;
        private final Action action;
        private final SelectorData selector;
        private final int delay;

        Timer(@Nullable YamlNode config) {
            this.timeExpression = ExpressionData.fromYaml(field(config, "timeExpression"));
            this.recalculateEveryTick = boolField(config, "recalculateEveryTick", false);
            YamlNode actionNode = field(config, "action");
            if (actionNode == null) {
                throw new IllegalArgumentException("Timer requires action");
            }
            this.action = parseNode(actionNode);
            this.selector = SelectorData.orDefault(SelectorData.fromYaml(field(config, "selector")), SelectorData.SELF);
            this.delay = intField(config, "delay", 0);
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
            ExpressionInstance expressionInstance = this.timeExpression.create(context);
            for (Entity target : selectorInstance.getTargets(context)) {
                int until = Math.max(0, (int) expressionInstance.get(context, target).asDouble());
                if (this.recalculateEveryTick) {
                    Runnable[] runner = new Runnable[1];
                    runner[0] = () -> {
                        if (!skill.isActive()) {
                            return;
                        }
                        int next = Math.max(0, (int) expressionInstance.get(context, target).asDouble());
                        ActionManager.performAction(action, skill, context);
                        if (next > 0 && skill.isActive()) {
                            SkillScheduler.schedule(skill, context.getSelf(), next, runner[0]);
                        }
                    };
                    if (until <= 0) {
                        until = 1;
                    }
                    SkillScheduler.schedule(skill, context.getSelf(), until, runner[0]);
                } else {
                    SkillScheduler.schedule(skill, context.getSelf(), until, () -> ActionManager.performAction(this.action, skill, context));
                }
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static final class UnsupportedAction implements Action {
        private final String typeName;
        private boolean warned;

        UnsupportedAction(String typeName) {
            this.typeName = typeName;
        }

        @Override
        @NeedHumanReview
        @PureAiGenerated
        public void execute(Skill skill, SkillContext context) {
            if (!this.warned) {
                this.warned = true;
                CustomGun.LOGGER.warn("[cgcmoverrider] Action '{}' used by skill '{}' is not implemented yet (F14 action library pending)",
                        this.typeName, skill.getConfig().getName());
            }
        }
    }
}
