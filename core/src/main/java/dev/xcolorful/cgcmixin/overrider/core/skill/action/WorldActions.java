package dev.xcolorful.cgcmixin.overrider.core.skill.action;

import com.mojang.brigadier.StringReader;
import dev.xcolorful.cgcmixin.overrider.core.ammo.GunAmmoSwitchService;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.compat.mythicmobs.MythicMobsForge;
import dev.xcolorful.cgcmixin.overrider.core.event.OverriderEventBus;
import dev.xcolorful.cgcmixin.overrider.core.extras.BulletExtraHolder;
import dev.xcolorful.cgcmixin.overrider.core.extras.Extras;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtraAmmo;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtraAmmoResolver;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtrasNbt;
import dev.xcolorful.cgcmixin.overrider.core.metadata.IndexMetadata;
import dev.xcolorful.cgcmixin.overrider.core.missile.LockingTargetResolver;
import dev.xcolorful.cgcmixin.overrider.core.missile.MissileManager;
import dev.xcolorful.cgcmixin.overrider.core.network.message.skill.S2CMessageSudoAction;
import dev.xcolorful.cgcmixin.overrider.core.skill.Skill;
import dev.xcolorful.cgcmixin.overrider.core.skill.SkillManager;
import dev.xcolorful.cgcmixin.overrider.core.skill.SkillScheduler;
import dev.xcolorful.cgcmixin.overrider.core.skill.TriggerType;
import dev.xcolorful.cgcmixin.overrider.core.skill.context.SkillContext;
import dev.xcolorful.cgcmixin.overrider.core.skill.expression.CameraTraceEvaluation;
import dev.xcolorful.cgcmixin.overrider.core.skill.expression.ExpressionData;
import dev.xcolorful.cgcmixin.overrider.core.skill.expression.ExpressionHelper;
import dev.xcolorful.cgcmixin.overrider.core.skill.expression.SelectorData;
import dev.xcolorful.cgcmixin.overrider.core.skill.expression.SelectorInstance;
import dev.xcolorful.cgcmixin.overrider.core.skill.yaml.YamlNode;
import dev.xcolorful.cgcmixin.overrider.core.surface.SurfaceCameraService;
import dev.xcolorful.cgcmixin.overrider.core.surface.SurfaceCameraUpdate;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.core.api.entity.IGunProjectile;
import dev.xcolorful.customgun.core.api.entity.ShooterProperty;
import dev.xcolorful.customgun.core.api.entity.shooter.ILivingShooterGetter;
import dev.xcolorful.customgun.core.api.item.IAttachment;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.attachment.AttachmentCategory;
import dev.xcolorful.customgun.core.api.item.attachment.IAttachmentGetter;
import dev.xcolorful.customgun.core.api.item.gun.IGunGetter;
import dev.xcolorful.customgun.core.api.minecraft.tab.AttachmentTab;
import dev.xcolorful.customgun.core.api.resource.ResourceApi;
import dev.xcolorful.customgun.core.api.resource.ResourceTag;
import dev.xcolorful.customgun.core.entity.shooter.modifier.ShooterGunModifierManager;
import dev.xcolorful.customgun.core.resource.data.data.GunData;
import dev.xcolorful.customgun.core.resource.data.data.gun._BulletData;
import dev.xcolorful.customgun.core.resource.instance.data.AttachmentIndexInstance;
import dev.xcolorful.customgun.core.util.NBTUtils;
import dev.xcolorful.cgcmixin.overrider.core.util.SendUtils;
import net.minecraft.commands.arguments.NbtPathArgument;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * F14 世界/物品/实体类技能动作：Effect / Summon / NBTEdit / MythicMobsSkill / SetAmmoType /
 * SetAttachment / SetLockingPos / SetLockingTarget / SetTexture / SetSurfaceCamera /
 * ParticleEmitter / ParticleUpdate。
 */
@NeedHumanReview
@PureAiGenerated
public final class WorldActions {

    private WorldActions() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static final class Effect implements Action {
        private final EffectAction action;
        private final @Nullable String type;
        private final SelectorData selector;
        private final int level;
        private final int time;
        private final boolean showParticle;
        private final boolean showUI;
        private final boolean showIcon;
        private final int delay;
        private boolean warnedInvalid;

        public Effect(@Nullable YamlNode config) {
            this.action = "clear".equalsIgnoreCase(ActionSupport.stringField(config, "action", "give").trim())
                    ? EffectAction.CLEAR : EffectAction.GIVE;
            this.type = ActionSupport.stringOrNull(config, "type");
            this.selector = ActionSupport.selector(config, "selector");
            this.level = ActionSupport.intField(config, "level", 0);
            this.time = ActionSupport.intField(config, "time", 0);
            this.showParticle = ActionSupport.boolField(config, "showParticle", true);
            this.showUI = ActionSupport.boolField(config, "showUI", true);
            this.showIcon = ActionSupport.boolField(config, "showIcon", true);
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
            MobEffect effect = null;
            if (this.type != null) {
                var effectLocation = ResourceLocation.tryParse(this.type);
                if (effectLocation != null) {
                    effect = CustomGun.getMcRegistry().getMobEffect(effectLocation);
                }
            }
            if (this.action == EffectAction.GIVE && effect == null && !this.warnedInvalid) {
                this.warnedInvalid = true;
                CustomGun.LOGGER.warn("[cgcmoverrider] Effect action has unknown/missing mob effect '{}'", this.type);
            }
            SelectorInstance selectorInstance = new SelectorInstance(this.selector);
            selectorInstance.prepare(context);
            for (Entity selected : selectorInstance.getTargets(context)) {
                if (!(selected instanceof LivingEntity target)) {
                    continue;
                }
                if (this.action == EffectAction.GIVE) {
                    if (effect != null) {
                        target.addEffect(new MobEffectInstance(effect, this.time, this.level,
                                this.showParticle, this.showUI, this.showIcon));
                    }
                } else {
                    final MobEffect resolvedEffect = effect;
                    Runnable clear = () -> {
                        if (resolvedEffect != null) {
                            target.removeEffect(resolvedEffect);
                        } else {
                            target.removeAllEffects();
                        }
                    };
                    if (this.time > 0) {
                        int[] remaining = {this.time};
                        Runnable[] runner = new Runnable[1];
                        runner[0] = () -> {
                            clear.run();
                            remaining[0]--;
                            if (remaining[0] > 0) {
                                SkillScheduler.schedule(skill, context.getSelf(), 1, runner[0]);
                            }
                        };
                        SkillScheduler.schedule(skill, context.getSelf(), 1, runner[0]);
                    } else {
                        clear.run();
                    }
                }
            }
        }

        @NeedHumanReview
        @PureAiGenerated
        private enum EffectAction {
            GIVE,
            CLEAR
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static final class Summon implements Action {
        private final String type;
        private final SelectorData selector;
        private final String x;
        private final String y;
        private final String z;
        private final @Nullable String nbt;
        private final @Nullable List<String> args;
        private final boolean setOwner;
        private final int delay;
        private boolean warnedInvalid;

        public Summon(@Nullable YamlNode config) {
            this.type = ActionSupport.stringField(config, "type", "");
            this.selector = ActionSupport.selector(config, "selector");
            this.x = ActionSupport.stringField(config, "x", "");
            this.y = ActionSupport.stringField(config, "y", "");
            this.z = ActionSupport.stringField(config, "z", "");
            this.nbt = ActionSupport.stringOrNull(config, "nbt");
            this.args = ActionSupport.stringListOrNull(config, "args");
            this.setOwner = ActionSupport.boolField(config, "setOwner", true);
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
            var typeLocation = ResourceLocation.tryParse(this.type);
            EntityType<?> entityType = typeLocation == null ? null : CustomGun.getMcRegistry().getEntityType(typeLocation);
            if (entityType == null) {
                if (!this.warnedInvalid) {
                    this.warnedInvalid = true;
                    CustomGun.LOGGER.warn("[cgcmoverrider] Summon unknown entity type '{}'", this.type);
                }
                return;
            }
            SelectorInstance selectorInstance = new SelectorInstance(this.selector);
            selectorInstance.prepare(context);
            for (Entity target : selectorInstance.getTargets(context)) {
                if (!(target.level() instanceof ServerLevel level)) {
                    continue;
                }
                Entity entity = entityType.create(level);
                if (entity == null) {
                    continue;
                }
                double posX = parseDoubleOr(ActionSupport.parseArgs(this.x, this.args, context, target), 0.0);
                double posY = parseDoubleOr(ActionSupport.parseArgs(this.y, this.args, context, target), 0.0);
                double posZ = parseDoubleOr(ActionSupport.parseArgs(this.z, this.args, context, target), 0.0);
                if (this.nbt != null) {
                    CompoundTag tag = new CompoundTag();
                    entity.saveWithoutId(tag);
                    try {
                        CompoundTag newTag = TagParser.parseTag(ActionSupport.parseArgs(this.nbt, this.args, context, target));
                        tag.merge(newTag);
                    } catch (Exception exception) {
                        CustomGun.LOGGER.warn("[cgcmoverrider] Summon failed to parse nbt: {}", exception.getMessage());
                    }
                    entity.load(tag);
                }
                entity.addTag("TACZOwner: " + context.getSelf().getUUID());
                if (this.setOwner) {
                    SummonOwnerManager.setOwner(entity, target);
                }
                entity.moveTo(posX, posY, posZ);
                level.addFreshEntity(entity);
            }
        }

        @NeedHumanReview
        @PureAiGenerated
        private static double parseDoubleOr(String text, double fallback) {
            try {
                return Double.parseDouble(text.trim());
            } catch (NumberFormatException ignored) {
                return fallback;
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static final class NBTEdit implements Action {
        @NeedHumanReview
        @PureAiGenerated
        public enum EditAction {
            INSERT,
            SET,
            MERGE,
            REMOVE
        }

        private final EditAction action;
        private final String path;
        private final boolean pathIsExpression;
        private final int index;
        private final String data;
        private final boolean dataIsExpression;
        private final boolean unsafeModifySelf;
        private final SelectorData selector;
        private final int delay;

        public NBTEdit(@Nullable YamlNode config) {
            EditAction parsed = ActionSupport.parseEnumLoose(EditAction.class,
                    ActionSupport.stringField(config, "action", ""));
            if (parsed == null) {
                throw new IllegalArgumentException("Unknown NBTEdit action '" + ActionSupport.stringField(config, "action", "") + "'");
            }
            this.action = parsed;
            this.path = ActionSupport.stringField(config, "path", "{}");
            this.pathIsExpression = ActionSupport.boolField(config, "pathIsExpression", false);
            this.index = ActionSupport.intField(config, "index", 0);
            this.data = ActionSupport.stringField(config, "data", "");
            this.dataIsExpression = ActionSupport.boolField(config, "dataIsExpression", false);
            this.unsafeModifySelf = ActionSupport.boolField(config, "unsafeModifySelf", false);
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
        public void execute(Skill skill, SkillContext context) throws Exception {
            SelectorInstance selectorInstance = new SelectorInstance(this.selector);
            selectorInstance.prepare(context);
            for (Entity target : selectorInstance.getTargets(context)) {
                CompoundTag rootTag;
                ItemStack itemStack = null;
                if (!this.unsafeModifySelf) {
                    if (!(target instanceof LivingEntity living)) {
                        continue;
                    }
                    itemStack = living.getMainHandItem();
                    rootTag = itemStack.getOrCreateTag();
                } else {
                    rootTag = target.saveWithoutId(new CompoundTag());
                }
                String realPath = this.pathIsExpression
                        ? ActionSupport.evaluateString(this.path, context, target) : this.path;
                NbtPathArgument.NbtPath nbtPath = NbtPathArgument.nbtPath().parse(new StringReader(realPath));
                switch (this.action) {
                    case INSERT -> {
                        String realData = this.dataIsExpression
                                ? ActionSupport.evaluateString(this.data, context, target) : this.data;
                        Tag parsed = new TagParser(new StringReader(realData)).readValue();
                        nbtPath.insert(this.index, rootTag, Collections.singletonList(parsed));
                    }
                    case SET -> {
                        String realData = this.dataIsExpression
                                ? ActionSupport.evaluateString(this.data, context, target) : this.data;
                        Tag parsed = new TagParser(new StringReader(realData)).readValue();
                        nbtPath.set(rootTag, parsed);
                    }
                    case MERGE -> {
                        String realData = this.dataIsExpression
                                ? ActionSupport.evaluateString(this.data, context, target) : this.data;
                        Tag parsed = new TagParser(new StringReader(realData)).readValue();
                        if (parsed instanceof CompoundTag toMerge) {
                            for (Tag element : nbtPath.getOrCreate(rootTag, CompoundTag::new)) {
                                if (element instanceof CompoundTag compound) {
                                    compound.merge(toMerge);
                                }
                            }
                        }
                    }
                    case REMOVE -> nbtPath.remove(rootTag);
                }
                if (this.unsafeModifySelf) {
                    target.load(rootTag);
                } else if (itemStack != null) {
                    if (target instanceof LivingEntity living) {
                        GunExtrasNbt.refreshModifierCache(itemStack, living);
                    }
                    if (target instanceof ServerPlayer player) {
                        player.inventoryMenu.broadcastChanges();
                    }
                }
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static final class MythicMobsSkill implements Action {
        private final String name;
        private final SelectorData caster;
        private final Map<String, String> parameters;
        private final @Nullable List<String> args;
        private final int delay;
        private boolean warnedUnavailable;

        public MythicMobsSkill(@Nullable YamlNode config) {
            this.name = ActionSupport.stringField(config, "name", "");
            this.caster = ActionSupport.selector(config, "caster");
            this.parameters = ActionSupport.stringMap(config, "parameters");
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
            if (!MythicMobsForge.isUsable()) {
                if (!this.warnedUnavailable) {
                    this.warnedUnavailable = true;
                    CustomGun.LOGGER.warn("[cgcmoverrider] MythicMobsSkill '{}' skipped: MythicMobs is unavailable", this.name);
                }
                return;
            }
            SelectorInstance casterInstance = new SelectorInstance(this.caster);
            casterInstance.prepare(context);
            Entity casterTarget = casterInstance.getTarget(context);
            if (casterTarget == null) {
                casterTarget = context.getSelf();
            }
            Map<String, String> evaluated = new LinkedHashMap<>();
            for (Map.Entry<String, String> entry : this.parameters.entrySet()) {
                String key = ExpressionHelper.parse(entry.getKey(), this.args, context, casterTarget);
                String value = ExpressionHelper.parse(entry.getValue(), this.args, context, casterTarget);
                if (key != null && value != null) {
                    evaluated.put(key, value);
                }
            }
            boolean success = MythicMobsForge.callSkill(this.name, casterTarget, context.getSelf(), evaluated);
            if (!success) {
                CustomGun.LOGGER.warn("[cgcmoverrider] MythicMobsSkill '{}' failed to execute", this.name);
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static final class SetAmmoType implements Action {
        private static final ThreadLocal<java.util.Set<ServerPlayer>> NOTIFYING_PLAYERS =
                ThreadLocal.withInitial(java.util.HashSet::new);

        private final @Nullable Integer index;
        private final @Nullable String ammoType;
        private final SelectorData selector;
        private final int delay;
        private final boolean preserveLoadedAmmo;
        private final boolean triggerSwitchAmmoEvent;

        public SetAmmoType(@Nullable YamlNode config) {
            this.index = ActionSupport.intOrNull(config, "index");
            this.ammoType = ActionSupport.stringOrNull(config, "ammoType");
            this.selector = ActionSupport.selector(config, "selector");
            this.delay = ActionSupport.intField(config, "delay", 0);
            this.preserveLoadedAmmo = ActionSupport.boolField(config, "preserveLoadedAmmo", false);
            this.triggerSwitchAmmoEvent = ActionSupport.boolField(config, "triggerSwitchAmmoEvent", false);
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
                if (this.ammoType != null) {
                    var ammoLocation = ResourceLocation.tryParse(this.ammoType);
                    if (ammoLocation != null) {
                        select(player, ammoLocation, context);
                    } else {
                        CustomGun.LOGGER.warn("[cgcmoverrider] SetAmmoType invalid ammoType '{}'", this.ammoType);
                    }
                } else if (this.index != null) {
                    ItemStack mainHand = player.getMainHandItem();
                    @Nullable IGun iGun = IGunGetter.fromItemStack(mainHand);
                    if (iGun == null) {
                        continue;
                    }
                    GunData gunData = GunExtraAmmoResolver.getGunData(mainHand);
                    if (gunData == null) {
                        continue;
                    }
                    List<GunExtraAmmo> extraAmmoList = GunExtraAmmoResolver.getExtraAmmoList(gunData, mainHand);
                    int realIndex = this.index - 1;
                    if (realIndex == -1) {
                        select(player, gunData.getAmmoLocation(), context);
                    } else if (realIndex >= 0) {
                        if (extraAmmoList.isEmpty()) {
                            continue;
                        }
                        var selected = extraAmmoList.get(realIndex % extraAmmoList.size()).ammoLocation();
                        if (selected != null) {
                            select(player, selected, context);
                        }
                    }
                }
            }
        }

        @NeedHumanReview
        @PureAiGenerated
        private void select(ServerPlayer player, @Nullable ResourceLocation ammoLocation, SkillContext context) {
            if (ammoLocation == null) {
                return;
            }
            if (!this.preserveLoadedAmmo) {
                GunAmmoSwitchService.switchAmmo(player, ammoLocation, true);
                return;
            }
            ItemStack stack = player.getMainHandItem();
            @Nullable IGun iGun = IGunGetter.fromItemStack(stack);
            GunData gunData = GunExtraAmmoResolver.getGunData(stack);
            if (iGun == null || gunData == null) {
                return;
            }
            if (!GunExtraAmmoResolver.isValidAmmoLocation(gunData, stack, ammoLocation)) {
                return;
            }
            var previousLocation = GunExtraAmmoResolver.getCurrentAmmoLocation(gunData, stack);
            GunExtrasNbt.setCurrentExtraAmmoLocation(stack, ammoLocation.equals(gunData.getAmmoLocation()) ? null : ammoLocation);
            ShooterGunModifierManager.postChangeEvent(player, stack);
            player.inventoryMenu.broadcastChanges();
            SendUtils.sendMessageToPlayer(player, S2CMessageSudoAction.of(S2CMessageSudoAction.Action.REFRESH_CACHE, 0));
            if (!this.triggerSwitchAmmoEvent || player.getMainHandItem() != stack
                    || java.util.Objects.equals(previousLocation, ammoLocation)
                    || !ammoLocation.equals(GunExtraAmmoResolver.getCurrentAmmoLocation(gunData, stack))) {
                return;
            }
            java.util.Set<ServerPlayer> active = NOTIFYING_PLAYERS.get();
            if (!active.add(player)) {
                return;
            }
            try {
                SkillManager.trigger(TriggerType.ON_SWITCH_AMMO, new SkillContext(player));
            } finally {
                active.remove(player);
                if (active.isEmpty()) {
                    NOTIFYING_PLAYERS.remove();
                }
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static final class SetAttachment implements Action {
        @NeedHumanReview
        @PureAiGenerated
        public enum Slot {
            SCOPE,
            MUZZLE,
            STOCK,
            GRIP,
            LASER,
            EXTENDED_MAG,
            MODULE
        }

        private final Slot slot;
        private final @Nullable String id;
        private final boolean remove;
        private final boolean enforce;
        private final SelectorData selector;
        private final int delay;
        private boolean warnedModule;

        public SetAttachment(@Nullable YamlNode config) {
            Slot parsed = ActionSupport.parseEnumLoose(Slot.class, ActionSupport.stringField(config, "slot", ""));
            if (parsed == null) {
                throw new IllegalArgumentException("Unknown SetAttachment slot '" + ActionSupport.stringField(config, "slot", "") + "'");
            }
            this.slot = parsed;
            this.id = ActionSupport.stringOrNull(config, "id");
            this.remove = ActionSupport.boolField(config, "remove", false);
            this.enforce = ActionSupport.boolField(config, "enforce", false);
            this.selector = ActionSupport.selector(config, "selector");
            this.delay = ActionSupport.intField(config, "delay", 0);
        }

        @Override
        @NeedHumanReview
        @PureAiGenerated
        public int getDelay() {
            return this.delay;
        }

        @NeedHumanReview
        @PureAiGenerated
        private @Nullable AttachmentCategory category() {
            return switch (this.slot) {
                case SCOPE -> AttachmentCategory.SCOPE;
                case MUZZLE -> AttachmentCategory.MUZZLE;
                case STOCK -> AttachmentCategory.STOCK;
                case GRIP -> AttachmentCategory.GRIP;
                case LASER -> AttachmentCategory.LASER;
                case EXTENDED_MAG -> AttachmentCategory.MAGAZINE;
                case MODULE -> IndexMetadata.getModuleCategory();
            };
        }

        @Override
        @NeedHumanReview
        @PureAiGenerated
        public void execute(Skill skill, SkillContext context) {
            AttachmentCategory category = category();
            if (category == null) {
                if (!this.warnedModule) {
                    this.warnedModule = true;
                    CustomGun.LOGGER.warn("[cgcmoverrider] SetAttachment module slot is unavailable: no module attachment category registered");
                }
                return;
            }
            SelectorInstance selectorInstance = new SelectorInstance(this.selector);
            selectorInstance.prepare(context);
            for (Entity target : selectorInstance.getTargets(context)) {
                if (!(target instanceof ServerPlayer player)) {
                    continue;
                }
                ItemStack mainHand = player.getMainHandItem();
                @Nullable IGun iGun = IGunGetter.fromItemStack(mainHand);
                if (iGun == null) {
                    continue;
                }
                if (!this.remove && this.id != null) {
                    var attachmentLocation = ResourceLocation.tryParse(this.id);
                    if (attachmentLocation == null) {
                        CustomGun.LOGGER.warn("[cgcmoverrider] SetAttachment invalid attachment id '{}'", this.id);
                        continue;
                    }
                    AttachmentIndexInstance attachmentIndex = ResourceApi.getAttachmentIndexInstance(attachmentLocation);
                    if (attachmentIndex == null) {
                        CustomGun.LOGGER.warn("[cgcmoverrider] SetAttachment unknown attachment id '{}'", this.id);
                        continue;
                    }
                    AttachmentCategory actualCategory = attachmentIndex.getPojo().getAttachmentCategory();
                    if (actualCategory != category) {
                        CustomGun.LOGGER.warn("[cgcmoverrider] SetAttachment attachment '{}' belongs to slot {}, not {}",
                                this.id, actualCategory.getCategoryName(), category.getCategoryName());
                        continue;
                    }
                    ItemStack attachmentItem = AttachmentTab.buildAttachmentItem(attachmentLocation, actualCategory);
                    @Nullable IAttachment iAttachment = IAttachmentGetter.fromItemStack(attachmentItem);
                    if (iAttachment == null) {
                        continue;
                    }
                    if (!this.enforce && !iGun.canInstallAttachment(mainHand, attachmentItem)) {
                        continue;
                    }
                    ItemStack oldAttachment = iGun.getAttachment(mainHand, category);
                    if (this.enforce) {
                        CompoundTag customData = NBTUtils.getCustomData(attachmentItem);
                        CompoundTag attachmentTag = customData == null ? null : NBTUtils.getCustomDataTag(customData);
                        if (attachmentTag == null) {
                            continue;
                        }
                        iGun.setAttachmentCustomDataTag(mainHand, category, attachmentTag);
                    } else if (!iGun.installAttachment(mainHand, attachmentItem)) {
                        continue;
                    }
                    if (category == AttachmentCategory.MAGAZINE) {
                        iGun.unloadAmmo(player, mainHand);
                    }
                    returnItem(player, oldAttachment);
                } else {
                    ItemStack oldAttachment = iGun.getAttachment(mainHand, category);
                    if (oldAttachment.isEmpty()) {
                        continue;
                    }
                    returnItem(player, oldAttachment);
                    iGun.removeAttachment(mainHand, category);
                    if (category == AttachmentCategory.MAGAZINE) {
                        iGun.unloadAmmo(player, mainHand);
                    }
                }
                ShooterGunModifierManager.postChangeEvent(player, mainHand);
                player.inventoryMenu.broadcastChanges();
            }
        }

        @NeedHumanReview
        @PureAiGenerated
        private static void returnItem(ServerPlayer player, ItemStack itemStack) {
            if (itemStack.isEmpty()) {
                return;
            }
            if (!player.getInventory().add(itemStack)) {
                player.drop(itemStack, true);
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static final class SetLockingPos implements Action {
        private final boolean clear;
        private final boolean fromSimpleMode;
        private final @Nullable String posX;
        private final @Nullable String posY;
        private final @Nullable String posZ;
        private final SelectorData selector;
        private final int delay;

        public SetLockingPos(@Nullable YamlNode config) {
            this.clear = ActionSupport.boolField(config, "clear", false);
            this.fromSimpleMode = ActionSupport.boolField(config, "fromSimpleMode", false);
            this.posX = ActionSupport.stringOrNull(config, "posX") == null ? "VarTargetPos[0]" : ActionSupport.stringOrNull(config, "posX");
            this.posY = ActionSupport.stringOrNull(config, "posY") == null ? "VarTargetPos[1]" : ActionSupport.stringOrNull(config, "posY");
            this.posZ = ActionSupport.stringOrNull(config, "posZ") == null ? "VarTargetPos[2]" : ActionSupport.stringOrNull(config, "posZ");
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
                if (this.clear) {
                    MissileManager.setSkillLockingPosition(player, null);
                    continue;
                }
                if (this.fromSimpleMode) {
                    ItemStack mainHand = player.getMainHandItem();
                    if (IGunGetter.fromItemStack(mainHand) == null) {
                        continue;
                    }
                    ShooterProperty property = ILivingShooterGetter.cgc$fromLivingEntity(player).cgc$getShooterProperty();
                    if (property == null || !property.isAiming) {
                        continue;
                    }
                    GunData gunData = GunExtraAmmoResolver.getGunData(mainHand);
                    _BulletData bulletData = GunExtraAmmoResolver.getCurrentBulletData(gunData, mainHand);
                    BulletExtraHolder extras = bulletData == null ? null : Extras.getBulletExtras(bulletData);
                    if (extras == null || !extras.missileData().isMissile()) {
                        continue;
                    }
                    Vec3 location = CameraTraceEvaluation.trace(context, player).location();
                    MissileManager.setSkillLockingPosition(player, location);
                } else {
                    double x = parseCoordinate(this.posX, context, player);
                    double y = parseCoordinate(this.posY, context, player);
                    double z = parseCoordinate(this.posZ, context, player);
                    MissileManager.setSkillLockingPosition(player, new Vec3(x, y, z));
                }
            }
        }

        @NeedHumanReview
        @PureAiGenerated
        private static double parseCoordinate(@Nullable String expression, SkillContext context, ServerPlayer target) {
            if (expression == null) {
                return 0.0;
            }
            try {
                String evaluated = ActionSupport.evaluateString(expression, context, target);
                return Double.parseDouble(evaluated.trim());
            } catch (RuntimeException ignored) {
                return 0.0;
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static final class SetLockingTarget implements Action {
        private final boolean fromRawSimpleMode;
        private final boolean fromSimpleMode;
        private final SelectorData target;
        private final SelectorData selector;
        private final int delay;

        public SetLockingTarget(@Nullable YamlNode config) {
            this.fromRawSimpleMode = ActionSupport.boolField(config, "fromRawSimpleMode", false);
            this.fromSimpleMode = ActionSupport.boolField(config, "fromSimpleMode", false);
            this.target = ActionSupport.selector(config, "target");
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
            SelectorInstance targetInstance = new SelectorInstance(this.target);
            targetInstance.prepare(context);
            for (Entity selected : selectorInstance.getTargets(context)) {
                if (!(selected instanceof ServerPlayer player)) {
                    continue;
                }
                Entity lockingTarget;
                if (this.fromRawSimpleMode) {
                    lockingTarget = LockingTargetResolver.resolve(player, LockingTargetResolver.Mode.RAW);
                } else if (this.fromSimpleMode) {
                    lockingTarget = LockingTargetResolver.resolve(player, LockingTargetResolver.Mode.SIMPLE);
                } else {
                    lockingTarget = targetInstance.getTarget(context);
                }
                MissileManager.setSkillLockingTarget(player, lockingTarget);
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static final class SetTexture implements Action {
        private final @Nullable String id;
        private final SelectorData selector;
        private final int delay;
        private boolean warnedLimitation;

        public SetTexture(@Nullable YamlNode config) {
            this.id = ActionSupport.stringOrNull(config, "id");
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
            if (!this.warnedLimitation) {
                this.warnedLimitation = true;
                CustomGun.LOGGER.warn("[cgcmoverrider] SetTexture only supports F25 whole-gun static texture override; F23/F26 attachment/model-part overrides are not implemented");
            }
            if (this.id != null && !this.id.isEmpty() && ResourceLocation.tryParse(this.id) == null) {
                CustomGun.LOGGER.warn("[cgcmoverrider] SetTexture invalid texture id '{}'", this.id);
                return;
            }
            SelectorInstance selectorInstance = new SelectorInstance(this.selector);
            selectorInstance.prepare(context);
            for (Entity target : selectorInstance.getTargets(context)) {
                if (!(target instanceof LivingEntity living)) {
                    continue;
                }
                ItemStack mainHand = living.getMainHandItem();
                if (IGunGetter.fromItemStack(mainHand) == null) {
                    continue;
                }
                GunExtrasNbt.setOverrideTexture(mainHand, this.id);
                if (living instanceof ServerPlayer player) {
                    player.inventoryMenu.broadcastChanges();
                }
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static final class SetSurfaceCamera implements Action {
        private final @Nullable String identifier;
        private final @Nullable String space;
        private final @Nullable String bone;
        private final @Nullable SelectorData anchorSelector;
        private final @Nullable String x;
        private final @Nullable String y;
        private final @Nullable String z;
        private final @Nullable String yaw;
        private final @Nullable String pitch;
        private final @Nullable String roll;
        private final @Nullable String durationMillis;
        private final @Nullable String fov;
        private final @Nullable String distance;
        private final @Nullable String vision;
        private final @Nullable String shaders;
        private final SelectorData selector;
        private final boolean remove;
        private final int delay;

        public SetSurfaceCamera(@Nullable YamlNode config) {
            this.identifier = ActionSupport.stringOrNull(config, "identifier");
            this.space = ActionSupport.stringOrNull(config, "space");
            this.bone = ActionSupport.stringOrNull(config, "bone");
            this.anchorSelector = ActionSupport.selectorOrNull(config, "anchor");
            this.x = ActionSupport.stringOrNull(config, "x");
            this.y = ActionSupport.stringOrNull(config, "y");
            this.z = ActionSupport.stringOrNull(config, "z");
            this.yaw = ActionSupport.stringOrNull(config, "yaw");
            this.pitch = ActionSupport.stringOrNull(config, "pitch");
            this.roll = ActionSupport.stringOrNull(config, "roll");
            this.durationMillis = ActionSupport.stringOrNull(config, "durationMillis");
            this.fov = ActionSupport.stringOrNull(config, "fov");
            this.distance = ActionSupport.stringOrNull(config, "distance");
            this.vision = ActionSupport.stringOrNull(config, "vision");
            this.shaders = ActionSupport.stringOrNull(config, "shaders");
            this.remove = ActionSupport.boolField(config, "remove", false);
            this.selector = ActionSupport.selector(config, "selector");
            this.delay = ActionSupport.intField(config, "delay", 0);
            if (!this.remove && this.identifier == null) {
                throw new IllegalArgumentException("SetSurfaceCamera requires an identifier");
            }
            if (this.identifier != null && ResourceLocation.tryParse(this.identifier) == null) {
                throw new IllegalArgumentException("Invalid surface identifier");
            }
            if (this.space != null && !java.util.Set.of("world", "player", "entity", "bone").contains(this.space)) {
                throw new IllegalArgumentException("Invalid surface camera space");
            }
            if (this.anchorSelector != null && this.space != null && !"entity".equals(this.space)) {
                throw new IllegalArgumentException("anchor belongs to entity space");
            }
            if (this.bone != null && (this.bone.isBlank() || (this.space != null && !"bone".equals(this.space)))) {
                throw new IllegalArgumentException("bone belongs to bone space");
            }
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
            SelectorInstance anchorInstance = null;
            if (this.anchorSelector != null) {
                anchorInstance = new SelectorInstance(this.anchorSelector);
                anchorInstance.prepare(context);
            }
            for (Entity target : selectorInstance.getTargets(context)) {
                if (!(target instanceof ServerPlayer recipient)) {
                    continue;
                }
                if (this.remove) {
                    SurfaceCameraService.remove(recipient, this.identifier);
                    continue;
                }
                if (this.identifier == null) {
                    continue;
                }
                Integer anchor = null;
                if (anchorInstance != null) {
                    Entity anchorEntity = anchorInstance.getTarget(context);
                    anchor = anchorEntity == null ? -1 : anchorEntity.getId();
                }
                SurfaceCameraUpdate update;
                try {
                    update = new SurfaceCameraUpdate(
                            this.space,
                            anchor,
                            ActionSupport.evaluateDoubleOrNull(this.x, context, recipient),
                            ActionSupport.evaluateDoubleOrNull(this.y, context, recipient),
                            ActionSupport.evaluateDoubleOrNull(this.z, context, recipient),
                            ActionSupport.evaluateFloatOrNull(this.yaw, context, recipient),
                            ActionSupport.evaluateFloatOrNull(this.pitch, context, recipient),
                            ActionSupport.evaluateFloatOrNull(this.roll, context, recipient),
                            ActionSupport.evaluateLongOrNull(this.durationMillis, context, recipient),
                            ActionSupport.evaluateFloatOrNull(this.fov, context, recipient),
                            ActionSupport.evaluateFloatOrNull(this.distance, context, recipient),
                            this.evaluateVision(context, recipient),
                            this.evaluateBoolean(this.shaders, context, recipient),
                            this.bone);
                } catch (IllegalArgumentException error) {
                    CustomGun.LOGGER.warn("[cgcmoverrider-debug] surface op=action_rejected id={} reason={}",
                            this.identifier, error.getMessage());
                    continue;
                }
                SurfaceCameraService.apply(recipient, this.identifier, update);
            }
        }

        @NeedHumanReview
        @PureAiGenerated
        private @Nullable String evaluateVision(SkillContext context, Entity recipient) {
            if (this.vision == null) {
                return null;
            }
            if (java.util.Set.of("normal", "night", "thermal").contains(this.vision)) {
                return this.vision;
            }
            return ActionSupport.evaluateString(this.vision, context, recipient);
        }

        @NeedHumanReview
        @PureAiGenerated
        private @Nullable Boolean evaluateBoolean(@Nullable String expression, SkillContext context, Entity recipient) {
            if (expression == null) {
                return null;
            }
            String evaluated = ActionSupport.evaluateString(expression, context, recipient).trim();
            if ("true".equalsIgnoreCase(evaluated)) {
                return Boolean.TRUE;
            }
            if ("false".equalsIgnoreCase(evaluated)) {
                return Boolean.FALSE;
            }
            throw new IllegalArgumentException("Invalid surface camera boolean expression: " + evaluated);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static final class ParticleEmitter implements Action {
        @NeedHumanReview
        @PureAiGenerated
        public enum Mode {
            SIGNAL,
            SMOKE,
            BALL,
            RING,
            SNOWSTORM
        }

        private final String type;
        private final Mode mode;
        private final SelectorData selector;
        private final String x;
        private final String y;
        private final String z;
        private final float radius;
        private final int maxNum;
        private final int duration;
        private final int startDelay;
        private final boolean blockSight;
        private final @Nullable String identifier;
        private final int delay;
        private boolean warnedLimitation;

        public ParticleEmitter(@Nullable YamlNode config) {
            this.type = ActionSupport.stringField(config, "type", "");
            Mode parsedMode = ActionSupport.parseEnum(Mode.class, ActionSupport.stringField(config, "mode", ""));
            if (parsedMode == null) {
                throw new IllegalArgumentException("ParticleEmitter requires a valid mode");
            }
            this.mode = parsedMode;
            this.selector = ActionSupport.selector(config, "selector");
            this.x = ActionSupport.stringField(config, "x", "");
            this.y = ActionSupport.stringField(config, "y", "");
            this.z = ActionSupport.stringField(config, "z", "");
            this.radius = ActionSupport.floatField(config, "radius", 0.0f);
            this.maxNum = ActionSupport.intField(config, "maxNum", 0);
            this.duration = ActionSupport.intField(config, "duration", 0);
            this.startDelay = ActionSupport.intField(config, "startDelay", 0);
            this.blockSight = ActionSupport.boolField(config, "blockSight", false);
            this.identifier = ActionSupport.stringOrNull(config, "identifier");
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
            if (!this.warnedLimitation) {
                this.warnedLimitation = true;
                CustomGun.LOGGER.warn("[cgcmoverrider] ParticleEmitter '{}' (mode {}) parsed but F19 particle runtime is not implemented; action ignored",
                        this.mode == Mode.SNOWSTORM ? String.valueOf(this.identifier) : this.type, this.mode);
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static final class ParticleUpdate implements Action {
        private final String identifier;
        private final SelectorData selector;
        private final boolean remove;
        private final int delay;
        private boolean warnedLimitation;

        public ParticleUpdate(@Nullable YamlNode config) {
            String parsedIdentifier = ActionSupport.stringOrNull(config, "identifier");
            if (parsedIdentifier == null || parsedIdentifier.isBlank()) {
                throw new IllegalArgumentException("ParticleUpdate requires an identifier");
            }
            this.identifier = parsedIdentifier;
            this.selector = ActionSupport.selector(config, "selector");
            this.remove = ActionSupport.boolField(config, "remove", false);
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
            if (!this.warnedLimitation) {
                this.warnedLimitation = true;
                CustomGun.LOGGER.warn("[cgcmoverrider] ParticleUpdate '{}' parsed but F19 particle runtime is not implemented; action ignored",
                        this.identifier);
            }
        }
    }
}
