package dev.xcolorful.cgcmixin.overrider.core.skill.action;

import com.mojang.brigadier.ParseResults;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtrasNbt;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunKeys;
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
import dev.xcolorful.cgcmixin.overrider.core.skill.yaml.YamlNode;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.gun.IGunGetter;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * F12 可执行动作子集与 YAML 动作解析器（对应上游 {@code config/action} 的基础实现）。
 * <p>
 * 当前实现 {@code TriggerSignal}/{@code Message}/{@code RunCommand}/{@code Modify}/{@code CancelSkill}/
 * {@code Chain}/{@code Branch}/{@code Timer}；其余上游动作在 F14 接入前降级为 {@link UnsupportedAction}
 * 并输出告警。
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
                            action.perform(skill, context);
                        }
                    }
                }
            }
        }
    }

    /**
     * 参数修改动作的可执行子集：HP/MaxHP/Hunger/AmmoCount 与 GunExtrasNbt 修饰乘数键；
     * 其余上游参数（子弹物理属性、锁定/护盾状态等）暂未实现，执行时记录告警。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static final class ModifyAction implements Action {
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
            private final SelectorData selector;
            private final ExpressionData expression;

            Parameter(String name, SelectorData selector, ExpressionData expression) {
                this.name = name;
                this.selector = selector;
                this.expression = expression;
            }

            static Parameter parse(YamlNode node) {
                if (node == null || !node.isMap()) {
                    throw new IllegalArgumentException("Modify parameter must be a map");
                }
                String name = stringField(node, "name", "");
                String action = stringField(node, "action", "set");
                if (!"set".equalsIgnoreCase(action)) {
                    throw new IllegalArgumentException("Unknown Modify action " + action);
                }
                SelectorData selector = SelectorData.orDefault(SelectorData.fromYaml(field(node, "selector")), SelectorData.SELF);
                ExpressionData expression = ExpressionData.fromYaml(field(node, "expression"));
                return new Parameter(name, selector, expression);
            }

            void execute(Skill skill, SkillContext context) {
                SelectorInstance selectorInstance = new SelectorInstance(this.selector);
                selectorInstance.prepare(context);
                ExpressionInstance expressionInstance = this.expression.create(context);
                for (Entity target : selectorInstance.getTargets(context)) {
                    double value = expressionInstance.get(context, target).asDouble();
                    applyParameter(this.name, target, value, context);
                }
            }

            static void applyParameter(String name, Entity target, double value, @Nullable SkillContext context) {
                if (context == null && ("IsBlocked".equals(name) || "BlockingFactor".equals(name))) {
                    return;
                }
                switch (name) {
                    case "HP" -> {
                        if (target instanceof LivingEntity living) {
                            living.setHealth((float) Math.max(0.0, Math.min(value, living.getMaxHealth())));
                        }
                    }
                    case "MaxHP" -> {
                        if (target instanceof LivingEntity living) {
                            var attribute = living.getAttribute(Attributes.MAX_HEALTH);
                            if (attribute != null) {
                                attribute.setBaseValue(Math.max(1.0, value));
                            }
                        }
                    }
                    case "IsBlocked" -> {
                        if (context != null) {
                            context.setBlocked(value != 0.0);
                        }
                    }
                    case "BlockingFactor" -> {
                        if (context != null) {
                            context.setBlockingFactor((float) value);
                        }
                    }
                    case "Hunger" -> {
                        if (target instanceof ServerPlayer player) {
                            player.getFoodData().setFoodLevel((int) Math.max(0, Math.min(value, 20)));
                        }
                    }
                    case "AmmoCount" -> {
                        if (target instanceof ServerPlayer player) {
                            ItemStack gunItem = player.getMainHandItem();
                            IGun iGun = IGunGetter.fromItemStack(gunItem);
                            if (iGun != null) {
                                iGun.setMagAmmoCount(gunItem, (int) Math.max(0, value));
                            }
                        }
                    }
                    case "RPMModifier", "ReloadTimeModifier", "AimTimeModifier", "DrawTimeModifier",
                            "BoltTimeModifier", "JumpSpreadModifier", "AllRecoilModifier",
                            "StandRecoilModifier", "MoveRecoilModifier", "SneakRecoilModifier",
                            "LieRecoilModifier", "AimRecoilModifier", "AllSpreadModifier",
                            "StandSpreadModifier", "MoveSpreadModifier", "SneakSpreadModifier",
                            "LieSpreadModifier", "AimSpreadModifier" -> {
                        if (target instanceof LivingEntity living) {
                            String key = modifierKey(name);
                            GunExtrasNbt.setPlayerFloat(living, key, (float) value);
                        }
                    }
                    case "MovementSpeedModifier" -> {
                        if (target instanceof LivingEntity living) {
                            var attribute = living.getAttribute(Attributes.MOVEMENT_SPEED);
                            if (attribute != null) {
                                attribute.setBaseValue(attribute.getBaseValue() * value);
                            }
                        }
                    }
                    default -> CustomGun.LOGGER.warn("[cgcmoverrider] Modify parameter '{}' is not implemented in F12 subset", name);
                }
            }

            private static String modifierKey(String name) {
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
                    action.perform(skill, context);
                }
                if (this.from != null) {
                    ActionConfig config = SkillManager.resolveChainAction(this.from, this.definitionScope);
                    if (config != null) {
                        for (Action action : config.getActions()) {
                            action.perform(skill, context);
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
                    action.perform(skill, context);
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
                        this.action.perform(skill, context);
                        if (next > 0 && skill.isActive()) {
                            SkillScheduler.schedule(skill, context.getSelf(), next, runner[0]);
                        }
                    };
                    if (until <= 0) {
                        until = 1;
                    }
                    SkillScheduler.schedule(skill, context.getSelf(), until, runner[0]);
                } else {
                    SkillScheduler.schedule(skill, context.getSelf(), until, () -> this.action.perform(skill, context));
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
