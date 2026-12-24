package dev.xcolorful.cgcmixin.overrider.core.skill.action;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.camera.CameraPath;
import dev.xcolorful.cgcmixin.overrider.core.camera.CameraPathSession;
import dev.xcolorful.cgcmixin.overrider.core.camera.CameraViewStateManager;
import dev.xcolorful.cgcmixin.overrider.core.camera.CoordinateType;
import dev.xcolorful.cgcmixin.overrider.core.display.CustomDisplayManager;
import dev.xcolorful.cgcmixin.overrider.core.display.CustomDisplaySpec;
import dev.xcolorful.cgcmixin.overrider.core.hud.HudElement;
import dev.xcolorful.cgcmixin.overrider.core.hud.HudManager;
import dev.xcolorful.cgcmixin.overrider.core.network.message.skill.S2CMessageAnimation;
import dev.xcolorful.cgcmixin.overrider.core.network.message.camera.S2CMessageCameraPath;
import dev.xcolorful.cgcmixin.overrider.core.network.message.skill.S2CMessageSendVariable;
import dev.xcolorful.cgcmixin.overrider.core.network.message.skill.S2CMessageSudoAction;
import dev.xcolorful.cgcmixin.overrider.core.shake.OverriderShakeService;
import dev.xcolorful.cgcmixin.overrider.core.shake.ShakeSpec;
import dev.xcolorful.cgcmixin.overrider.core.skill.Skill;
import dev.xcolorful.cgcmixin.overrider.core.skill.context.SkillContext;
import dev.xcolorful.cgcmixin.overrider.core.skill.expression.ExpressionData;
import dev.xcolorful.cgcmixin.overrider.core.skill.expression.SelectorData;
import dev.xcolorful.cgcmixin.overrider.core.skill.expression.SelectorInstance;
import dev.xcolorful.cgcmixin.overrider.core.skill.yaml.YamlNode;
import dev.xcolorful.cgcmixin.overrider.core.sound.DynamicSoundService;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.cgcmixin.overrider.core.util.SendUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * F14 展示/表现/客户端指令类技能动作：Animation / CustomDisplay / InvalidateCache / RenderUtil /
 * SetCamera / SetHUD / Shake / Sound / SudoAction。
 */
@NeedHumanReview
@PureAiGenerated
public final class DisplayActions {

    private DisplayActions() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static final class Animation implements Action {
        private final @Nullable S2CMessageAnimation.Action action;
        private final int track;
        private final String name;
        private final String to;
        private final boolean blending;
        private final int playMode;
        private final float transitionTime;
        private final SelectorData selector;
        private final @Nullable Boolean volatileFlag;
        private final int delay;

        public Animation(@Nullable YamlNode config) {
            this.action = ActionSupport.parseEnum(S2CMessageAnimation.Action.class,
                    ActionSupport.stringOrNull(config, "action"));
            this.track = ActionSupport.intField(config, "track", 0);
            this.name = ActionSupport.stringField(config, "name", "");
            this.to = ActionSupport.stringField(config, "to", "");
            this.blending = ActionSupport.boolField(config, "blending", true);
            String modeText = ActionSupport.stringField(config, "playMode", "once_stop");
            this.playMode = switch (modeText.trim().toLowerCase(Locale.ROOT)) {
                case "once_hold" -> 0;
                case "loop" -> 2;
                default -> 1;
            };
            this.transitionTime = ActionSupport.floatField(config, "transitionTime", 0.0f);
            this.selector = ActionSupport.selector(config, "selector");
            this.volatileFlag = ActionSupport.boolOrNull(config, "volatile");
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
                if (this.action != null) {
                    SendUtils.sendMessageToPlayer(context.getSelf(), new S2CMessageAnimation(this.action,
                            this.track, this.name, this.to, this.blending, this.playMode, this.transitionTime));
                }
                if (this.volatileFlag != null) {
                    SendUtils.sendMessageToPlayer(player, new S2CMessageSendVariable(
                            S2CMessageSendVariable.Type.VOLATILE, "animation_redirect",
                            this.volatileFlag ? "true" : "false"));
                }
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static final class InvalidateCache implements Action {
        private final @Nullable String name;
        private final SelectorData selector;
        private final int delay;

        public InvalidateCache(@Nullable YamlNode config) {
            this.name = ActionSupport.stringOrNull(config, "name");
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
                if (this.name != null) {
                    SendUtils.sendMessageToPlayer(player, new S2CMessageSendVariable(
                            S2CMessageSendVariable.Type.INVALIDATE_VARIABLE, this.name, ""));
                } else {
                    SendUtils.sendMessageToPlayer(player, new S2CMessageSendVariable(
                            S2CMessageSendVariable.Type.INVALIDATE_ALL_VARIABLE, "", ""));
                }
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static final class RenderUtil implements Action {
        private final @Nullable String name;
        private final boolean visible;
        private final @Nullable Boolean volatileFlag;
        private final SelectorData selector;
        private final int delay;

        public RenderUtil(@Nullable YamlNode config) {
            this.name = ActionSupport.stringOrNull(config, "name");
            this.visible = ActionSupport.boolField(config, "visible", true);
            this.volatileFlag = ActionSupport.boolOrNull(config, "volatile");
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
                if (this.name != null) {
                    SendUtils.sendMessageToPlayer(player, new S2CMessageSendVariable(
                            S2CMessageSendVariable.Type.UTIL_API, this.name, this.visible ? "true" : "false"));
                }
                if (this.volatileFlag != null) {
                    SendUtils.sendMessageToPlayer(player, new S2CMessageSendVariable(
                            S2CMessageSendVariable.Type.VOLATILE, "render_util",
                            this.volatileFlag ? "true" : "false"));
                }
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static final class CustomDisplay implements Action {
        private final String modelId;
        private final String textureId;
        private final int life;
        private final @Nullable String animationId;
        private final @Nullable String animationName;
        private final int animationDelay;
        private final @Nullable String x;
        private final @Nullable String y;
        private final @Nullable String z;
        private final @Nullable String yaw;
        private final @Nullable String pitch;
        private final @Nullable String dimensionWidth;
        private final @Nullable String dimensionHeight;
        private final @Nullable String maxHealth;
        private final @Nullable Action onDeath;
        private final @Nullable String deathAnimationName;
        private final @Nullable String entityName;
        private final @Nullable List<String> immuneTable;
        private final boolean immuneExceptPlayer;
        private final @Nullable SelectorData viewers;
        private final boolean hasAmbientSound;
        private final SelectorData selector;
        private final int delay;
        private boolean warnedAmbientSound;

        public CustomDisplay(@Nullable YamlNode config) {
            this.modelId = ActionSupport.stringField(config, "modelID", "");
            this.textureId = ActionSupport.stringField(config, "textureID", "");
            this.life = ActionSupport.intField(config, "life", 40);
            this.animationId = ActionSupport.stringOrNull(config, "animationID");
            this.animationName = ActionSupport.stringOrNull(config, "animationName");
            this.animationDelay = ActionSupport.intField(config, "animationDelay", 0);
            this.x = ActionSupport.stringOrNull(config, "x");
            this.y = ActionSupport.stringOrNull(config, "y");
            this.z = ActionSupport.stringOrNull(config, "z");
            this.yaw = ActionSupport.stringOrNull(config, "yaw");
            this.pitch = ActionSupport.stringOrNull(config, "pitch");
            this.dimensionWidth = ActionSupport.stringOrNull(config, "dimensionWidth");
            this.dimensionHeight = ActionSupport.stringOrNull(config, "dimensionHeight");
            this.maxHealth = ActionSupport.stringOrNull(config, "maxHealth");
            YamlNode onDeathNode = ActionSupport.field(config, "onDeath");
            if (onDeathNode == null || onDeathNode.isNull()) {
                this.onDeath = null;
            } else if (onDeathNode.isMap() && !onDeathNode.has("type") && !onDeathNode.has("Type")) {
                this.onDeath = new Actions.Chain(onDeathNode);
            } else {
                this.onDeath = Actions.parseNode(onDeathNode);
            }
            this.deathAnimationName = ActionSupport.stringOrNull(config, "deathAnimationName");
            this.entityName = ActionSupport.stringOrNull(config, "entityName");
            this.immuneTable = ActionSupport.stringListOrNull(config, "immuneTable");
            this.immuneExceptPlayer = ActionSupport.boolField(config, "immuneExceptPlayer", false);
            this.viewers = ActionSupport.selectorOrNull(config, "viewers");
            YamlNode ambientNode = ActionSupport.field(config, "ambientSound");
            this.hasAmbientSound = ambientNode != null && !ambientNode.isNull();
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
            if (this.hasAmbientSound && !this.warnedAmbientSound) {
                this.warnedAmbientSound = true;
                CustomGun.LOGGER.warn("[cgcmoverrider] CustomDisplay ambientSound is not implemented by F18/F19; ignored");
            }
            SelectorInstance selectorInstance = new SelectorInstance(this.selector);
            selectorInstance.prepare(context);
            for (Entity target : selectorInstance.getTargets(context)) {
                if (!(target.level() instanceof ServerLevel level)) {
                    continue;
                }
                Vec3 position = target.position();
                if (this.x != null && this.y != null && this.z != null) {
                    position = new Vec3(
                            ActionSupport.evaluateString(this.x, context, target).isEmpty() ? position.x
                                    : parseDoubleStrict(ActionSupport.evaluateString(this.x, context, target), position.x),
                            ActionSupport.evaluateString(this.y, context, target).isEmpty() ? position.y
                                    : parseDoubleStrict(ActionSupport.evaluateString(this.y, context, target), position.y),
                            ActionSupport.evaluateString(this.z, context, target).isEmpty() ? position.z
                                    : parseDoubleStrict(ActionSupport.evaluateString(this.z, context, target), position.z));
                }
                float defaultYaw = target instanceof net.minecraft.world.entity.LivingEntity livingTarget
                        ? livingTarget.yHeadRot : target.getYRot();
                float yawValue = this.yaw == null ? defaultYaw
                        : (float) parseDoubleStrict(ActionSupport.evaluateString(this.yaw, context, target), defaultYaw);
                float pitchValue = this.pitch == null ? target.getXRot()
                        : (float) parseDoubleStrict(ActionSupport.evaluateString(this.pitch, context, target), target.getXRot());
                Float width = this.dimensionWidth == null || this.dimensionHeight == null ? null
                        : (float) parseDoubleStrict(ActionSupport.evaluateString(this.dimensionWidth, context, target), 1.0);
                Float height = this.dimensionWidth == null || this.dimensionHeight == null ? null
                        : (float) parseDoubleStrict(ActionSupport.evaluateString(this.dimensionHeight, context, target), 1.0);
                Double health = this.maxHealth == null ? null
                        : parseDoubleStrict(ActionSupport.evaluateString(this.maxHealth, context, target), 1.0);
                if (width != null && width <= 0.0f) {
                    width = null;
                }
                if (height != null && height <= 0.0f) {
                    height = null;
                }
                if (health != null && health <= 0.0) {
                    health = null;
                }
                final SelectorData viewersData = this.viewers;
                java.util.function.Predicate<ServerPlayer> viewersPredicate = viewersData == null ? null
                        : player -> {
                            try {
                                return ActionSupport.targets(viewersData, context).contains(player);
                            } catch (RuntimeException ignored) {
                                return false;
                            }
                        };
                final Skill currentSkill = skill;
                final SkillContext currentContext = context;
                java.util.function.Consumer<dev.xcolorful.cgcmixin.overrider.core.display.CustomDisplayEntity> onDeathCallback =
                        this.onDeath == null ? null : entity -> {
                            if (this.onDeath != null) {
                                ActionManager.performAction(this.onDeath, currentSkill, currentContext);
                            }
                        };
                CustomDisplaySpec spec = new CustomDisplaySpec(this.modelId, this.textureId,
                        this.animationId, this.animationName, this.animationDelay, this.deathAnimationName,
                        this.life, 1.0f, true, width, height, health, this.immuneTable,
                        this.immuneExceptPlayer, this.entityName, viewersPredicate, onDeathCallback);
                var spawned = CustomDisplayManager.spawn(level, position, yawValue, pitchValue, target, spec);
                if (spawned != null && this.entityName != null) {
                    spawned.setCustomName(net.minecraft.network.chat.Component.literal(this.entityName));
                }
            }
        }

        @NeedHumanReview
        @PureAiGenerated
        private static double parseDoubleStrict(String text, double fallback) {
            try {
                return Double.parseDouble(text.trim());
            } catch (NumberFormatException ignored) {
                return fallback;
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static final class SetHUD implements Action {
        private final @Nullable String identifier;
        private final HudElement.RenderSpace renderSpace;
        private final HudElement.Alignment alignment;
        private final HudElement.Anchor anchor;
        private final @Nullable HudElement.Anchor pivot;
        private final ExpressionData x;
        private final ExpressionData y;
        private final ExpressionData z;
        private final ExpressionData scale;
        private final @Nullable String text;
        private final @Nullable String imagePath;
        private final @Nullable String feed;
        private final int imageWidth;
        private final int imageHeight;
        private final boolean remove;
        private final SelectorData selector;
        private final int delay;

        public SetHUD(@Nullable YamlNode config) {
            this.identifier = ActionSupport.stringOrNull(config, "identifier");
            this.renderSpace = enumOrDefault(HudElement.RenderSpace.class,
                    ActionSupport.stringOrNull(config, "renderSpace"), HudElement.RenderSpace.SCREEN);
            this.alignment = enumOrDefault(HudElement.Alignment.class,
                    ActionSupport.stringOrNull(config, "alignment"), HudElement.Alignment.CENTER);
            this.anchor = enumOrDefault(HudElement.Anchor.class,
                    ActionSupport.stringOrNull(config, "anchor"), HudElement.Anchor.CENTER);
            YamlNode pivotNode = ActionSupport.field(config, "pivot");
            this.pivot = pivotNode == null || pivotNode.isNull() ? null
                    : ActionSupport.parseEnumLoose(HudElement.Anchor.class, pivotNode.asString());
            this.x = expression(config, "x", "0");
            this.y = expression(config, "y", "0");
            this.z = expression(config, "z", "0");
            this.scale = expression(config, "scale", "1.0");
            this.text = ActionSupport.stringOrNull(config, "text");
            this.imagePath = ActionSupport.stringOrNull(config, "imagePath");
            this.feed = ActionSupport.stringOrNull(config, "feed");
            this.imageWidth = ActionSupport.intField(config, "imageWidth", 256);
            this.imageHeight = ActionSupport.intField(config, "imageHeight", 256);
            this.remove = ActionSupport.boolField(config, "remove", false);
            this.selector = ActionSupport.selector(config, "selector");
            this.delay = ActionSupport.intField(config, "delay", 0);
        }

        @NeedHumanReview
        @PureAiGenerated
        private static ExpressionData expression(@Nullable YamlNode config, String key, String fallback) {
            YamlNode node = ActionSupport.field(config, key);
            return node == null ? ExpressionData.of(fallback) : ExpressionData.fromYaml(node);
        }

        @NeedHumanReview
        @PureAiGenerated
        private static <E extends Enum<E>> E enumOrDefault(Class<E> type, @Nullable String value, E fallback) {
            E parsed = ActionSupport.parseEnumLoose(type, value);
            return parsed == null ? fallback : parsed;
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
            var xExpr = this.x.create(context);
            var yExpr = this.y.create(context);
            var zExpr = this.z.create(context);
            var scaleExpr = this.scale.create(context);
            for (Entity target : selectorInstance.getTargets(context)) {
                if (!(target instanceof ServerPlayer player)) {
                    continue;
                }
                if (this.remove) {
                    HudManager.remove(player, this.identifier);
                    continue;
                }
                String id = this.identifier == null ? UUID.randomUUID().toString() : this.identifier;
                double xValue = xExpr.get(context, player).asDouble();
                double yValue = yExpr.get(context, player).asDouble();
                double zValue = zExpr.get(context, player).asDouble();
                float scaleValue = (float) scaleExpr.get(context, player).asDouble();
                String textValue = this.text == null ? null
                        : ActionSupport.evaluateString(this.text, context, player);
                String imageValue = this.imagePath == null ? null
                        : ActionSupport.evaluateString(this.imagePath, context, player);
                String feedValue = this.feed == null ? null
                        : ActionSupport.evaluateString(this.feed, context, player);
                HudManager.add(player, new HudElement(id, this.renderSpace, this.alignment, this.anchor,
                        xValue, yValue, zValue, scaleValue, textValue, imageValue,
                        this.imageWidth, this.imageHeight, this.pivot, feedValue));
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static final class SetCamera implements Action {
        private final List<CameraPathData> paths;
        private final boolean lockMove;
        private final boolean lockRotate;
        private final SelectorData selector;
        private final int delay;

        public SetCamera(@Nullable YamlNode config) {
            List<CameraPathData> parsed = new ArrayList<>();
            YamlNode pathsNode = ActionSupport.field(config, "paths");
            if (pathsNode != null && pathsNode.isList()) {
                for (YamlNode pathNode : pathsNode.asList()) {
                    parsed.add(CameraPathData.parse(pathNode));
                }
            }
            this.paths = parsed;
            this.lockMove = ActionSupport.boolField(config, "lockMove", true);
            this.lockRotate = ActionSupport.boolField(config, "lockRotate", true);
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
                List<CameraPath> cameraPaths = new ArrayList<>();
                for (CameraPathData path : this.paths) {
                    cameraPaths.add(path.toPath(context, player));
                }
                CameraPathSession session = CameraViewStateManager.startCameraPath(player, cameraPaths);
                SendUtils.sendMessageToPlayer(player, new S2CMessageCameraPath(
                        !this.lockMove, !this.lockRotate, cameraPaths,
                        session == null ? 0L : session.getId()));
            }
        }

        @NeedHumanReview
        @PureAiGenerated
        private static final class CameraPathData {
            private final @Nullable String x;
            private final @Nullable String y;
            private final @Nullable String z;
            private final @Nullable String yaw;
            private final @Nullable String pitch;
            private final @Nullable String roll;
            private final @Nullable String durationMillis;
            private final CoordinateType coordinateType;

            private CameraPathData(@Nullable String x, @Nullable String y, @Nullable String z,
                                   @Nullable String yaw, @Nullable String pitch, @Nullable String roll,
                                   @Nullable String durationMillis, CoordinateType coordinateType) {
                this.x = x;
                this.y = y;
                this.z = z;
                this.yaw = yaw;
                this.pitch = pitch;
                this.roll = roll;
                this.durationMillis = durationMillis;
                this.coordinateType = coordinateType;
            }

            @NeedHumanReview
            @PureAiGenerated
            private static CameraPathData parse(@Nullable YamlNode node) {
                if (node == null || !node.isMap()) {
                    throw new IllegalArgumentException("SetCamera path must be a map");
                }
                CoordinateType coordinateType = ActionSupport.parseEnumLoose(CoordinateType.class,
                        ActionSupport.stringField(node, "coordinateType", "WORLD_SPACE"));
                if (coordinateType == null) {
                    coordinateType = CoordinateType.WORLD_SPACE;
                }
                return new CameraPathData(
                        ActionSupport.stringOrNull(node, "x"),
                        ActionSupport.stringOrNull(node, "y"),
                        ActionSupport.stringOrNull(node, "z"),
                        ActionSupport.stringOrNull(node, "yaw"),
                        ActionSupport.stringOrNull(node, "pitch"),
                        ActionSupport.stringOrNull(node, "roll"),
                        ActionSupport.stringOrNull(node, "durationMillis"),
                        coordinateType);
            }

            @NeedHumanReview
            @PureAiGenerated
            private CameraPath toPath(SkillContext context, ServerPlayer target) {
                return new CameraPath(
                        this.x == null ? null : ActionSupport.evaluateDoubleOrNull(this.x, context, target),
                        this.y == null ? null : ActionSupport.evaluateDoubleOrNull(this.y, context, target),
                        this.z == null ? null : ActionSupport.evaluateDoubleOrNull(this.z, context, target),
                        this.yaw == null ? null : ActionSupport.evaluateFloatOrNull(this.yaw, context, target),
                        this.pitch == null ? null : ActionSupport.evaluateFloatOrNull(this.pitch, context, target),
                        this.roll == null ? null : ActionSupport.evaluateFloatOrNull(this.roll, context, target),
                        this.durationMillis == null ? 0L
                                : safeLong(ActionSupport.evaluateLongOrNull(this.durationMillis, context, target)),
                        this.coordinateType);
            }

            @NeedHumanReview
            @PureAiGenerated
            private static long safeLong(@Nullable Long value) {
                return value == null || value < 0L ? 0L : value;
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static final class Shake implements Action {
        private final boolean stop;
        private final float amplitudeYRot;
        private final float amplitudeXRot;
        private final long durationMillis;
        private final float frequencyHz;
        private final float randomness;
        private final boolean dynamicPhaseOffset;
        private final @Nullable Float phaseOffsetYRot;
        private final @Nullable Float phaseOffsetXRot;
        private final SelectorData selector;
        private final int delay;

        public Shake(@Nullable YamlNode config) {
            this.stop = ActionSupport.boolField(config, "stop", false);
            this.amplitudeYRot = ActionSupport.floatField(config, "amplitudeYRot", 0.0f);
            this.amplitudeXRot = ActionSupport.floatField(config, "amplitudeXRot", 0.0f);
            this.durationMillis = ActionSupport.longField(config, "durationMillis", 20L);
            this.frequencyHz = ActionSupport.floatField(config, "frequencyHz", 0.5f);
            this.randomness = ActionSupport.floatField(config, "randomness", 0.1f);
            this.dynamicPhaseOffset = ActionSupport.boolField(config, "dynamicPhaseOffset", true);
            this.phaseOffsetYRot = ActionSupport.floatOrNull(config, "phaseOffsetYRot");
            this.phaseOffsetXRot = ActionSupport.floatOrNull(config, "phaseOffsetXRot");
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
                if (this.stop) {
                    OverriderShakeService.stopShake(player);
                } else {
                    OverriderShakeService.triggerShake(player, new ShakeSpec(this.amplitudeYRot,
                            this.amplitudeXRot, this.durationMillis, this.frequencyHz, this.randomness,
                            this.dynamicPhaseOffset, this.phaseOffsetYRot, this.phaseOffsetXRot));
                }
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static final class Sound implements Action {
        private final SoundAction action;
        private final String group;
        private final String name;
        private final String sourceType;
        private final int distance;
        private final float volume;
        private final float minVolume;
        private final float pitch;
        private final boolean useAudienceSource;
        private final @Nullable String sourceX;
        private final @Nullable String sourceY;
        private final @Nullable String sourceZ;
        private final boolean mono;
        private final SelectorData selector;
        private final int delay;

        public Sound(@Nullable YamlNode config) {
            String actionText = ActionSupport.stringField(config, "action", "play");
            this.action = "stop".equalsIgnoreCase(actionText.trim()) ? SoundAction.STOP : SoundAction.PLAY;
            this.group = ActionSupport.stringField(config, "group", "default");
            this.name = ActionSupport.stringField(config, "name", "tacz:dummy");
            this.sourceType = ActionSupport.stringField(config, "sourceType", "PLAYERS");
            this.distance = ActionSupport.intField(config, "distance", 128);
            this.volume = ActionSupport.floatField(config, "volume", 1.0f);
            this.minVolume = ActionSupport.floatField(config, "minVolume", 0.0f);
            this.pitch = ActionSupport.floatField(config, "pitch", 1.0f);
            this.useAudienceSource = ActionSupport.boolField(config, "useAudienceSource", false);
            this.sourceX = ActionSupport.stringOrNull(config, "sourceX");
            this.sourceY = ActionSupport.stringOrNull(config, "sourceY");
            this.sourceZ = ActionSupport.stringOrNull(config, "sourceZ");
            this.mono = ActionSupport.boolField(config, "mono", false);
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
            for (Entity selected : selectorInstance.getTargets(context)) {
                if (!(selected instanceof ServerPlayer target)) {
                    continue;
                }
                if (this.action == SoundAction.STOP) {
                    DynamicSoundService.stop(target, this.group);
                    continue;
                }
                if (ResourceLocation.tryParse(this.name) == null) {
                    CustomGun.LOGGER.warn("[cgcmoverrider] Sound action has invalid sound name '{}'", this.name);
                    continue;
                }
                SoundSource soundSource;
                try {
                    soundSource = SoundSource.valueOf(this.sourceType.trim().toUpperCase(Locale.ROOT));
                } catch (IllegalArgumentException exception) {
                    CustomGun.LOGGER.warn("[cgcmoverrider] Sound action invalid sourceType '{}', fallback to PLAYERS", this.sourceType);
                    soundSource = SoundSource.PLAYERS;
                }
                int safeDistance = Math.max(0, this.distance);
                float safeVolume = Math.max(0.0f, this.volume);
                float safeMinVolume = Math.max(0.0f, Math.min(1.0f, this.minVolume));
                Entity selfSource = context.getSelf();
                if (this.selector.getSource() != null) {
                    SelectorInstance sourceInstance = new SelectorInstance(this.selector.getSource());
                    sourceInstance.prepare(context);
                    Entity sourceTarget = sourceInstance.getTarget(context);
                    if (sourceTarget != null) {
                        selfSource = sourceTarget;
                    }
                }
                boolean useVariablePos = this.sourceX != null && this.sourceY != null && this.sourceZ != null;
                Vec3 sourcePos;
                @Nullable Entity sourceEntity;
                if (useVariablePos) {
                    double px = parseDoubleOrNull(ActionSupport.evaluateString(this.sourceX, context, target), 0.0);
                    double py = parseDoubleOrNull(ActionSupport.evaluateString(this.sourceY, context, target), 0.0);
                    double pz = parseDoubleOrNull(ActionSupport.evaluateString(this.sourceZ, context, target), 0.0);
                    sourcePos = new Vec3(px, py, pz);
                    sourceEntity = null;
                } else if (this.useAudienceSource) {
                    sourcePos = target.position();
                    sourceEntity = target;
                } else {
                    sourcePos = selfSource.position();
                    sourceEntity = selfSource;
                }
                if (safeMinVolume > 0.0f && safeDistance > 0) {
                    double maxDistance = safeDistance * (1.0f - safeMinVolume);
                    if (target.distanceToSqr(sourcePos) > maxDistance * maxDistance) {
                        DynamicSoundService.play(target, this.group, this.name, soundSource, 0,
                                safeMinVolume, this.pitch, this.mono, sourcePos, sourceEntity);
                        continue;
                    }
                }
                DynamicSoundService.play(target, this.group, this.name, soundSource, safeDistance,
                        safeVolume, this.pitch, this.mono, sourcePos, sourceEntity);
            }
        }

        @NeedHumanReview
        @PureAiGenerated
        private static double parseDoubleOrNull(String text, double fallback) {
            try {
                return Double.parseDouble(text.trim());
            } catch (NumberFormatException ignored) {
                return fallback;
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private enum SoundAction {
        PLAY,
        STOP
    }

    @NeedHumanReview
    @PureAiGenerated
    public static final class SudoAction implements Action {
        private final S2CMessageSudoAction.Action action;
        private final int signal;
        private final SelectorData selector;
        private final int delay;

        public SudoAction(@Nullable YamlNode config) {
            String actionName = ActionSupport.stringField(config, "action", "inspect");
            S2CMessageSudoAction.Action parsed = ActionSupport.parseEnumLoose(S2CMessageSudoAction.Action.class, actionName);
            if (parsed == null) {
                throw new IllegalArgumentException("Unknown SudoAction action '" + actionName + "'");
            }
            this.action = parsed;
            this.signal = ActionSupport.intField(config, "signal", 0);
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
                SendUtils.sendMessageToPlayer(player, S2CMessageSudoAction.of(this.action, this.signal));
            }
        }
    }
}
