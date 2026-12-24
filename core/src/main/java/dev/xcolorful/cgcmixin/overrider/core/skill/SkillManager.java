package dev.xcolorful.cgcmixin.overrider.core.skill;

import dev.xcolorful.cgcmixin.overrider.core.action.ActionLockManager;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.skill.action.ActionConfig;
import dev.xcolorful.cgcmixin.overrider.core.skill.condition.ConditionConfig;
import dev.xcolorful.cgcmixin.overrider.core.skill.condition.NamedConditionStore;
import dev.xcolorful.cgcmixin.overrider.core.skill.context.SkillContext;
import dev.xcolorful.cgcmixin.overrider.core.skill.reload.PlainSkillDefinitionType;
import dev.xcolorful.cgcmixin.overrider.core.skill.reload.SkillDefinitionSourceGroup;
import dev.xcolorful.cgcmixin.overrider.core.skill.reload.SkillReloadCounts;
import dev.xcolorful.customgun.CustomGun;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.EnumMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * 技能管理器（对应上游 {@code SkillManager}）：管理已加载技能/命名条件/命名动作、重载事务、
 * 触发/反向触发、频率与保持检查、冷却组与取消状态。
 */
@NeedHumanReview
@PureAiGenerated
public final class SkillManager {

    private static final EnumMap<TriggerType, List<Skill>> LOADED_SKILLS = new EnumMap<>(TriggerType.class);
    private static final Map<ScopedDefinitionName, ConditionConfig> LOADED_CHAIN_CONDITIONS = new LinkedHashMap<>();
    private static final Map<ScopedDefinitionName, ActionConfig> LOADED_CHAIN_ACTIONS = new LinkedHashMap<>();

    private static final List<ContextSkillPair> KEEP_CHECK_LIST = new ArrayList<>();
    private static final Map<ServerPlayer, List<ContextSkillPair>> KEEP_TRIGGER_MAP = new LinkedHashMap<>();
    private static final Map<ServerPlayer, List<ReverseContext>> REVERSE_CHECK_MAP = new LinkedHashMap<>();
    private static final Map<ServerPlayer, Set<ReverseContext>> QUIT_TRIGGER_MAP = new LinkedHashMap<>();
    private static final Map<ServerPlayer, List<SkillCancelStatus>> CANCEL_SKILL_MAP = new LinkedHashMap<>();
    private static final Map<CooldownKey, Integer> GLOBAL_COOLDOWN_GROUP_MAP = new LinkedHashMap<>();

    private static @Nullable SkillReloadCandidate reloadCandidate;
    private static @Nullable SkillReloadCandidate optionalSourceCheckpoint;
    private static SkillDefinitionSource appendSource = new SkillDefinitionSource(SkillDefinitionSourceGroup.LOCAL, "local:api");

    static {
        for (TriggerType type : TriggerType.values()) {
            LOADED_SKILLS.put(type, new ArrayList<>());
        }
    }

    private SkillManager() {
    }

    public record ContextSkillPair(SkillContext context, Skill skill, int magicNum, int time) {
    }

    public static final class ReverseContext {
        final Skill skill;
        final int magicNum;
        SkillContext context;
        boolean failed;

        ReverseContext(SkillContext context, Skill skill, int magicNum) {
            this.context = context;
            this.skill = skill;
            this.magicNum = magicNum;
        }

        boolean samePair(Skill otherSkill, int otherMagicNum) {
            return this.skill == otherSkill && this.magicNum == otherMagicNum;
        }
    }

    public static final class SkillCancelStatus {
        final String skill;
        int duration;

        SkillCancelStatus(String skill, int duration) {
            this.skill = skill;
            this.duration = duration;
        }
    }

    private record CooldownKey(UUID playerId, String group) {
    }

    private record SkillDefinitionSource(SkillDefinitionSourceGroup group, String description) {
    }

    private static final class SkillReloadCandidate {
        final EnumMap<TriggerType, List<Skill>> skills = new EnumMap<>(TriggerType.class);
        final Map<ScopedDefinitionName, ConditionConfig> conditions = new LinkedHashMap<>();
        final Map<ScopedDefinitionName, ActionConfig> actions = new LinkedHashMap<>();
        final List<SkillDefinitionSource> skillSources = new ArrayList<>();
        final Map<ScopedDefinitionName, SkillDefinitionSource> conditionSources = new LinkedHashMap<>();
        final Map<ScopedDefinitionName, SkillDefinitionSource> actionSources = new LinkedHashMap<>();
        final Map<String, SkillDefinitionSource> definitionDigests = new LinkedHashMap<>();
        final List<String> errors = new ArrayList<>();

        SkillReloadCandidate() {
            for (TriggerType type : TriggerType.values()) {
                this.skills.put(type, new ArrayList<>());
            }
        }

        SkillReloadCandidate copy() {
            SkillReloadCandidate copy = new SkillReloadCandidate();
            this.skills.forEach((type, list) -> copy.skills.put(type, new ArrayList<>(list)));
            copy.conditions.putAll(this.conditions);
            copy.actions.putAll(this.actions);
            copy.skillSources.addAll(this.skillSources);
            copy.conditionSources.putAll(this.conditionSources);
            copy.actionSources.putAll(this.actionSources);
            copy.definitionDigests.putAll(this.definitionDigests);
            copy.errors.addAll(this.errors);
            return copy;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void clear() {
        for (List<Skill> skills : LOADED_SKILLS.values()) {
            skills.forEach(Skill::deactivate);
            skills.clear();
        }
        SkillScheduler.clear();
        KEEP_CHECK_LIST.clear();
        KEEP_TRIGGER_MAP.clear();
        REVERSE_CHECK_MAP.clear();
        QUIT_TRIGGER_MAP.clear();
        CANCEL_SKILL_MAP.clear();
        GLOBAL_COOLDOWN_GROUP_MAP.clear();
        LOADED_CHAIN_CONDITIONS.clear();
        LOADED_CHAIN_ACTIONS.clear();
        NamedConditionStore.clear();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void beginReload() {
        discardReload();
        reloadCandidate = new SkillReloadCandidate();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void beginOptionalSource(SkillDefinitionSourceGroup group, String description) {
        SkillReloadCandidate candidate = requireCandidate();
        if (optionalSourceCheckpoint != null) {
            throw new IllegalStateException("An optional skill source is already active");
        }
        optionalSourceCheckpoint = candidate.copy();
        appendSource = new SkillDefinitionSource(group, description);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void commitOptionalSource() {
        if (optionalSourceCheckpoint == null) {
            throw new IllegalStateException("No optional skill source is active");
        }
        optionalSourceCheckpoint = null;
        appendSource = new SkillDefinitionSource(SkillDefinitionSourceGroup.LOCAL, "local:api");
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void rollbackOptionalSource() {
        SkillReloadCandidate checkpoint = optionalSourceCheckpoint;
        if (checkpoint == null) {
            throw new IllegalStateException("No optional skill source is active");
        }
        SkillReloadCandidate candidate = reloadCandidate;
        if (candidate != null) {
            for (List<Skill> skills : candidate.skills.values()) {
                for (Skill skill : skills) {
                    boolean existed = checkpoint.skills.values().stream().anyMatch(list -> list.contains(skill));
                    if (!existed) {
                        skill.deactivate();
                    }
                }
            }
        }
        reloadCandidate = checkpoint;
        optionalSourceCheckpoint = null;
        appendSource = new SkillDefinitionSource(SkillDefinitionSourceGroup.LOCAL, "local:api");
    }

    @NeedHumanReview
    @PureAiGenerated
    public static <T> T withAppendSource(SkillDefinitionSourceGroup group, String description,
                                         java.util.function.Supplier<T> block) {
        SkillDefinitionSource previous = appendSource;
        appendSource = new SkillDefinitionSource(group, description);
        try {
            return block.get();
        } finally {
            appendSource = previous;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void appendPlainData(int type, byte[] data, SkillDefinitionSourceGroup group, String description) {
        SkillDefinitionSource source = new SkillDefinitionSource(group, description);
        SkillReloadCandidate candidate = requireCandidate();
        try {
            appendToCandidate(candidate, type, data, source);
        } catch (Exception exception) {
            reportDefinitionError(source.description, exception);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean hasReloadErrors() {
        return reloadCandidate != null && !reloadCandidate.errors.isEmpty();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static List<String> getReloadErrors() {
        return reloadCandidate == null ? List.of() : List.copyOf(reloadCandidate.errors);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static SkillReloadCounts publishReload() {
        SkillReloadCandidate candidate = requireCandidate();
        if (!candidate.errors.isEmpty()) {
            throw new IllegalStateException("Cannot publish a skill reload candidate with errors");
        }
        if (optionalSourceCheckpoint != null) {
            throw new IllegalStateException("Cannot publish while an optional skill source is active");
        }
        int serverSkills = 0;
        int packSkills = 0;
        for (SkillDefinitionSource source : candidate.skillSources) {
            if (source.group == SkillDefinitionSourceGroup.LOCAL || source.group == SkillDefinitionSourceGroup.SERVER_NATIVE) {
                serverSkills++;
            } else {
                packSkills++;
            }
        }
        clear();
        candidate.skills.forEach((trigger, skills) -> LOADED_SKILLS.put(trigger, new ArrayList<>(skills)));
        LOADED_CHAIN_CONDITIONS.putAll(candidate.conditions);
        LOADED_CHAIN_ACTIONS.putAll(candidate.actions);
        NamedConditionStore.putAll(candidate.conditions);
        reloadCandidate = null;
        appendSource = new SkillDefinitionSource(SkillDefinitionSourceGroup.LOCAL, "local:api");
        return new SkillReloadCounts(serverSkills, packSkills);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void discardReload() {
        if (reloadCandidate != null) {
            for (List<Skill> skills : reloadCandidate.skills.values()) {
                skills.forEach(Skill::deactivate);
            }
        }
        reloadCandidate = null;
        optionalSourceCheckpoint = null;
        appendSource = new SkillDefinitionSource(SkillDefinitionSourceGroup.LOCAL, "local:api");
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void appendData(int type, byte[] data) {
        try {
            if (reloadCandidate == null) {
                appendToLoadedData(type, data);
            } else {
                appendToCandidate(reloadCandidate, type, data, appendSource);
            }
        } catch (Exception exception) {
            reportDefinitionError(appendSource.description, exception);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void reportReloadError(String source, Exception exception) {
        reportLoadError(source, exception, true);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void reportDefinitionError(String source, Exception exception) {
        reportLoadError(source, exception, false);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void reportCurrentSourceError(String entry, Exception exception) {
        reportDefinitionError(appendSource.description + ":" + entry, exception);
    }

    private static void reportLoadError(String source, Exception exception, boolean fatal) {
        String detail = exception.getMessage();
        if (detail == null || detail.isBlank()) {
            detail = exception.getClass().getSimpleName();
        }
        String message = "Failed to load " + source + ": " + detail;
        if (fatal && reloadCandidate != null) {
            reloadCandidate.errors.add(message);
        }
        CustomGun.LOGGER.error("[cgcmoverrider] {}", message, exception);
    }

    private static SkillReloadCandidate requireCandidate() {
        if (reloadCandidate == null) {
            throw new IllegalStateException("No skill reload candidate is active");
        }
        return reloadCandidate;
    }

    private static void appendToCandidate(SkillReloadCandidate candidate, int type, byte[] data,
                                          SkillDefinitionSource source) throws Exception {
        String digest = digest(type, data);
        SkillDefinitionSource previousSource = candidate.definitionDigests.get(digest);
        if (previousSource != null && isNativeSource(previousSource.group) != isNativeSource(source.group)) {
            return;
        }
        String scope = definitionScope(source.description);
        DefinitionScope.with(scope, () -> {
            try {
                PlainSkillDefinitionType definitionType = plainType(type);
                String yaml = new String(data, StandardCharsets.UTF_8);
                switch (definitionType) {
                    case SKILL -> {
                        Skill skill = new Skill(SkillConfig.parse(yaml));
                        candidate.skillSources.add(source);
                        candidate.skills.get(skill.getTrigger()).add(skill);
                    }
                    case CONDITION -> {
                        ConditionConfig config = ConditionConfig.parse(yaml);
                        ScopedDefinitionName key = new ScopedDefinitionName(scope, config.getName());
                        SkillDefinitionSource previous = candidate.conditionSources.get(key);
                        if (previous != null) {
                            throw new IllegalStateException("Duplicate condition name '" + config.getName()
                                    + "' in scope '" + scope + "' from " + source.description
                                    + "; already defined by " + previous.description);
                        }
                        candidate.conditionSources.put(key, source);
                        candidate.conditions.put(key, config);
                    }
                    case ACTION -> {
                        ActionConfig config = ActionConfig.parse(yaml);
                        ScopedDefinitionName key = new ScopedDefinitionName(scope, config.getName());
                        SkillDefinitionSource previous = candidate.actionSources.get(key);
                        if (previous != null) {
                            throw new IllegalStateException("Duplicate action name '" + config.getName()
                                    + "' in scope '" + scope + "' from " + source.description
                                    + "; already defined by " + previous.description);
                        }
                        candidate.actionSources.put(key, source);
                        candidate.actions.put(key, config);
                    }
                }
                candidate.definitionDigests.put(digest, source);
            } catch (RuntimeException exception) {
                throw exception;
            } catch (Exception exception) {
                throw new RuntimeException(exception);
            }
        });
    }

    private static void appendToLoadedData(int type, byte[] data) {
        String scope = definitionScope(appendSource.description);
        DefinitionScope.with(scope, () -> {
            String yaml = new String(data, StandardCharsets.UTF_8);
            switch (plainType(type)) {
                case SKILL -> registerSkill(new Skill(SkillConfig.parse(yaml)));
                case CONDITION -> registerCondition(ConditionConfig.parse(yaml));
                case ACTION -> registerAction(ActionConfig.parse(yaml));
            }
        });
    }

    private static PlainSkillDefinitionType plainType(int type) {
        return switch (type) {
            case 0 -> PlainSkillDefinitionType.SKILL;
            case 1 -> PlainSkillDefinitionType.CONDITION;
            case 2 -> PlainSkillDefinitionType.ACTION;
            default -> throw new IllegalArgumentException("Unknown skill definition type " + type);
        };
    }

    private static String digest(int type, byte[] data) throws NoSuchAlgorithmException {
        byte[] hash = MessageDigest.getInstance("SHA-256").digest(data);
        return type + ":" + Base64.getEncoder().encodeToString(hash);
    }

    private static String definitionScope(String source) {
        if (source.startsWith("resource:")) {
            String rest = source.substring("resource:".length());
            int separator = rest.indexOf(':');
            return separator > 0 ? rest.substring(0, separator) : rest;
        }
        if (source.startsWith("local:")) {
            return "local";
        }
        if (source.startsWith("native:")) {
            return source.substring("native:".length());
        }
        return source;
    }

    private static boolean isNativeSource(SkillDefinitionSourceGroup group) {
        return group == SkillDefinitionSourceGroup.SERVER_NATIVE || group == SkillDefinitionSourceGroup.HYBRID_NATIVE;
    }

    private static String[] resolveDefinitionName(String reference, @Nullable String scope) {
        int separator = reference.indexOf(':');
        if (separator > 0) {
            return new String[]{reference.substring(0, separator), reference.substring(separator + 1)};
        }
        return new String[]{scope, reference};
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable ActionConfig resolveChainAction(String reference, @Nullable String scope) {
        String[] parts = resolveDefinitionName(reference, scope);
        if (parts[0] != null) {
            ActionConfig exact = LOADED_CHAIN_ACTIONS.get(new ScopedDefinitionName(parts[0], parts[1]));
            if (exact != null) {
                return exact;
            }
        }
        ActionConfig match = null;
        int matches = 0;
        for (Map.Entry<ScopedDefinitionName, ActionConfig> entry : LOADED_CHAIN_ACTIONS.entrySet()) {
            if (entry.getKey().name().equals(parts[1])) {
                match = entry.getValue();
                matches++;
            }
        }
        return matches == 1 ? match : null;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable ConditionConfig resolveChainCondition(String reference, @Nullable String scope) {
        return NamedConditionStore.resolve(reference, scope);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void registerSkill(Skill skill) {
        LOADED_SKILLS.get(skill.getTrigger()).add(skill);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void registerCondition(ConditionConfig condition) {
        String scope = DefinitionScope.getCurrent() == null ? "local" : DefinitionScope.getCurrent();
        ScopedDefinitionName key = new ScopedDefinitionName(scope, condition.getName());
        LOADED_CHAIN_CONDITIONS.put(key, condition);
        NamedConditionStore.put(key, condition);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void registerAction(ActionConfig action) {
        String scope = DefinitionScope.getCurrent() == null ? "local" : DefinitionScope.getCurrent();
        LOADED_CHAIN_ACTIONS.put(new ScopedDefinitionName(scope, action.getName()), action);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void trigger(TriggerType type, SkillContext context) {
        trigger(type, context, -1);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void trigger(TriggerType type, SkillContext context, int magicNum) {
        triggerSpecificType(type, context, magicNum);
        for (TriggerType superType : type.getSuperTypes()) {
            triggerSpecificType(superType, context, magicNum);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void triggerSpecificType(TriggerType type, SkillContext context, int magicNum) {
        if (type.isReversible()) {
            ActionLockManager.notifyStatusEntry(context.getSelf(), type.name());
        }
        List<Skill> snapshot = LOADED_SKILLS.get(type);
        if (snapshot == null) {
            return;
        }
        for (Skill skill : new ArrayList<>(snapshot)) {
            try {
                if (!skill.isActive()) {
                    continue;
                }
                if (skill.getConfig().getFlags().isBypassFirstConditionCheck() || skill.checkCondition(context, magicNum)) {
                    int keepCheckTimes = skill.getConfig().getFlags().getKeepCheckTimes();
                    if (keepCheckTimes > 0) {
                        boolean exists = KEEP_CHECK_LIST.stream().anyMatch(entry ->
                                entry.context().getSelf() == context.getSelf() && entry.skill() == skill
                                        && entry.magicNum() == magicNum);
                        if (!exists) {
                            KEEP_CHECK_LIST.add(new ContextSkillPair(context, skill, magicNum, keepCheckTimes));
                        }
                    } else if (skill.getConfig().getFlags().getFrequency() > 0 && skill.getTrigger().isReversible()) {
                        triggerFrequentAction(context, skill, magicNum);
                    } else {
                        triggerActionDirectly(context, skill, magicNum);
                    }
                } else {
                    triggerActionFailed(context, skill, magicNum);
                }
            } catch (RuntimeException exception) {
                skill.reportExecutionError(exception);
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void triggerFrequentAction(SkillContext context, Skill skill, int magicNum) {
        if (!skill.isActive()) {
            return;
        }
        List<ContextSkillPair> list = KEEP_TRIGGER_MAP.computeIfAbsent(context.getSelf(), key -> new ArrayList<>());
        boolean exists = list.stream().anyMatch(pair -> pair.skill() == skill && pair.magicNum() == magicNum);
        if (!exists) {
            list.add(new ContextSkillPair(context, skill, magicNum, 0));
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void triggerActionDirectly(SkillContext context, Skill skill, int magicNum) {
        boolean triggered = skill.triggerAction(context, magicNum);
        if (!skill.isActive()) {
            return;
        }
        if (triggered) {
            addReverse(context, skill, magicNum);
        } else {
            triggerActionFailed(context, skill, magicNum);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void triggerActionFailed(SkillContext context, Skill skill, int magicNum) {
        if (!skill.isActive()) {
            return;
        }
        if (!skill.getConfig().has(ReverseTriggerCondition.NEED_TRIGGER_ONCE)
                && !skill.getConfig().has(ReverseTriggerCondition.NEED_NO_FAIL)) {
            addReverse(context, skill, magicNum);
        }
        if (skill.getConfig().has(ReverseTriggerCondition.NEED_NO_FAIL)) {
            markReverseFailed(context, skill, magicNum);
        }
    }

    private static void addReverse(SkillContext context, Skill skill, int magicNum) {
        if (!skill.getConfig().hasReverseAction()) {
            return;
        }
        if (skill.getTrigger().isReversible()) {
            List<ReverseContext> list = REVERSE_CHECK_MAP.computeIfAbsent(context.getSelf(), key -> new ArrayList<>());
            if (list.stream().noneMatch(pair -> pair.samePair(skill, magicNum))) {
                list.add(new ReverseContext(context, skill, magicNum));
            }
        } else {
            Set<ReverseContext> set = QUIT_TRIGGER_MAP.computeIfAbsent(context.getSelf(), key -> new LinkedHashSet<>());
            if (set.stream().noneMatch(pair -> pair.samePair(skill, magicNum))) {
                set.add(new ReverseContext(context, skill, magicNum));
            }
        }
    }

    private static void markReverseFailed(SkillContext context, Skill skill, int magicNum) {
        if (!skill.getConfig().hasReverseAction()) {
            return;
        }
        if (skill.getTrigger().isReversible()) {
            List<ReverseContext> list = REVERSE_CHECK_MAP.computeIfAbsent(context.getSelf(), key -> new ArrayList<>());
            ReverseContext pair = list.stream().filter(item -> item.samePair(skill, magicNum)).findFirst().orElse(null);
            if (pair == null) {
                pair = new ReverseContext(context, skill, magicNum);
                list.add(pair);
            }
            pair.failed = true;
        } else {
            Set<ReverseContext> set = QUIT_TRIGGER_MAP.computeIfAbsent(context.getSelf(), key -> new LinkedHashSet<>());
            ReverseContext pair = set.stream().filter(item -> item.samePair(skill, magicNum)).findFirst().orElse(null);
            if (pair == null) {
                pair = new ReverseContext(context, skill, magicNum);
                set.add(pair);
            }
            pair.failed = true;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void triggerReverse(TriggerType type, SkillContext context) {
        triggerReverse(type, context, -1);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void triggerReverse(TriggerType type, SkillContext context, int magicNum) {
        if (type.isReversible()) {
            ActionLockManager.notifyStatusLeave(context.getSelf(), type.name());
        }
        List<ContextSkillPair> keepTriggerList = KEEP_TRIGGER_MAP.get(context.getSelf());
        if (keepTriggerList != null) {
            keepTriggerList.removeIf(pair -> pair.skill().getTrigger() == type && pair.magicNum() == magicNum);
        }
        List<ReverseContext> reverseList = REVERSE_CHECK_MAP.get(context.getSelf());
        if (reverseList != null) {
            for (int i = reverseList.size() - 1; i >= 0; i--) {
                ReverseContext pair = reverseList.get(i);
                if (pair.skill.getTrigger() == type && pair.magicNum == magicNum) {
                    reverseList.remove(i);
                    if (!pair.failed) {
                        pair.skill.triggerReverseAction(pair.context);
                    }
                }
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void cancelSkill(ServerPlayer player, String skillName, int duration, boolean runRemainingTasks) {
        if (duration > 0) {
            List<SkillCancelStatus> cancelList = CANCEL_SKILL_MAP.computeIfAbsent(player, key -> new ArrayList<>());
            SkillCancelStatus status = cancelList.stream().filter(item -> item.skill.equals(skillName)).findFirst().orElse(null);
            if (status == null) {
                cancelList.add(new SkillCancelStatus(skillName, duration));
            } else {
                status.duration = duration;
            }
        }
        SkillScheduler.cancelForPlayer(player, skillName, runRemainingTasks);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean shouldCancel(ServerPlayer player, Skill skill) {
        List<SkillCancelStatus> list = CANCEL_SKILL_MAP.get(player);
        return list != null && list.stream().anyMatch(status -> status.skill.equals(skill.getConfig().getName()));
    }

    @NeedHumanReview
    @PureAiGenerated
    public static int getGlobalCooldownUntil(ServerPlayer player, String group) {
        return GLOBAL_COOLDOWN_GROUP_MAP.getOrDefault(new CooldownKey(player.getUUID(), group), 0);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void putGlobalCooldownUntil(ServerPlayer player, String group, int until) {
        GLOBAL_COOLDOWN_GROUP_MAP.put(new CooldownKey(player.getUUID(), group), until);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void onServerTick() {
        for (int i = KEEP_CHECK_LIST.size() - 1; i >= 0; i--) {
            if (i >= KEEP_CHECK_LIST.size()) {
                continue;
            }
            ContextSkillPair pair = KEEP_CHECK_LIST.get(i);
            Skill skill = pair.skill();
            try {
                if (skill.checkCondition(pair.context(), pair.magicNum())) {
                    int remaining = pair.time() - 1;
                    KEEP_CHECK_LIST.set(i, new ContextSkillPair(pair.context(), pair.skill(), pair.magicNum(), remaining));
                    if (remaining <= 0) {
                        KEEP_CHECK_LIST.remove(i);
                        triggerActionDirectly(pair.context(), skill, pair.magicNum());
                    }
                } else {
                    triggerActionFailed(pair.context(), skill, pair.magicNum());
                    KEEP_CHECK_LIST.remove(i);
                }
            } catch (RuntimeException exception) {
                skill.reportExecutionError(exception);
            }
        }

        for (Map.Entry<ServerPlayer, List<ContextSkillPair>> entry : new ArrayList<>(KEEP_TRIGGER_MAP.entrySet())) {
            List<ContextSkillPair> list = entry.getValue();
            for (int i = 0; i < list.size(); i++) {
                ContextSkillPair pair = list.get(i);
                Skill skill = pair.skill();
                int remaining = pair.time() - 1;
                if (remaining <= 0) {
                    try {
                        if (skill.checkCondition(pair.context(), pair.magicNum())) {
                            triggerActionDirectly(pair.context(), skill, pair.magicNum());
                        } else {
                            triggerActionFailed(pair.context(), skill, pair.magicNum());
                        }
                    } catch (RuntimeException exception) {
                        skill.reportExecutionError(exception);
                    }
                    remaining = skill.getConfig().getFlags().getFrequency();
                }
                list.set(i, new ContextSkillPair(pair.context(), pair.skill(), pair.magicNum(), remaining));
            }
        }

        for (List<SkillCancelStatus> list : CANCEL_SKILL_MAP.values()) {
            for (int i = list.size() - 1; i >= 0; i--) {
                SkillCancelStatus status = list.get(i);
                if (status.duration-- <= 0) {
                    list.remove(i);
                }
            }
        }
        SkillScheduler.onServerTick();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void onPlayerLoggedOut(ServerPlayer player) {
        List<ReverseContext> reverseList = REVERSE_CHECK_MAP.remove(player);
        if (reverseList != null) {
            for (ReverseContext pair : reverseList) {
                if (!pair.failed && !pair.skill.getConfig().has(ReverseTriggerCondition.BYPASS_LEAVE)) {
                    try {
                        pair.skill.triggerReverseAction(pair.context);
                    } catch (RuntimeException exception) {
                        pair.skill.reportExecutionError(exception);
                    }
                }
            }
        }
        Set<ReverseContext> quitSet = QUIT_TRIGGER_MAP.remove(player);
        if (quitSet != null) {
            for (ReverseContext pair : quitSet) {
                if (!pair.failed && !pair.skill.getConfig().has(ReverseTriggerCondition.BYPASS_LEAVE)) {
                    try {
                        pair.skill.triggerReverseAction(pair.context);
                    } catch (RuntimeException exception) {
                        pair.skill.reportExecutionError(exception);
                    }
                }
            }
        }
        KEEP_CHECK_LIST.removeIf(pair -> pair.context().getSelf() == player);
        KEEP_TRIGGER_MAP.remove(player);
        CANCEL_SKILL_MAP.remove(player);
        GLOBAL_COOLDOWN_GROUP_MAP.keySet().removeIf(key -> key.playerId().equals(player.getUUID()));
        for (List<Skill> skills : LOADED_SKILLS.values()) {
            for (Skill skill : skills) {
                skill.clearCooldown(player);
            }
        }
        SkillScheduler.cancelForPlayer(player, null, false);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void resetPlayer(ServerPlayer player) {
        KEEP_CHECK_LIST.removeIf(pair -> pair.context().getSelf() == player);
        KEEP_TRIGGER_MAP.remove(player);
        REVERSE_CHECK_MAP.remove(player);
        QUIT_TRIGGER_MAP.remove(player);
        CANCEL_SKILL_MAP.remove(player);
        SkillScheduler.cancelForPlayer(player, null, false);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Map<TriggerType, List<Skill>> snapshotSkills() {
        EnumMap<TriggerType, List<Skill>> snapshot = new EnumMap<>(TriggerType.class);
        LOADED_SKILLS.forEach((type, list) -> snapshot.put(type, List.copyOf(list)));
        return snapshot;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static List<String> conditionNames() {
        return NamedConditionStore.names();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static List<String> actionNames() {
        return LOADED_CHAIN_ACTIONS.keySet().stream().map(ScopedDefinitionName::toString).toList();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Map<ScopedDefinitionName, ConditionConfig> loadedConditions() {
        return Collections.unmodifiableMap(LOADED_CHAIN_CONDITIONS);
    }
}
