package dev.xcolorful.cgcmixin.overrider.core.action;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.network.message.player.S2CMessageActionLockState;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.core.api.entity.ReloadState;
import dev.xcolorful.customgun.core.api.entity.ShooterProperty;
import dev.xcolorful.customgun.core.api.entity.shooter.ILivingShooterGetter;
import dev.xcolorful.cgcmixin.overrider.core.util.SendUtils;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * F15 服务端动作锁管理器（对应上游 {@code ActionManager}）。
 * <p>
 * 支持三种锁来源：定时锁（{@code TIMED}）、状态锁（{@code STATUS}，供 F12 触发器状态使用）与
 * 内部锁（{@code INTERNAL}，供脚本/技能手动开关）。状态变化时按玩家递增 revision 并通过
 * {@link S2CMessageActionLockState} 同步到客户端。
 * <p>
 * 公开方法同时作为 F11 脚本 API 与 F12/F14/F16 的统一动作控制入口。
 */
@NeedHumanReview
@PureAiGenerated
public final class ActionLockManager {

    private enum SourceType {
        TIMED,
        STATUS,
        INTERNAL
    }

    private record LockKey(ActionLockAction action, SourceType sourceType, @Nullable String status, String identifier) {
    }

    private static final class LockEntry {
        private final LockKey key;
        private @Nullable Long expiresAtTick;

        private LockEntry(LockKey key, @Nullable Long expiresAtTick) {
            this.key = key;
            this.expiresAtTick = expiresAtTick;
        }
    }

    private static final Map<UUID, Map<LockKey, LockEntry>> ENTRIES = new HashMap<>();
    private static final Map<UUID, Set<String>> STATUS_MAP = new HashMap<>();
    private static final Map<UUID, Set<ActionLockAction>> LAST_SYNCHRONIZED = new HashMap<>();
    private static final Map<UUID, Long> REVISIONS = new HashMap<>();

    private ActionLockManager() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void initialize(ServerPlayer player) {
        clearPlayerState(player.getUUID());
        REVISIONS.remove(player.getUUID());
        synchronize(player, true);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void reinitialize(ServerPlayer player) {
        clearPlayerState(player.getUUID());
        synchronize(player, true);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void discardPlayerInstance(ServerPlayer player) {
        clearPlayerState(player.getUUID());
        REVISIONS.remove(player.getUUID());
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void reset(ServerPlayer player) {
        clearPlayerState(player.getUUID());
        REVISIONS.remove(player.getUUID());
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void resetAll() {
        MinecraftServer server = CustomGun.getMinecraftServer();
        if (server == null) {
            clear();
            return;
        }
        List<ServerPlayer> players = new ArrayList<>(server.getPlayerList().getPlayers());
        for (ServerPlayer player : players) {
            reinitialize(player);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void clear() {
        ENTRIES.clear();
        STATUS_MAP.clear();
        LAST_SYNCHRONIZED.clear();
        REVISIONS.clear();
    }

    private static void clearPlayerState(UUID uuid) {
        ENTRIES.remove(uuid);
        STATUS_MAP.remove(uuid);
        LAST_SYNCHRONIZED.remove(uuid);
    }

    // --------Lock API--------

    /**
     * 添加状态锁（供 F12 技能触发器状态到期/离开时由调用方显式移除）。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void cancelAction(ServerPlayer player, ActionLockAction action, String status, String identifier) {
        LockKey key = new LockKey(action, SourceType.STATUS, status, identifier);
        putEntry(player, key, null);
        applyImmediateCancellation(player, action);
        synchronize(player, false);
    }

    /**
     * 添加定时锁；{@code durationTicks <= 0} 时移除同 identifier 的定时锁。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void cancelAction(ServerPlayer player, ActionLockAction action, int durationTicks, String identifier) {
        LockKey key = new LockKey(action, SourceType.TIMED, null, identifier);
        if (durationTicks > 0) {
            long expiresAt = currentTick() + durationTicks;
            putEntry(player, key, expiresAt);
            applyImmediateCancellation(player, action);
        } else {
            removeEntry(player.getUUID(), key);
        }
        synchronize(player, false);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void cancelInternalAction(ServerPlayer player, ActionLockAction action, String identifier) {
        LockKey key = new LockKey(action, SourceType.INTERNAL, null, identifier);
        putEntry(player, key, null);
        applyImmediateCancellation(player, action);
        synchronize(player, false);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void removeCancel(ServerPlayer player, ActionLockAction action, String identifier) {
        removeEntry(player.getUUID(), new LockKey(action, SourceType.TIMED, null, identifier));
        synchronize(player, false);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void removeCancel(ServerPlayer player, ActionLockAction action, String status, String identifier) {
        removeEntry(player.getUUID(), new LockKey(action, SourceType.STATUS, status, identifier));
        synchronize(player, false);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void removeInternalAction(ServerPlayer player, ActionLockAction action, String identifier) {
        removeEntry(player.getUUID(), new LockKey(action, SourceType.INTERNAL, null, identifier));
        synchronize(player, false);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean shouldCancel(ServerPlayer player, ActionLockAction action) {
        return shouldCancel(player.getUUID(), action);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean shouldCancel(UUID uuid, ActionLockAction action) {
        Map<LockKey, LockEntry> entries = ENTRIES.get(uuid);
        if (entries == null || entries.isEmpty()) {
            return false;
        }
        long tick = currentTick();
        for (LockEntry entry : entries.values()) {
            if (entry.key.action() == action && isActive(uuid, entry, tick)) {
                return true;
            }
        }
        return false;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Set<ActionLockAction> getLockedActions(ServerPlayer player) {
        return getLockedActions(player.getUUID());
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Set<ActionLockAction> getLockedActions(UUID uuid) {
        Map<LockKey, LockEntry> entries = ENTRIES.get(uuid);
        if (entries == null || entries.isEmpty()) {
            return Collections.emptySet();
        }
        EnumSet<ActionLockAction> result = EnumSet.noneOf(ActionLockAction.class);
        long tick = currentTick();
        for (LockEntry entry : entries.values()) {
            if (isActive(uuid, entry, tick)) {
                result.add(entry.key.action());
            }
        }
        return result;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isLocked(ServerPlayer player, ActionLockAction action) {
        return shouldCancel(player, action);
    }

    // --------Status API (F12 hook)--------

    @NeedHumanReview
    @PureAiGenerated
    public static boolean hasStatus(ServerPlayer player, String status) {
        return hasStatus(player.getUUID(), status);
    }

    private static boolean hasStatus(UUID uuid, String status) {
        Set<String> statuses = STATUS_MAP.get(uuid);
        return statuses != null && statuses.contains(status);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void notifyStatusEntry(ServerPlayer player, String status) {
        if (STATUS_MAP.computeIfAbsent(player.getUUID(), id -> new HashSet<>()).add(status)) {
            synchronize(player, false);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void notifyStatusLeave(ServerPlayer player, String status) {
        Set<String> statuses = STATUS_MAP.get(player.getUUID());
        if (statuses != null && statuses.remove(status)) {
            synchronize(player, false);
        }
    }

    // --------DisableItem (F14 Action hook)--------

    /**
     * 通过原版物品冷却禁用物品使用（对应上游 {@code DisableItem}）。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void disableItem(ServerPlayer player, Item item, int ticks) {
        if (item == null || ticks <= 0) {
            return;
        }
        player.getCooldowns().addCooldown(item, ticks);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void disableMainHandItem(ServerPlayer player, int ticks) {
        ItemStack stack = player.getMainHandItem();
        if (!stack.isEmpty()) {
            disableItem(player, stack.getItem(), ticks);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isItemDisabled(Player player, ItemStack stack) {
        return !stack.isEmpty() && player.getCooldowns().isOnCooldown(stack.getItem());
    }

    // --------Tick & sync--------

    @NeedHumanReview
    @PureAiGenerated
    public static void onServerTick() {
        MinecraftServer server = CustomGun.getMinecraftServer();
        if (server == null) {
            return;
        }
        long tick = server.getTickCount();
        for (UUID uuid : new ArrayList<>(ENTRIES.keySet())) {
            Map<LockKey, LockEntry> entries = ENTRIES.get(uuid);
            if (entries == null) {
                continue;
            }
            boolean removed = entries.entrySet().removeIf(entry -> {
                LockEntry lock = entry.getValue();
                return lock.key.sourceType() == SourceType.TIMED
                        && (lock.expiresAtTick == null || lock.expiresAtTick <= tick);
            });
            ServerPlayer player = findPlayer(server, uuid);
            if (entries.isEmpty()) {
                ENTRIES.remove(uuid);
            }
            if (player == null) {
                if (entries.isEmpty()) {
                    LAST_SYNCHRONIZED.remove(uuid);
                }
                continue;
            }
            if (removed || entries.isEmpty()) {
                synchronize(player, false);
            }
        }
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (player.isSprinting() && (shouldCancel(player, ActionLockAction.SPRINT)
                    || shouldCancel(player, ActionLockAction.WALK))) {
                player.setSprinting(false);
            }
            if (player.isAlive()) {
                if (shouldCancel(player, ActionLockAction.AIM)
                        && ILivingShooterGetter.cgc$fromLivingEntity(player).cgc$getShooterProperty().isAiming) {
                    ILivingShooterGetter.cgc$fromLivingEntity(player).cgc$aim(false);
                }
                if (shouldCancel(player, ActionLockAction.RELOAD)) {
                    forceStopReload(player);
                }
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void synchronize(ServerPlayer player, boolean force) {
        Set<ActionLockAction> actions = getLockedActions(player);
        Set<ActionLockAction> newSet = actions.isEmpty()
                ? Collections.emptySet()
                : EnumSet.copyOf(actions);
        Set<ActionLockAction> last = LAST_SYNCHRONIZED.get(player.getUUID());
        if (!force && newSet.equals(last)) {
            return;
        }
        long revision = REVISIONS.getOrDefault(player.getUUID(), 0L) + 1L;
        SendUtils.sendMessageToPlayer(player, new S2CMessageActionLockState(newSet, revision));
        REVISIONS.put(player.getUUID(), revision);
        LAST_SYNCHRONIZED.put(player.getUUID(), newSet);
    }

    private static void putEntry(ServerPlayer player, LockKey key, @Nullable Long expiresAtTick) {
        ENTRIES.computeIfAbsent(player.getUUID(), id -> new HashMap<>())
                .put(key, new LockEntry(key, expiresAtTick));
    }

    private static void removeEntry(UUID uuid, LockKey key) {
        Map<LockKey, LockEntry> entries = ENTRIES.get(uuid);
        if (entries == null) {
            return;
        }
        entries.remove(key);
        if (entries.isEmpty()) {
            ENTRIES.remove(uuid);
        }
    }

    private static boolean isActive(UUID uuid, LockEntry entry, long tick) {
        return switch (entry.key.sourceType()) {
            case TIMED -> entry.expiresAtTick != null && entry.expiresAtTick > tick;
            case STATUS -> entry.key.status() != null && hasStatus(uuid, entry.key.status());
            case INTERNAL -> true;
        };
    }

    private static long currentTick() {
        MinecraftServer server = CustomGun.getMinecraftServer();
        return server == null ? 0L : server.getTickCount();
    }

    private static @Nullable ServerPlayer findPlayer(MinecraftServer server, UUID uuid) {
        return server.getPlayerList().getPlayer(uuid);
    }

    private static void applyImmediateCancellation(ServerPlayer player, ActionLockAction action) {
        switch (action) {
            case SPRINT -> player.setSprinting(false);
            case AIM -> {
                if (player.isAlive()) {
                    ILivingShooterGetter.cgc$fromLivingEntity(player).cgc$aim(false);
                }
            }
            case RELOAD -> {
                if (player.isAlive()) {
                    ILivingShooterGetter.cgc$fromLivingEntity(player).cgc$cancelReload();
                    forceStopReload(player);
                }
            }
            default -> {
            }
        }
    }

    /**
     * CGC 默认的 {@code interruptReload} 为空实现；动作锁生效时直接重置服务端换弹状态，
     * 避免换弹继续推进并让同步状态在下一 tick 回到 {@code NOT_RELOADING}。
     */
    @NeedHumanReview
    @PureAiGenerated
    private static void forceStopReload(ServerPlayer player) {
        ShooterProperty property = ILivingShooterGetter.cgc$fromLivingEntity(player).cgc$getShooterProperty();
        if (property.reloadStateType.isReloading() || property.reloadTimestamp >= 0) {
            property.reloadStateType = ReloadState.StateType.NOT_RELOADING;
            property.reloadTimestamp = -1L;
        }
    }
}
