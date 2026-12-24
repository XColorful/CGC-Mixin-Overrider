package dev.xcolorful.cgcmixin.overrider.core.camera;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * 服务端镜头路径会话（对应上游 {@code CameraPathSession}）。
 * <p>
 * 记录解析后的世界坐标节点与分段时长，按服务端 tick 计算当前镜头原点，供视角状态校验与
 * {@code CameraRaycastService} 使用。
 */
@NeedHumanReview
@PureAiGenerated
public final class CameraPathSession {

    private static final int GRACE_MILLIS = 1000;

    private final long id;
    private final ResourceKey<Level> dimension;
    private final List<Vec3> positions;
    private final List<Long> segmentDurationMillis;
    private final long latestStartTick;
    private final long totalDurationMillis;
    private long startedAtTick = -1L;

    public CameraPathSession(long id, ResourceKey<Level> dimension, List<Vec3> positions,
                             List<Long> segmentDurationMillis, long latestStartTick) {
        this.id = id;
        this.dimension = dimension;
        this.positions = List.copyOf(positions);
        this.segmentDurationMillis = List.copyOf(segmentDurationMillis);
        this.latestStartTick = latestStartTick;
        long total = 0L;
        for (long duration : segmentDurationMillis) {
            total += duration;
        }
        this.totalDurationMillis = total;
    }

    @NeedHumanReview
    @PureAiGenerated
    public long getId() {
        return this.id;
    }

    @NeedHumanReview
    @PureAiGenerated
    public ResourceKey<Level> getDimension() {
        return this.dimension;
    }

    /**
     * 校验 sessionId/维度并解析给定服务端 tick 的镜头原点；未在 latestStartTick 前启动或经过区块未加载时返回 null。
     */
    @NeedHumanReview
    @PureAiGenerated
    public @Nullable Vec3 resolveOrigin(@Nullable Long sessionId, long serverTick, ServerLevel level) {
        if (sessionId == null || sessionId != this.id || level.dimension() != this.dimension) {
            return null;
        }
        long startTick;
        if (this.startedAtTick < 0L) {
            if (serverTick > this.latestStartTick) {
                return null;
            }
            this.startedAtTick = serverTick;
            startTick = serverTick;
        } else {
            startTick = this.startedAtTick;
        }
        long elapsedTicks = serverTick - startTick;
        if (elapsedTicks < 0L) {
            return null;
        }
        long elapsedMillis = elapsedTicks * 50L;
        long accumulatedMillis = 0L;
        int targetIndex = -1;
        for (int index = 0; index < this.segmentDurationMillis.size(); index++) {
            long duration = this.segmentDurationMillis.get(index);
            if (elapsedMillis < accumulatedMillis + duration) {
                targetIndex = index + 1;
                break;
            }
            accumulatedMillis += duration;
        }
        if (targetIndex < 0) {
            return null;
        }
        long durationMillis = this.segmentDurationMillis.get(targetIndex - 1);
        if (durationMillis <= 0L) {
            return null;
        }
        float alpha = (elapsedMillis - accumulatedMillis) / (float) durationMillis;
        float smoothAlpha = alpha * alpha * (3.0f - 2.0f * alpha);
        Vec3 current = this.positions.get(targetIndex);
        Vec3 previous = this.positions.get(targetIndex - 1);
        Vec3 beforePrevious = targetIndex > 1
                ? this.positions.get(targetIndex - 2)
                : previous.subtract(current.subtract(previous));
        Vec3 next = targetIndex < this.positions.size() - 1
                ? this.positions.get(targetIndex + 1)
                : current.add(current.subtract(previous));
        Vec3 origin = new Vec3(
                CameraInterpolation.catmullRom(smoothAlpha, beforePrevious.x, previous.x, current.x, next.x),
                CameraInterpolation.catmullRom(smoothAlpha, beforePrevious.y, previous.y, current.y, next.y),
                CameraInterpolation.catmullRom(smoothAlpha, beforePrevious.z, previous.z, current.z, next.z));
        if (!level.hasChunkAt(BlockPos.containing(origin.x, origin.y, origin.z))) {
            return null;
        }
        return origin;
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean isExpired(long serverTick) {
        if (this.startedAtTick < 0L) {
            return serverTick > this.latestStartTick;
        }
        long elapsedMillis = (serverTick - this.startedAtTick) * 50L;
        return elapsedMillis > this.totalDurationMillis + GRACE_MILLIS;
    }
}
