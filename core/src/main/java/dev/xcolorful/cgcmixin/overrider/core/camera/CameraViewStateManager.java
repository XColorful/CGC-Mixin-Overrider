package dev.xcolorful.cgcmixin.overrider.core.camera;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.network.message.camera.C2SMessageCameraControl;
import dev.xcolorful.cgcmixin.overrider.core.network.message.camera.C2SMessageViewState;
import dev.xcolorful.cgcmixin.overrider.core.network.message.camera.S2CMessageRemoteCamera;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.cgcmixin.overrider.core.util.SendUtils;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

/**
 * F17 服务端相机视角状态、镜头路径会话与远程相机会话管理
 * （对应上游 {@code CameraViewStateManager}、{@code CameraPathSession} 与远程相机绑定逻辑）。
 * <ul>
 *     <li>接收 {@code C2SViewState} 保存客户端视角，校验远程实体或路径会话后供 {@link CameraRaycastService} 使用；</li>
 *     <li>创建/维护镜头路径会话并解析路径原点，随路径结束或超时清理；</li>
 *     <li>管理远程相机会话：通过原版 {@code ServerPlayer#setCamera} 切换观察实体并下发 {@code S2CMessageRemoteCamera}。</li>
 * </ul>
 */
@NeedHumanReview
@PureAiGenerated
public final class CameraViewStateManager {

    private static final int MAX_STATE_AGE_TICKS = 5;
    private static final long MAX_PATH_START_DELAY_TICKS = 200L;
    private static final long MAX_PATH_TOTAL_MILLIS = 3_600_000L;

    private record ClientCamera(float yaw, float pitch) {
    }

    private static final class PlayerState {
        private @Nullable PlayerViewState clientViewState;
        private @Nullable CameraPathSession cameraPathSession;
        private @Nullable RemoteCameraSession remoteCamera;
        private @Nullable ClientCamera clientCamera;
    }

    private static final Map<UUID, PlayerState> STATES = new HashMap<>();
    private static final AtomicLong NEXT_CAMERA_PATH_SESSION_ID = new AtomicLong();

    private CameraViewStateManager() {
    }

    // --------Client view state--------

    @NeedHumanReview
    @PureAiGenerated
    public static void update(ServerPlayer player, C2SMessageViewState packet) {
        if (player == null || packet == null || packet.source() == C2SMessageViewState.Source.PLAYER) {
            return;
        }
        if (!Float.isFinite(packet.yaw()) || !Float.isFinite(packet.pitch())
                || packet.pitch() < -90.0f || packet.pitch() > 90.0f || packet.sequence() < 0L) {
            return;
        }
        PlayerState state = state(player);
        PlayerViewState previous = state.clientViewState;
        if (previous != null && packet.sequence() <= previous.clientSequence()) {
            return;
        }
        long serverTick = currentTick(player);
        if (previous != null && previous.lastServerTick() == serverTick) {
            return;
        }
        switch (packet.source()) {
            case PLAYER -> {
                return;
            }
            case REMOTE_PROJECTILE -> {
                RemoteCameraSession camera = state.remoteCamera;
                if (camera == null || packet.cameraEntityId() == null
                        || packet.cameraEntityId() != camera.entityId()) {
                    return;
                }
                if (resolveEntity(player, camera.entityId()) == null) {
                    return;
                }
            }
            case CAMERA_PATH -> {
                CameraPathSession session = state.cameraPathSession;
                if (session == null || !(player.level() instanceof ServerLevel level)) {
                    return;
                }
                if (session.resolveOrigin(packet.cameraPathSessionId(), serverTick, level) == null) {
                    return;
                }
            }
        }
        state.clientViewState = new PlayerViewState(
                Mth.wrapDegrees(packet.yaw()),
                packet.pitch(),
                packet.source(),
                packet.cameraEntityId(),
                packet.cameraPathSessionId(),
                packet.sequence(),
                serverTick);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void handleControl(ServerPlayer player, C2SMessageCameraControl packet) {
        if (player == null || packet == null) {
            return;
        }
        PlayerState state = state(player);
        switch (packet.action()) {
            case UPDATE_CLIENT_CAMERA -> {
                Float yaw = packet.yaw();
                Float pitch = packet.pitch();
                if (yaw == null || pitch == null || !Float.isFinite(yaw) || !Float.isFinite(pitch)
                        || pitch < -90.0f || pitch > 90.0f) {
                    return;
                }
                state.clientCamera = new ClientCamera(Mth.wrapDegrees(yaw), pitch);
            }
            case UNBIND_CLIENT_CAMERA -> {
                state.clientCamera = null;
                clearCameraPath(player);
            }
            case UNBIND_CAMERA -> {
                dev.xcolorful.cgcmixin.overrider.core.missile.MissileManager.onRemoteCameraUnbound(player);
                stopRemoteCamera(player, false);
            }
        }
    }

    // --------Camera path--------

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable CameraPathSession startCameraPath(ServerPlayer player, List<CameraPath> paths) {
        if (player == null || paths == null) {
            return null;
        }
        PlayerState state = state(player);
        if (state.clientViewState != null
                && state.clientViewState.source() == C2SMessageViewState.Source.CAMERA_PATH) {
            state.clientViewState = null;
        }
        if (paths.size() < 2 || paths.stream().anyMatch(path ->
                path.durationMillis() < 0L
                        || (path.yaw() != null && !Float.isFinite(path.yaw()))
                        || (path.pitch() != null && !Float.isFinite(path.pitch()))
                        || (path.roll() != null && !Float.isFinite(path.roll())))) {
            state.cameraPathSession = null;
            return null;
        }
        List<Vec3> points = resolveCameraPathPoints(player, paths);
        if (points == null) {
            state.cameraPathSession = null;
            return null;
        }
        long remainingDurationMillis = MAX_PATH_TOTAL_MILLIS;
        List<Long> segmentDurationMillis = new ArrayList<>();
        for (int index = 1; index < paths.size(); index++) {
            long duration = Math.min(paths.get(index).durationMillis(), remainingDurationMillis);
            remainingDurationMillis -= duration;
            segmentDurationMillis.add(duration);
        }
        if (segmentDurationMillis.stream().noneMatch(duration -> duration > 0L)) {
            state.cameraPathSession = null;
            return null;
        }
        long serverTick = currentTick(player);
        CameraPathSession session = new CameraPathSession(
                NEXT_CAMERA_PATH_SESSION_ID.incrementAndGet(),
                player.level().dimension(),
                points,
                segmentDurationMillis,
                serverTick + MAX_PATH_START_DELAY_TICKS);
        state.cameraPathSession = session;
        return session;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void clearCameraPath(ServerPlayer player) {
        if (player == null) {
            return;
        }
        PlayerState state = STATES.get(player.getUUID());
        if (state == null) {
            return;
        }
        if (state.clientViewState != null
                && state.clientViewState.source() == C2SMessageViewState.Source.CAMERA_PATH) {
            state.clientViewState = null;
        }
        state.cameraPathSession = null;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable CameraPathSession getCameraPathSession(ServerPlayer player) {
        PlayerState state = player == null ? null : STATES.get(player.getUUID());
        return state == null ? null : state.cameraPathSession;
    }

    private static @Nullable List<Vec3> resolveCameraPathPoints(ServerPlayer player, List<CameraPath> paths) {
        Vec3 initialPosition = player.getEyePosition();
        double lastX = initialPosition.x;
        double lastY = initialPosition.y;
        double lastZ = initialPosition.z;
        List<Vec3> points = new ArrayList<>(paths.size());
        for (CameraPath path : paths) {
            double currentX = path.x() != null ? path.x() : lastX;
            double currentY = path.y() != null ? path.y() : lastY;
            double currentZ = path.z() != null ? path.z() : lastZ;
            if (!Double.isFinite(currentX) || !Double.isFinite(currentY) || !Double.isFinite(currentZ)) {
                return null;
            }
            lastX = currentX;
            lastY = currentY;
            lastZ = currentZ;
            Vec3 basePosition = player.position();
            Vec3 position = switch (path.coordinateType()) {
                case WORLD_SPACE -> new Vec3(currentX, currentY, currentZ);
                case MODEL_SPACE_NO_ROTATION -> basePosition.add(currentX, currentY, currentZ);
                case MODEL_SPACE_Y_ROTATION_ONLY -> new Vec3(currentX, currentY, currentZ)
                        .yRot((float) Math.toRadians(-player.getYRot()))
                        .add(basePosition);
                case MODEL_SPACE_WITH_ROTATION -> new Vec3(currentX, currentY, currentZ)
                        .xRot((float) Math.toRadians(-player.getXRot()))
                        .yRot((float) Math.toRadians(-player.getYRot()))
                        .add(basePosition);
            };
            points.add(position);
        }
        return points;
    }

    // --------Remote camera--------

    @NeedHumanReview
    @PureAiGenerated
    public static boolean startRemoteCamera(ServerPlayer player, int entityId, boolean allowMove,
                                            boolean allowRotate, int durationTicks) {
        if (player == null || !player.isAlive()) {
            return false;
        }
        Entity entity = resolveEntity(player, entityId);
        if (entity == null || entity == player) {
            return false;
        }
        PlayerState state = state(player);
        long serverTick = currentTick(player);
        long expiresAtTick = durationTicks > 0 ? serverTick + durationTicks : -1L;
        state.remoteCamera = new RemoteCameraSession(entityId, allowMove, allowRotate,
                expiresAtTick, player.level().dimension());
        player.setCamera(entity);
        SendUtils.sendMessageToPlayer(player, new S2CMessageRemoteCamera(
                true, entityId, allowMove, allowRotate, durationTicks));
        return true;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean stopRemoteCamera(ServerPlayer player, boolean notifyClient) {
        if (player == null) {
            return false;
        }
        PlayerState state = STATES.get(player.getUUID());
        if (state == null) {
            return false;
        }
        boolean hadSession = state.remoteCamera != null;
        state.remoteCamera = null;
        if (state.clientViewState != null
                && state.clientViewState.source() == C2SMessageViewState.Source.REMOTE_PROJECTILE) {
            state.clientViewState = null;
        }
        if (hadSession) {
            player.setCamera(player);
            if (notifyClient) {
                SendUtils.sendMessageToPlayer(player, new S2CMessageRemoteCamera(
                        false, -1, true, true, 0));
            }
        }
        return hadSession;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable RemoteCameraSession getRemoteCameraSession(ServerPlayer player) {
        PlayerState state = player == null ? null : STATES.get(player.getUUID());
        return state == null ? null : state.remoteCamera;
    }

    // --------Lifecycle / tick--------

    @NeedHumanReview
    @PureAiGenerated
    public static void clear(ServerPlayer player) {
        if (player == null) {
            return;
        }
        PlayerState state = STATES.remove(player.getUUID());
        if (state != null && state.remoteCamera != null) {
            player.setCamera(player);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void discardPlayer(ServerPlayer player) {
        if (player != null) {
            STATES.remove(player.getUUID());
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void clearAll() {
        STATES.clear();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void onServerTick() {
        MinecraftServer server = CustomGun.getMinecraftServer();
        if (server == null) {
            return;
        }
        long tick = server.getTickCount();
        for (UUID uuid : new ArrayList<>(STATES.keySet())) {
            PlayerState state = STATES.get(uuid);
            if (state == null) {
                continue;
            }
            ServerPlayer player = server.getPlayerList().getPlayer(uuid);
            if (player == null) {
                STATES.remove(uuid);
                continue;
            }
            RemoteCameraSession remote = state.remoteCamera;
            if (remote != null) {
                boolean invalid = remote.isExpired(tick)
                        || !remote.dimension().equals(player.level().dimension())
                        || resolveEntity(player, remote.entityId()) == null;
                if (invalid) {
                    stopRemoteCamera(player, true);
                }
            }
            CameraPathSession path = state.cameraPathSession;
            if (path != null && path.isExpired(tick)) {
                clearCameraPath(player);
            }
            if (state.remoteCamera == null && state.cameraPathSession == null
                    && state.clientCamera == null && state.clientViewState == null) {
                STATES.remove(uuid);
            }
        }
    }

    /**
     * 解析玩家当前观察视角（供 F13 相机射线条件与 {@link CameraRaycastService} 使用）。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static CameraView resolve(ServerPlayer player) {
        PlayerState state = STATES.get(player.getUUID());
        long serverTick = currentTick(player);
        if (state != null) {
            PlayerViewState view = state.clientViewState;
            if (view != null && serverTick - view.lastServerTick() >= 0L
                    && serverTick - view.lastServerTick() <= MAX_STATE_AGE_TICKS) {
                switch (view.source()) {
                    case PLAYER -> {
                    }
                    case REMOTE_PROJECTILE -> {
                        RemoteCameraSession remote = state.remoteCamera;
                        Entity entity = view.cameraEntityId() == null ? null : resolveEntity(player, view.cameraEntityId());
                        if (remote != null && entity != null && entity.getId() == remote.entityId()
                                && view.cameraEntityId() == remote.entityId()) {
                            return new CameraView(entity.getEyePosition(1.0f),
                                    Vec3.directionFromRotation(view.pitch(), view.yaw()),
                                    entity, player);
                        }
                    }
                    case CAMERA_PATH -> {
                        CameraPathSession session = state.cameraPathSession;
                        if (session != null && player.level() instanceof ServerLevel level) {
                            Vec3 origin = session.resolveOrigin(view.cameraPathSessionId(), serverTick, level);
                            if (origin != null) {
                                return new CameraView(origin,
                                        Vec3.directionFromRotation(view.pitch(), view.yaw()),
                                        player, player);
                            }
                        }
                    }
                }
            }
        }
        return new CameraView(player.getEyePosition(), player.getLookAngle(), player, player);
    }

    private static PlayerState state(ServerPlayer player) {
        return STATES.computeIfAbsent(player.getUUID(), ignored -> new PlayerState());
    }

    private static @Nullable Entity resolveEntity(ServerPlayer player, int entityId) {
        Entity entity = player.level().getEntity(entityId);
        if (entity == null || entity.isRemoved() || entity.level() != player.level()) {
            return null;
        }
        return entity;
    }

    private static long currentTick(ServerPlayer player) {
        return player.server == null ? 0L : player.server.getTickCount();
    }
}
