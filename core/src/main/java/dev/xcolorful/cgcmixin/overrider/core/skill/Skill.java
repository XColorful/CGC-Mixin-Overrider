package dev.xcolorful.cgcmixin.overrider.core.skill;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.skill.action.Action;
import dev.xcolorful.cgcmixin.overrider.core.skill.action.ActionManager;
import dev.xcolorful.cgcmixin.overrider.core.skill.condition.SkillCondition;
import dev.xcolorful.cgcmixin.overrider.core.skill.context.SkillContext;
import dev.xcolorful.cgcmixin.overrider.core.skill.expression.ExpressionHelper;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.core.api.entity.IGunProjectile;
import dev.xcolorful.customgun.core.api.entity.projectile.IGunProjectileGetter;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.attachment.AttachmentCategory;
import dev.xcolorful.customgun.core.api.item.gun.IGunGetter;
import dev.xcolorful.customgun.core.api.resource.ResourceTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

/**
 * 技能运行时实例（对应上游 {@code Skill}）：负责配置/枪械/配件/Lore 匹配、条件求值、
 * 冷却与频率判断、动作执行及反向动作。
 */
@NeedHumanReview
@PureAiGenerated
public final class Skill {

    private static final Random GLOBAL_RANDOM = new Random();

    private final SkillConfig config;
    private final TriggerType trigger;
    private final Map<UUID, Integer> coolDownMap = new LinkedHashMap<>();
    private final List<Pattern> gunPatterns;
    private final List<Pattern> attachmentPatterns;
    private final @Nullable Pattern lorePattern;
    private final @Nullable Pattern namePattern;
    private volatile boolean active = true;

    public Skill(SkillConfig config) {
        this.config = config;
        TriggerType resolved = TriggerType.fromString(config.getTrigger());
        if (resolved == null) {
            throw new IllegalArgumentException("Unknown skill trigger: " + config.getTrigger());
        }
        this.trigger = resolved;
        if (config.getFlags().isUseRegex()) {
            this.gunPatterns = compilePatterns("Guns", config.getGuns());
            this.attachmentPatterns = compilePatterns("Attachments", config.getAttachments());
            this.lorePattern = compilePattern("Lore", config.getLore());
            this.namePattern = compilePattern("Name", config.getName());
        } else {
            this.gunPatterns = List.of();
            this.attachmentPatterns = List.of();
            this.lorePattern = null;
            this.namePattern = null;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public SkillConfig getConfig() {
        return this.config;
    }

    @NeedHumanReview
    @PureAiGenerated
    public TriggerType getTrigger() {
        return this.trigger;
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean isActive() {
        return this.active;
    }

    @NeedHumanReview
    @PureAiGenerated
    public void deactivate() {
        this.active = false;
        this.coolDownMap.clear();
    }

    @NeedHumanReview
    @PureAiGenerated
    public void clearCooldown(ServerPlayer player) {
        this.coolDownMap.remove(player.getUUID());
    }

    @NeedHumanReview
    @PureAiGenerated
    public void reportExecutionError(Throwable exception) {
        CustomGun.LOGGER.error("[cgcmoverrider] Failed to execute skill '{}' (trigger {})",
                this.config.getName(), this.trigger, exception);
    }

    private List<Pattern> compilePatterns(String field, @Nullable List<String> values) {
        if (values == null || values.isEmpty()) {
            return List.of();
        }
        List<Pattern> patterns = new ArrayList<>(values.size());
        for (String value : values) {
            Pattern pattern = compilePattern(field, value);
            if (pattern != null) {
                patterns.add(pattern);
            }
        }
        return patterns;
    }

    private @Nullable Pattern compilePattern(String field, String value) {
        if (!this.config.getFlags().isUseRegex()) {
            return null;
        }
        try {
            return Pattern.compile(value);
        } catch (PatternSyntaxException exception) {
            throw new IllegalArgumentException("Invalid regex in skill '" + this.config.getName()
                    + "' field '" + field + "': " + value, exception);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean checkMatchLore(ItemStack item) {
        if (!item.hasTag()) {
            return false;
        }
        var tag = item.getTag();
        if (tag == null || !tag.contains("display", 10)) {
            return false;
        }
        var displayTag = tag.getCompound("display");
        if (!displayTag.contains("Lore", 9)) {
            return false;
        }
        var loreList = displayTag.getList("Lore", 8);
        if (loreList.isEmpty()) {
            return false;
        }
        for (int i = 0; i < loreList.size(); i++) {
            String raw = loreList.getString(i);
            Component component = Component.Serializer.fromJson(raw);
            if (component == null) {
                continue;
            }
            String lore = component.getString();
            if (this.lorePattern != null ? this.lorePattern.matcher(lore).matches() : lore.contains(this.config.getLore())) {
                return true;
            }
        }
        return false;
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean checkMatchGun(ItemStack item) {
        if (this.config.getGuns() == null || this.config.getGuns().isEmpty()) {
            return false;
        }
        @Nullable IGun iGun = IGunGetter.fromItemStack(item);
        if (iGun == null) {
            return false;
        }
        String gunId = iGun.getGunLocation(item).toString();
        if (this.config.getFlags().isUseRegex()) {
            return this.gunPatterns.stream().anyMatch(pattern -> pattern.matcher(gunId).matches());
        }
        return this.config.getGuns().contains(gunId);
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean checkMatchAttachment(ItemStack item) {
        if (this.config.getAttachments() == null || this.config.getAttachments().isEmpty()) {
            return false;
        }
        @Nullable IGun iGun = IGunGetter.fromItemStack(item);
        if (iGun == null) {
            return false;
        }
        for (AttachmentCategory category : AttachmentCategory.values()) {
            if (category == AttachmentCategory.NONE) {
                continue;
            }
            for (var attachmentId : List.of(
                    iGun.getAttachmentLocation(item, category),
                    iGun.getBuiltinAttachmentLocation(item, category))) {
                if (attachmentId == null || attachmentId.equals(ResourceTag.NULL_LOCATION)) {
                    continue;
                }
                String id = attachmentId.toString();
                boolean matched = this.config.getFlags().isUseRegex()
                        ? this.attachmentPatterns.stream().anyMatch(pattern -> pattern.matcher(id).matches())
                        : this.config.getAttachments().contains(id);
                if (matched) {
                    return true;
                }
            }
        }
        return false;
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean checkMatchConfig(ItemStack item) {
        @Nullable IGun iGun = IGunGetter.fromItemStack(item);
        if (iGun == null) {
            return false;
        }
        List<String> skills = PackSkillsManager.getSkills(iGun.getGunLocation(item));
        if (this.config.getFlags().isUseRegex()) {
            return this.namePattern != null && skills.stream().anyMatch(name -> this.namePattern.matcher(name).matches());
        }
        return skills.contains(this.config.getName());
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean checkCondition(SkillContext context, int magicNum) {
        if (!this.active) {
            return false;
        }
        MinecraftServer server = CustomGun.getMinecraftServer();
        int currentTime = server == null ? 0 : server.getTickCount();
        String cooldownGroup = this.config.getFlags().getCooldownGroup();
        if (cooldownGroup != null) {
            if (currentTime <= SkillManager.getGlobalCooldownUntil(context.getSelf(), cooldownGroup)) {
                return false;
            }
        } else if (this.config.getFlags().getCooldown() > 0) {
            int lastTime = this.coolDownMap.getOrDefault(context.getSelf().getUUID(), 0);
            if (currentTime - lastTime <= this.config.getFlags().getCooldown()) {
                return false;
            }
        }

        if (this.trigger == TriggerType.ON_PLAYER_TICK && this.config.getFlags().getFrequency() != 0
                && context.getSelf().tickCount % this.config.getFlags().getFrequency() != 0) {
            return false;
        }

        ItemStack item = resolveSourceItem(context, magicNum);
        if (!checkMatchConfig(item) && !checkMatchGun(item) && !checkMatchAttachment(item)
                && !checkMatchLore(item)) {
            return false;
        }

        List<Boolean> results = new ArrayList<>(this.config.getConditions().size());
        for (SkillCondition condition : this.config.getConditions()) {
            results.add(condition.check(context));
        }
        return ExpressionHelper.evaluateConditionExpression(this.config.getFlags().getConditionExpression(),
                results, context, context.getTarget());
    }

    private ItemStack resolveSourceItem(SkillContext context, int magicNum) {
        ServerPlayer self = context.getSelf();
        if (this.trigger == TriggerType.ON_OFF_HAND) {
            return self.getOffhandItem();
        }
        if (this.trigger == TriggerType.ON_HOT_BAR || this.trigger == TriggerType.ON_SIGNAL) {
            if (magicNum >= 0 && magicNum < self.getInventory().getContainerSize()) {
                return self.getInventory().getItem(magicNum);
            }
            return ItemStack.EMPTY;
        }
        if (this.config.getFlags().isStrictSourceMode()) {
            var bullet = context.getBullet();
            if (bullet != null) {
                IGunProjectile projectile = IGunProjectileGetter.fromEntity(bullet);
                if (projectile != null) {
                    var gunLocation = projectile.getGunLocation(bullet);
                    if (gunLocation != null && !gunLocation.equals(ResourceTag.NULL_LOCATION)) {
                        ItemStack mainHand = self.getMainHandItem();
                        @Nullable IGun iGun = IGunGetter.fromItemStack(mainHand);
                        if (iGun != null && gunLocation.equals(iGun.getGunLocation(mainHand))) {
                            return mainHand;
                        }
                    }
                }
            }
        }
        return self.getMainHandItem();
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean triggerAction(SkillContext context) {
        return this.triggerAction(context, -1);
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean triggerAction(SkillContext context, int magicNum) {
        if (!this.active) {
            return false;
        }
        MinecraftServer server = CustomGun.getMinecraftServer();
        int currentTime = server == null ? 0 : server.getTickCount();
        if (this.config.getFlags().getCooldown() > 0) {
            String cooldownGroup = this.config.getFlags().getCooldownGroup();
            if (cooldownGroup == null) {
                this.coolDownMap.put(context.getSelf().getUUID(), currentTime);
            } else {
                SkillManager.putGlobalCooldownUntil(context.getSelf(), cooldownGroup,
                        currentTime + this.config.getFlags().getCooldown());
            }
        }
        if (this.config.getFlags().getTriggerProbability() <= 0) {
            return false;
        }
        if (this.config.getFlags().getTriggerProbability() < 100) {
            int rand = GLOBAL_RANDOM.nextInt(1, 101);
            if (rand > this.config.getFlags().getTriggerProbability()) {
                return false;
            }
        }

        context.setGun(this.resolveSourceItem(context, magicNum));
        this.runActions(context);

        int repeatTimes = this.config.getFlags().getRepeatTimes();
        if (repeatTimes > 0) {
            int repeatDelay = this.config.getFlags().getRepeatDelay();
            if (repeatDelay <= 0) {
                for (int i = 0; i < repeatTimes; i++) {
                    this.runActions(context);
                }
            } else {
                this.scheduleRepeats(context, repeatTimes, repeatDelay);
            }
        }
        return true;
    }

    private void runActions(SkillContext context) {
        for (Action action : this.config.getActions()) {
            ActionManager.performAction(action, this, context);
        }
    }

    private void scheduleRepeats(SkillContext context, int repeatTimes, int repeatDelay) {
        final int[] remaining = {repeatTimes};
        Runnable[] runner = new Runnable[1];
        runner[0] = () -> {
            if (!this.active) {
                return;
            }
            this.runActions(context);
            remaining[0]--;
            if (remaining[0] > 0) {
                SkillScheduler.schedule(this, context.getSelf(), repeatDelay, runner[0]);
            }
        };
        SkillScheduler.schedule(this, context.getSelf(), repeatDelay, runner[0]);
    }

    @NeedHumanReview
    @PureAiGenerated
    public void triggerReverseAction(SkillContext context) {
        if (!this.active || !this.config.hasReverseAction()) {
            return;
        }
        for (Action action : this.config.getReverseActions()) {
            ActionManager.performAction(action, this, context);
        }
    }
}
