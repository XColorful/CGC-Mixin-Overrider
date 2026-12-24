package dev.xcolorful.cgcmixin.overrider.core.rotation;

import dev.xcolorful.customgun.core.util.InventoryUtils;
import dev.xcolorful.cgcmixin.overrider.core.action.ActionLockAction;
import dev.xcolorful.cgcmixin.overrider.core.action.ActionLockManager;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.network.message.rotation.S2CMessageForceRotation;
import dev.xcolorful.cgcmixin.overrider.core.network.message.rotation.S2CMessageRotationState;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.cgcmixin.overrider.core.util.SendUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.RelativeMovement;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * F16 服务端旋转限制与强制转向管理（对应上游 {@code RotationManager} 与 {@code ForceRotation} 的服务端状态）。
 * <ul>
 *     <li>按玩家维护多个旋转限制来源（定时锁、状态锁），解析为 {@link RotationLimit}，
 *     并在移动/姿势/物品变化、状态离开、过期、切维度或死亡时自动释放；</li>
 *     <li>变更后通过 {@code S2CMessageRotationState}（revision 递增）同步客户端，并周期刷新租约；</li>
 *     <li>强制转向同时推进服务端玩家 yaw/pitch 并通过 {code S2CMessageForceRotation} 让客户端平滑插值，
 *     结束时使用仅旋转的原版位置包做最终权威同步。</li>
 * </ul>
 * 供 F14 技能动作（ForceRotation / CancelAction Rotate）与调试指令调用。
 */
@NeedHumanReview
@PureAiGenerated
public final class RotationManager {

    private static final double MOVEMENT_RELEASE_DISTANCE_SQUARED = 0.0004;
    private static final int SYNC_INTERVAL_TICKS = 20;
    private static final int FORCE_HOLD_TICKS = 10;
    private static final Set<RelativeMovement> ROTATION_ONLY_RELATIVE =
            Set.of(RelativeMovement.X, RelativeMovement.Y, RelativeMovement.Z);

    private record SourceKey(@Nullable String status, String identifier) {
    }

    private static final class LimitEntry {
        private final RotationSpec spec;
        private final RotationLimit limit;
        private final Vec3 position;
        private final Pose pose;
        private final ItemStack heldItem;
        private final int selectedSlot;
        private final ResourceKey<Level> dimension;
        private final long expiresAt;

        private LimitEntry(ServerPlayer player, RotationSpec spec, long expiresAt) {
            this.spec = spec;
            this.expiresAt = expiresAt;
            this.position = player.position();
            this.pose = player.getPose();
            this.heldItem = player.getMainHandItem().copy();
            this.selectedSlot = InventoryUtils.getSelectedSlot(player.getInventory());
            this.dimension = player.level().dimension();

            double yaw = "CURRENT".equals(spec.yawReference()) ? player.getYRot() : spec.yawCenter();
            double pitch = switch (spec.pitchReference()) {
                case "CURRENT" -> player.getXRot();
                case "FIXED" -> spec.pitchCenter();
                default -> 0.0;
            };
            this.limit = new RotationLimit(
                    RotationMath.wrap(yaw),
                    spec.yawMin(),
                    spec.yawMax(),
                    Math.max(-90.0, Math.min(90.0, pitch + spec.pitchMin())),
                    Math.max(-90.0, Math.min(90.0, pitch + spec.pitchMax())));
        }

        private boolean shouldRelease(ServerPlayer player, SourceKey key, long tick) {
            return !player.isAlive()
                    || (expiresAt != Long.MAX_VALUE && expiresAt <= tick)
                    || !dimension.equals(player.level().dimension())
                    || (key.status() != null && !ActionLockManager.hasStatus(player, key.status()))
                    || (spec.releaseOnMove()
                    && player.position().distanceToSqr(position) > MOVEMENT_RELEASE_DISTANCE_SQUARED)
                    || (spec.releaseOnPoseChange() && player.getPose() != pose)
                    || (spec.releaseOnItemChange()
                    && (!ItemStack.isSameItemSameTags(player.getMainHandItem(), heldItem)
                    || InventoryUtils.getSelectedSlot(player.getInventory()) != selectedSlot));
        }
    }

    private static final class ForceEntry {
        private final float startYaw;
        private final float startPitch;
        private final float targetYaw;
        private final float targetPitch;
        private final long startTick;
        private final int durationTicks;
        private final ResourceKey<Level> dimension;
        private long holdUntilTick = -1L;

        private ForceEntry(float startYaw, float startPitch, float targetYaw, float targetPitch,
                           long startTick, int durationTicks, ResourceKey<Level> dimension) {
            this.startYaw = startYaw;
            this.startPitch = startPitch;
            this.targetYaw = targetYaw;
            this.targetPitch = targetPitch;
            this.startTick = startTick;
            this.durationTicks = durationTicks;
            this.dimension = dimension;
        }
    }

    private static final Map<UUID, LinkedHashMap<SourceKey, LimitEntry>> LIMITS = new HashMap<>();
    private static final Map<UUID, ForceEntry> FORCES = new HashMap<>();
    private static final Map<UUID, Long> REVISIONS = new HashMap<>();
    private static final Map<UUID, float[]> LAST_APPLIED = new HashMap<>();

    private RotationManager() {
    }

    // --------Rotation range limits--------

    /**
     * 添加定时旋转限制；{@code durationTicks <= 0} 时移除同 identifier 的定时限制。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void applyLimit(ServerPlayer player, RotationSpec spec, int durationTicks, String identifier) {
        if (player == null || spec == null || identifier == null) {
            return;
        }
        SourceKey key = new SourceKey(null, identifier);
        if (durationTicks <= 0) {
            removeLimit(player, identifier);
            return;
        }
        if (!player.isAlive()) {
            return;
        }
        putLimit(player, key, spec, currentTick() + durationTicks);
        ActionLockManager.removeCancel(player, ActionLockAction.ROTATE, identifier);
        sync(player);
    }

    /**
     * 添加状态旋转限制；状态离开或不存在时自动释放（与 F15/F12 状态锁共用状态集合）。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void applyStatusLimit(ServerPlayer player, RotationSpec spec, String status, String identifier) {
        if (player == null || spec == null || status == null || identifier == null) {
            return;
        }
        if (!player.isAlive() || !ActionLockManager.hasStatus(player, status)) {
            return;
        }
        putLimit(player, new SourceKey(status, identifier), spec, Long.MAX_VALUE);
        ActionLockManager.removeCancel(player, ActionLockAction.ROTATE, status, identifier);
        sync(player);
    }

    private static void putLimit(ServerPlayer player, SourceKey key, RotationSpec spec, long expiresAt) {
        LinkedHashMap<SourceKey, LimitEntry> entries =
                LIMITS.computeIfAbsent(player.getUUID(), ignored -> new LinkedHashMap<>());
        if (!entries.containsKey(key) && entries.size() >= S2CMessageRotationState.MAX_SOURCES) {
            throw new IllegalStateException("Too many rotation range sources for player");
        }
        LimitEntry previous = entries.get(key);
        if (previous != null && previous.spec.equals(spec) && previous.expiresAt == expiresAt) {
            return;
        }
        entries.put(key, new LimitEntry(player, spec, expiresAt));
        LAST_APPLIED.remove(player.getUUID());
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void removeLimit(ServerPlayer player, String identifier) {
        if (player == null || identifier == null) {
            return;
        }
        removeKey(player, new SourceKey(null, identifier), true);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void removeStatusLimit(ServerPlayer player, String status, String identifier) {
        if (player == null || status == null || identifier == null) {
            return;
        }
        removeKey(player, new SourceKey(status, identifier), true);
    }

    /**
     * 状态离开时移除该状态下的所有旋转限制（供 F12/F15 状态离开调用）。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void leaveStatus(ServerPlayer player, String status) {
        if (player == null || status == null) {
            return;
        }
        LinkedHashMap<SourceKey, LimitEntry> entries = LIMITS.get(player.getUUID());
        if (entries == null) {
            return;
        }
        boolean changed = entries.keySet().removeIf(key -> status.equals(key.status()));
        if (!changed) {
            return;
        }
        if (entries.isEmpty()) {
            LIMITS.remove(player.getUUID());
            LAST_APPLIED.remove(player.getUUID());
        }
        sync(player);
    }

    private static void removeKey(ServerPlayer player, SourceKey key, boolean notify) {
        LinkedHashMap<SourceKey, LimitEntry> entries = LIMITS.get(player.getUUID());
        if (entries == null || entries.remove(key) == null) {
            return;
        }
        if (entries.isEmpty()) {
            LIMITS.remove(player.getUUID());
            LAST_APPLIED.remove(player.getUUID());
        }
        if (notify) {
            sync(player);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean hasLimits(ServerPlayer player) {
        if (player == null) {
            return false;
        }
        LinkedHashMap<SourceKey, LimitEntry> entries = LIMITS.get(player.getUUID());
        return entries != null && !entries.isEmpty();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static List<RotationLimit> getLimits(ServerPlayer player) {
        if (player == null) {
            return List.of();
        }
        LinkedHashMap<SourceKey, LimitEntry> entries = LIMITS.get(player.getUUID());
        if (entries == null || entries.isEmpty()) {
            return List.of();
        }
        return entries.values().stream().map(entry -> entry.limit).collect(Collectors.toList());
    }

    // --------Force rotation--------

    /**
     * 对指定玩家开始强制转向；{@code durationTicks <= 0} 时立即生效。返回是否成功应用。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static boolean forceRotation(ServerPlayer player, ForceRotationSpec spec) {
        if (player == null || spec == null || !player.isAlive()) {
            return false;
        }
        long tick = currentTick();
        float startYaw = player.getYRot();
        float startPitch = player.getXRot();
        float rawTargetYaw = spec.relative() ? startYaw + spec.yaw() : spec.yaw();
        float targetYaw = (float) (startYaw + RotationMath.wrap(rawTargetYaw - startYaw));
        float rawTargetPitch = spec.relative() ? startPitch + spec.pitch() : spec.pitch();
        float targetPitch = Math.max(-90.0f, Math.min(90.0f, rawTargetPitch));

        SendUtils.sendMessageToPlayer(player, new S2CMessageForceRotation(
                startYaw, startPitch, startYaw, startPitch, 0));

        if (spec.durationTicks() <= 0) {
            FORCES.remove(player.getUUID());
            applyServerRotation(player, targetYaw, targetPitch, true);
            SendUtils.sendMessageToPlayer(player, new S2CMessageForceRotation(
                    startYaw, startPitch, targetYaw, targetPitch, 0));
            return true;
        }
        SendUtils.sendMessageToPlayer(player, new S2CMessageForceRotation(
                startYaw, startPitch, targetYaw, targetPitch, spec.durationTicks()));
        FORCES.put(player.getUUID(), new ForceEntry(startYaw, startPitch, targetYaw, targetPitch,
                tick, spec.durationTicks(), player.level().dimension()));
        return true;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void stopForceRotation(ServerPlayer player) {
        if (player == null) {
            return;
        }
        if (FORCES.remove(player.getUUID()) != null) {
            float yaw = player.getYRot();
            float pitch = player.getXRot();
            SendUtils.sendMessageToPlayer(player,
                    new S2CMessageForceRotation(yaw, pitch, yaw, pitch, 0));
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isForcingRotation(ServerPlayer player) {
        return player != null && FORCES.containsKey(player.getUUID());
    }

    // --------Lifecycle / tick--------

    @NeedHumanReview
    @PureAiGenerated
    public static void clear(ServerPlayer player) {
        if (player == null) {
            return;
        }
        boolean hadLimits = LIMITS.remove(player.getUUID()) != null;
        LAST_APPLIED.remove(player.getUUID());
        boolean hadForce = FORCES.remove(player.getUUID()) != null;
        if (hadLimits) {
            sync(player);
        }
        if (hadForce) {
            float yaw = player.getYRot();
            float pitch = player.getXRot();
            SendUtils.sendMessageToPlayer(player,
                    new S2CMessageForceRotation(yaw, pitch, yaw, pitch, 0));
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void clearAll() {
        LIMITS.clear();
        FORCES.clear();
        REVISIONS.clear();
        LAST_APPLIED.clear();
    }

    /**
     * 玩家登出/重构时丢弃状态（不再发包）。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void discardPlayer(ServerPlayer player) {
        if (player == null) {
            return;
        }
        UUID uuid = player.getUUID();
        LIMITS.remove(uuid);
        FORCES.remove(uuid);
        REVISIONS.remove(uuid);
        LAST_APPLIED.remove(uuid);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void onServerTick() {
        MinecraftServer server = CustomGun.getMinecraftServer();
        if (server == null) {
            return;
        }
        long tick = currentTick();
        for (UUID uuid : new ArrayList<>(LIMITS.keySet())) {
            LinkedHashMap<SourceKey, LimitEntry> entries = LIMITS.get(uuid);
            if (entries == null) {
                continue;
            }
            ServerPlayer player = findPlayer(server, uuid);
            if (player == null) {
                LIMITS.remove(uuid);
                LAST_APPLIED.remove(uuid);
                continue;
            }
            boolean changed = entries.entrySet().removeIf(
                    entry -> entry.getValue().shouldRelease(player, entry.getKey(), tick));
            if (entries.isEmpty()) {
                LIMITS.remove(uuid);
                LAST_APPLIED.remove(uuid);
            }
            if (changed || tick % SYNC_INTERVAL_TICKS == 0) {
                sync(player);
            }
        }
        for (UUID uuid : new ArrayList<>(FORCES.keySet())) {
            ForceEntry force = FORCES.get(uuid);
            ServerPlayer player = findPlayer(server, uuid);
            if (player == null || !player.isAlive()
                    || !force.dimension.equals(player.level().dimension())) {
                FORCES.remove(uuid);
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void onPlayerTick(ServerPlayer player) {
        if (player == null) {
            return;
        }
        long tick = currentTick();
        ForceEntry force = FORCES.get(player.getUUID());
        if (force != null) {
            if (!player.isAlive() || !force.dimension.equals(player.level().dimension())) {
                FORCES.remove(player.getUUID());
            } else if (force.holdUntilTick >= 0L) {
                if (tick <= force.holdUntilTick) {
                    applyServerRotation(player, force.targetYaw, force.targetPitch, false);
                    return;
                }
                FORCES.remove(player.getUUID());
            } else {
                double progress = Math.min(1.0, Math.max(0.0,
                        (tick - force.startTick) / (double) force.durationTicks));
                double eased = progress * progress * (3.0 - 2.0 * progress);
                float yaw = (float) (force.startYaw
                        + RotationMath.wrap(force.targetYaw - force.startYaw) * eased);
                float pitch = (float) (force.startPitch + (force.targetPitch - force.startPitch) * eased);
                if (progress >= 1.0) {
                    applyServerRotation(player, force.targetYaw, force.targetPitch, true);
                    force.holdUntilTick = tick + FORCE_HOLD_TICKS;
                } else {
                    applyServerRotation(player, yaw, pitch, false);
                }
                return;
            }
        }

        LinkedHashMap<SourceKey, LimitEntry> entries = LIMITS.get(player.getUUID());
        if (entries == null || entries.isEmpty()) {
            LAST_APPLIED.remove(player.getUUID());
            return;
        }
        List<RotationLimit> limits = new ArrayList<>(entries.size());
        for (LimitEntry entry : entries.values()) {
            limits.add(entry.limit);
        }
        float[] last = LAST_APPLIED.get(player.getUUID());
        double oldYaw = last == null ? player.getYRot() : last[0];
        double oldPitch = last == null ? player.getXRot() : last[1];
        double[] next = RotationMath.apply(limits, oldYaw, oldPitch, player.getYRot(), player.getXRot());
        LAST_APPLIED.put(player.getUUID(), new float[] {(float) next[0], (float) next[1]});
        if (Math.abs(next[0] - player.getYRot()) > 1.0e-3 || Math.abs(next[1] - player.getXRot()) > 1.0e-3) {
            applyServerRotation(player, (float) next[0], (float) next[1], true);
        }
    }

    private static void applyServerRotation(ServerPlayer player, float yaw, float pitch, boolean sendPacket) {
        float safePitch = Math.max(-90.0f, Math.min(90.0f, pitch));
        if (sendPacket && player.connection != null) {
            player.connection.teleport(player.getX(), player.getY(), player.getZ(),
                    yaw, safePitch, ROTATION_ONLY_RELATIVE);
            return;
        }
        player.setYRot(yaw);
        player.setXRot(safePitch);
        player.yRotO = yaw;
        player.xRotO = safePitch;
    }

    private static void sync(ServerPlayer player) {
        LinkedHashMap<SourceKey, LimitEntry> entries = LIMITS.get(player.getUUID());
        List<RotationLimit> limits = entries == null || entries.isEmpty()
                ? List.of()
                : entries.values().stream().map(entry -> entry.limit).collect(Collectors.toList());
        long previous = REVISIONS.getOrDefault(player.getUUID(), 0L);
        long revision = previous + 1L;
        REVISIONS.put(player.getUUID(), revision);
        SendUtils.sendMessageToPlayer(player, new S2CMessageRotationState(
                revision,
                player.getId(),
                player.level().dimension().location().toString(),
                limits));
    }

    private static long currentTick() {
        MinecraftServer server = CustomGun.getMinecraftServer();
        return server == null ? 0L : server.getTickCount();
    }

    private static @Nullable ServerPlayer findPlayer(MinecraftServer server, UUID uuid) {
        return server.getPlayerList().getPlayer(uuid);
    }
}
