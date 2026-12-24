package dev.xcolorful.cgcmixin.overrider.client.camera;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.camera.CameraInterpolation;
import dev.xcolorful.cgcmixin.overrider.core.camera.CameraPath;
import dev.xcolorful.cgcmixin.overrider.core.network.message.camera.C2SMessageCameraControl;
import dev.xcolorful.customgun.client.api.event.IComputeCameraAnglesEvent;
import dev.xcolorful.cgcmixin.overrider.core.util.SendUtils;
import net.minecraft.client.Camera;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * F17 客户端镜头路径相机管理（对应上游 {@code CameraManager}）。
 * <ul>
 *     <li>接收 {@code S2CMessageCameraPath}，解析世界/模型空间路径点为绝对坐标；</li>
 *     <li>在 CGC {@code COMPUTE_CAMERA_ANGLES_EVENT} 中按 Catmull-Rom 样条与 smoothstep 插值相机位置，
 *     并按最短弧插值 yaw 与线性插值 pitch/roll；</li>
 *     <li>路径期间切换为第三人称背面相机类型并可按 {@code allowMove}/{@code allowRotate} 锁定输入；</li>
 *     <li>每 tick 通过 {@code UPDATE_CLIENT_CAMERA} 上报当前相机角度，路径结束或失效时恢复原视角并通知服务端解绑。</li>
 * </ul>
 */
@NeedHumanReview
@PureAiGenerated
public final class CameraManager {

    private static boolean modified;
    private static boolean moveLock;
    private static boolean rotateLock;
    private static long sessionId;
    private static final List<CameraPath> PATHS = new ArrayList<>();
    private static long startTimeMillis;
    private static Vec3 initialPos = Vec3.ZERO;
    private static final float[] INITIAL_ROT = new float[3];
    private static final List<Vec3> RESOLVED_POSITIONS = new ArrayList<>();
    private static final List<float[]> RESOLVED_ROTATIONS = new ArrayList<>();
    private static CameraType lastCameraType = CameraType.FIRST_PERSON;
    private static boolean savedCameraType;
    private static int lastSyncTick;

    private CameraManager() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void start(List<CameraPath> paths, boolean allowMove, boolean allowRotate, long newSessionId) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || paths.size() < 2) {
            reset(false);
            return;
        }
        if (!savedCameraType) {
            lastCameraType = mc.options.getCameraType();
            savedCameraType = true;
        }
        PATHS.clear();
        moveLock = !allowMove;
        rotateLock = !allowRotate;
        sessionId = newSessionId;
        PATHS.addAll(paths);

        initialPos = player.getEyePosition();
        Camera camera = mc.gameRenderer.getMainCamera();
        INITIAL_ROT[0] = camera.getYRot();
        INITIAL_ROT[1] = camera.getXRot();
        INITIAL_ROT[2] = 0.0f;
        resolveAllPaths(player);
        startTimeMillis = System.currentTimeMillis();
        modified = true;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void reset(boolean notifyServer) {
        boolean wasActive = modified || sessionId != 0L || !PATHS.isEmpty();
        modified = false;
        moveLock = false;
        rotateLock = false;
        sessionId = 0L;
        PATHS.clear();
        RESOLVED_POSITIONS.clear();
        RESOLVED_ROTATIONS.clear();
        Minecraft mc = Minecraft.getInstance();
        if (savedCameraType) {
            mc.options.setCameraType(lastCameraType);
            savedCameraType = false;
        }
        if (wasActive && notifyServer) {
            SendUtils.sendMessageToServer(new C2SMessageCameraControl(
                    C2SMessageCameraControl.Action.UNBIND_CLIENT_CAMERA, null, null));
        }
    }

    private static void resolveAllPaths(LocalPlayer player) {
        RESOLVED_POSITIONS.clear();
        RESOLVED_ROTATIONS.clear();
        double lastX = initialPos.x;
        double lastY = initialPos.y;
        double lastZ = initialPos.z;
        float lastYaw = INITIAL_ROT[0];
        float lastPitch = INITIAL_ROT[1];
        float lastRoll = INITIAL_ROT[2];
        for (CameraPath path : PATHS) {
            double currentX = path.x() != null ? path.x() : lastX;
            double currentY = path.y() != null ? path.y() : lastY;
            double currentZ = path.z() != null ? path.z() : lastZ;
            float currentYaw = path.yaw() != null ? path.yaw() : lastYaw;
            float currentPitch = path.pitch() != null ? path.pitch() : lastPitch;
            float currentRoll = path.roll() != null ? path.roll() : lastRoll;
            lastX = currentX;
            lastY = currentY;
            lastZ = currentZ;
            lastYaw = currentYaw;
            lastPitch = currentPitch;
            lastRoll = currentRoll;

            Vec3 basePos = player.position();
            Vec3 absPos = switch (path.coordinateType()) {
                case WORLD_SPACE -> new Vec3(currentX, currentY, currentZ);
                case MODEL_SPACE_NO_ROTATION -> basePos.add(currentX, currentY, currentZ);
                case MODEL_SPACE_Y_ROTATION_ONLY -> new Vec3(currentX, currentY, currentZ)
                        .yRot((float) Math.toRadians(-player.getYRot()))
                        .add(basePos);
                case MODEL_SPACE_WITH_ROTATION -> new Vec3(currentX, currentY, currentZ)
                        .xRot((float) Math.toRadians(-player.getXRot()))
                        .yRot((float) Math.toRadians(-player.getYRot()))
                        .add(basePos);
            };
            RESOLVED_POSITIONS.add(absPos);
            RESOLVED_ROTATIONS.add(new float[] {currentYaw, currentPitch, currentRoll});
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void applyToCamera(IComputeCameraAnglesEvent event) {
        if (!modified || RESOLVED_POSITIONS.isEmpty()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.getCameraEntity() != player) {
            return;
        }
        long elapsedMillis = System.currentTimeMillis() - startTimeMillis;
        long accumulatedMillis = 0L;
        int targetIndex = -1;
        for (int index = 1; index < PATHS.size(); index++) {
            long segmentMillis = PATHS.get(index).durationMillis();
            if (elapsedMillis < accumulatedMillis + segmentMillis) {
                targetIndex = index;
                break;
            }
            accumulatedMillis += segmentMillis;
        }
        if (targetIndex == -1) {
            reset(true);
            return;
        }
        mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        long segmentMillis = PATHS.get(targetIndex).durationMillis();
        if (segmentMillis <= 0L) {
            return;
        }
        float alpha = (elapsedMillis - accumulatedMillis) / (float) segmentMillis;
        float smoothAlpha = CameraInterpolation.smoothstep(alpha);

        Vec3 v1 = RESOLVED_POSITIONS.get(targetIndex - 1);
        Vec3 v2 = RESOLVED_POSITIONS.get(targetIndex);
        Vec3 v0 = targetIndex > 1
                ? RESOLVED_POSITIONS.get(targetIndex - 2)
                : v1.subtract(v2.subtract(v1));
        Vec3 v3 = targetIndex < RESOLVED_POSITIONS.size() - 1
                ? RESOLVED_POSITIONS.get(targetIndex + 1)
                : v2.add(v2.subtract(v1));
        Vec3 position = new Vec3(
                CameraInterpolation.catmullRom(smoothAlpha, v0.x, v1.x, v2.x, v3.x),
                CameraInterpolation.catmullRom(smoothAlpha, v0.y, v1.y, v2.y, v3.y),
                CameraInterpolation.catmullRom(smoothAlpha, v0.z, v1.z, v2.z, v3.z));
        if (event.getCamera() instanceof CameraPositionAccess access) {
            access.cgcmoverrider$setCameraPosition(position);
        }

        float[] rot1 = RESOLVED_ROTATIONS.get(targetIndex - 1);
        float[] rot2 = RESOLVED_ROTATIONS.get(targetIndex);
        event.setYaw(CameraInterpolation.rotation(smoothAlpha, rot1[0], rot2[0]));
        event.setPitch(Mth.lerp(smoothAlpha, rot1[1], rot2[1]));
        event.setRoll(Mth.lerp(smoothAlpha, rot1[2], rot2[2]));

        int currentTick = player.tickCount;
        if (currentTick != lastSyncTick) {
            lastSyncTick = currentTick;
            SendUtils.sendMessageToServer(new C2SMessageCameraControl(
                    C2SMessageCameraControl.Action.UPDATE_CLIENT_CAMERA,
                    event.getYaw(), event.getPitch()));
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void onClientTick() {
        if (modified) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.level == null) {
                reset(false);
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isModified() {
        return modified;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isMoveLocked() {
        return modified && moveLock;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isRotateLocked() {
        return modified && rotateLock;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static long getSessionId() {
        return sessionId;
    }
}
