package dev.xcolorful.cgcmixin.overrider.core.breakprogress;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.config.ServerConfig;
import dev.xcolorful.customgun.CustomGun;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundBlockDestructionPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * 服务端方块累积破坏进度管理（对应上游 {@code BreakProgressManager}）。
 * <p>
 * 记录每个维度单元格的累积伤害进度；方块被子弹逐步破坏时，通过原版
 * {@link ClientboundBlockDestructionPacket} 向跟踪该区块的玩家同步裂纹阶段（0–9），
 * 超过 {@code 100} tick 未再受击的进度每 {@code 50} tick 检查一次并发送 {@code -1} 清除裂纹。
 * 可视化复用原版破坏进度协议，不新增自定义网络消息。
 */
@NeedHumanReview
@PureAiGenerated
public final class BreakProgressManager {

    private static final int DECAY_CHECK_INTERVAL_TICKS = 50;
    private static final int DECAY_TIMEOUT_TICKS = 100;

    private static final Map<ResourceKey<Level>, Map<Long, BlockHolder>> PROGRESS_MAP = new HashMap<>();

    private BreakProgressManager() {
    }

    /**
     * 更新方块累积破坏结果：{@code remainingDamage} 为打满当前进度后溢出的伤害（用于继续穿透），
     * {@code broken} 表示本次更新后进度达到 1（方块应被破坏）。
     */
    @NeedHumanReview
    @PureAiGenerated
    public record BreakResult(float remainingDamage, boolean broken) {
    }

    /**
     * 对应 {@code ServerConfig.shouldDestroyBlock}：全局开关关闭时仅允许
     * {@code bypass_global_destroy_limit} 为真的方块条目破坏方块。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static boolean shouldAllowDestruction(boolean bypassGlobalDestroyLimit) {
        return ServerConfig.getShouldDestroyBlock() || bypassGlobalDestroyLimit;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static BlockHolder getOrCreateHolder(ServerLevel level, BlockPos pos) {
        Map<Long, BlockHolder> map = PROGRESS_MAP.computeIfAbsent(level.dimension(), key -> new HashMap<>());
        return map.computeIfAbsent(pos.asLong(), key -> new BlockHolder());
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable BlockHolder getHolder(ServerLevel level, BlockPos pos) {
        Map<Long, BlockHolder> map = PROGRESS_MAP.get(level.dimension());
        return map == null ? null : map.get(pos.asLong());
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void putHolder(ServerLevel level, BlockPos pos, BlockHolder holder) {
        PROGRESS_MAP.computeIfAbsent(level.dimension(), key -> new HashMap<>()).put(pos.asLong(), holder);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void removeHolder(ServerLevel level, BlockPos pos) {
        Map<Long, BlockHolder> map = PROGRESS_MAP.get(level.dimension());
        if (map != null) {
            map.remove(pos.asLong());
        }
    }

    /**
     * 对指定方块追加破坏进度（对应上游 {@code updateDamage}）：进度达到 1 时移除记录并广播清除裂纹。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static BreakResult updateDamage(ServerLevel level, BlockPos pos, float damage) {
        if (damage <= 0.0f) {
            return new BreakResult(0.0f, false);
        }
        BlockHolder holder = getOrCreateHolder(level, pos);
        float needProgress = 1.0f - holder.getProgress();
        float remainingDamage;
        if (needProgress <= damage) {
            holder.setProgress(1.0f);
            remainingDamage = damage - Math.max(needProgress, 0.0f);
        } else {
            holder.setProgress(holder.getProgress() + damage);
            remainingDamage = 0.0f;
        }
        holder.setLastUpdated(level.getServer().getTickCount());
        boolean broken = holder.getProgress() >= 1.0f;
        if (broken) {
            removeHolder(level, pos);
        }
        notify(level, pos, holder.getStage());
        return new BreakResult(remainingDamage, broken);
    }

    /**
     * 通过原版 {@link ClientboundBlockDestructionPacket} 向附近跟踪该区块的玩家发送破坏进度。
     *
     * @param stage 0–9 为裂纹阶段，{@code -1} 清除裂纹
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void notify(ServerLevel level, BlockPos pos, int stage) {
        int id = pos.hashCode();
        BlockPos immutablePos = pos.immutable();
        for (ServerPlayer player : level.getChunkSource().chunkMap.getPlayers(new ChunkPos(immutablePos), false)) {
            player.connection.send(new ClientboundBlockDestructionPacket(id, immutablePos, stage));
        }
    }

    /**
     * 服务端 tick 清理：每 50 tick 检查一次，超过 100 tick 未更新的方块发送清除裂纹并移除记录。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void onServerTick() {
        MinecraftServer server = CustomGun.getMinecraftServer();
        if (server == null) {
            return;
        }
        int currentTicks = server.getTickCount();
        if (currentTicks % DECAY_CHECK_INTERVAL_TICKS != 0) {
            return;
        }
        for (Map.Entry<ResourceKey<Level>, Map<Long, BlockHolder>> levelEntry : PROGRESS_MAP.entrySet()) {
            ServerLevel level = server.getLevel(levelEntry.getKey());
            if (level == null) {
                continue;
            }
            Iterator<Map.Entry<Long, BlockHolder>> iterator = levelEntry.getValue().entrySet().iterator();
            while (iterator.hasNext()) {
                Map.Entry<Long, BlockHolder> entry = iterator.next();
                BlockHolder holder = entry.getValue();
                if (currentTicks - holder.getLastUpdated() >= DECAY_TIMEOUT_TICKS) {
                    notify(level, BlockPos.of(entry.getKey()), -1);
                    iterator.remove();
                }
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void clear() {
        PROGRESS_MAP.clear();
    }
}
