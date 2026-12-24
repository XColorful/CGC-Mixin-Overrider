package dev.xcolorful.cgcmixin.overrider.client.camera;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.missile.MissileMath;
import dev.xcolorful.cgcmixin.overrider.core.network.message.projectile.C2SMessageMissileControl;
import dev.xcolorful.cgcmixin.overrider.core.network.message.projectile.S2CMessageMissileSync;
import dev.xcolorful.customgun.client.api.event.IComputeCameraAnglesEvent;
import dev.xcolorful.cgcmixin.overrider.core.util.SendUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/**
 * F09 客户端 TV/无人机导弹相机控制（对应上游 {@code RemoteCameraSession} + {@code InputManager} +
 * {@code TACZExpandsClient.onCameraSetup}）：
 * <ul>
 *     <li>接收 {@link S2CMessageMissileSync} 更新导弹实体位置/速度与相机状态；</li>
 *     <li>处理鼠标转向（由 {@code EntityTurnMixin} 转发）、键盘移动输入并上报服务端；</li>
 *     <li>覆盖相机 yaw/pitch，并按 {@code tv_rotation_clamp} 把相机角度限制在导弹转向能力内。</li>
 * </ul>
 */
@NeedHumanReview
@PureAiGenerated
public final class MissileCameraController {

    private static final double MOVEMENT_EPSILON_SQR = 0.001;
    private static final float TURN_SCALE = 0.15f;

    private static boolean active;
    private static int entityId = -1;
    private static float yaw;
    private static float pitch;
    private static Vec3 input = Vec3.ZERO;

    private static boolean rotationLock;
    private static boolean rotationClamp;
    private static float rotationClampModifier = 1.0f;
    private static float accelerationLimit;
    private static float speedPerTick;
    private static float maxSpeedPerTick;

    private static float lastSentYaw;
    private static float lastSentPitch;
    private static Vec3 lastSentInput = Vec3.ZERO;
    private static boolean cameraStateSynchronized;

    private MissileCameraController() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isActive() {
        return active;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static int getEntityId() {
        return entityId;
    }

    /**
     * 处理服务端导弹同步消息（网络 ID 1023）。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void onSync(S2CMessageMissileSync message) {
        if (!message.active()) {
            if (active && (message.entityId() < 0 || message.entityId() == entityId)) {
                resetState();
            }
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null) {
            resetState();
            return;
        }
        Entity entity = mc.level.getEntity(message.entityId());
        if (entity == null || entity.isRemoved()) {
            closeAndNotify();
            return;
        }
        entity.setPos(message.x(), message.y(), message.z());
        entity.xOld = entity.getX();
        entity.yOld = entity.getY();
        entity.zOld = entity.getZ();
        entity.xo = entity.getX();
        entity.yo = entity.getY();
        entity.zo = entity.getZ();
        entity.setYRot(message.yaw());
        entity.setXRot(message.pitch());
        entity.yRotO = entity.getYRot();
        entity.xRotO = entity.getXRot();
        entity.setDeltaMovement(message.velocityX(), message.velocityY(), message.velocityZ());

        boolean firstActivation = !active || entityId != message.entityId();
        active = true;
        entityId = message.entityId();
        rotationLock = message.rotationLock();
        rotationClamp = message.rotationClamp();
        rotationClampModifier = message.rotationClampModifier();
        accelerationLimit = message.accelerationLimit();
        speedPerTick = message.speedPerTick();
        maxSpeedPerTick = message.maxSpeedPerTick();
        if (firstActivation) {
            Vec3 velocity = new Vec3(message.velocityX(), message.velocityY(), message.velocityZ());
            Vec3 direction = velocity.lengthSqr() > MOVEMENT_EPSILON_SQR
                    ? velocity
                    : MissileMath.fixedLookAngle(message.pitch(), message.yaw());
            float[] angles = MissileMath.vecToYawPitch(direction);
            yaw = angles[0];
            pitch = angles[1];
            input = Vec3.ZERO;
            lastSentYaw = yaw;
            lastSentPitch = pitch;
            lastSentInput = input;
            cameraStateSynchronized = false;
        }
    }

    /**
     * 是否由本控制器当前接管相机角度，若是则应用角度并返回 true。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static boolean applyToCamera(IComputeCameraAnglesEvent event) {
        if (!active) {
            return false;
        }
        Entity cameraEntity = Minecraft.getInstance().getCameraEntity();
        if (cameraEntity == null || cameraEntity.getId() != entityId) {
            return false;
        }
        float partialTick = (float) event.getPartialTick();
        updateClamp(cameraEntity, partialTick);
        if (rotationLock) {
            event.setYaw(-(Mth.lerp(partialTick, cameraEntity.yRotO, cameraEntity.getYRot())));
            event.setPitch(-(Mth.lerp(partialTick, cameraEntity.xRotO, cameraEntity.getXRot())));
        } else {
            event.setYaw(yaw);
            event.setPitch(pitch);
        }
        event.setRoll(0.0f);
        return true;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void turn(double yawRaw, double pitchRaw) {
        if (!active) {
            return;
        }
        yaw += (float) yawRaw * TURN_SCALE;
        pitch += (float) pitchRaw * TURN_SCALE;
        while (yaw > 180.0f) {
            yaw -= 360.0f;
        }
        while (yaw < -180.0f) {
            yaw += 360.0f;
        }
        pitch = Mth.clamp(pitch, -90.0f, 90.0f);
    }

    /**
     * 客户端 tick：校验实体与远程相机会话并上报相机输入。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void onClientTick() {
        if (!active) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null) {
            resetState();
            return;
        }
        Entity entity = mc.level.getEntity(entityId);
        Integer boundId = RemoteCameraSession.getBoundEntityId();
        if (entity == null || entity.isRemoved()) {
            closeAndNotify();
            return;
        }
        if (boundId == null || boundId != entityId || mc.getCameraEntity() != entity) {
            if (RemoteCameraSession.isActive() && boundId != null && boundId == entityId) {
                RemoteCameraSession.close(true);
            }
            resetState();
            return;
        }
        updateToServer();
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void updateToServer() {
        Minecraft mc = Minecraft.getInstance();
        double x = (mc.options.keyLeft.isDown() ? 1.0 : 0.0) - (mc.options.keyRight.isDown() ? 1.0 : 0.0);
        double y = (mc.options.keyJump.isDown() ? 1.0 : 0.0) - (mc.options.keyShift.isDown() ? 1.0 : 0.0);
        double z = (mc.options.keyUp.isDown() ? 1.0 : 0.0) - (mc.options.keyDown.isDown() ? 1.0 : 0.0);
        Vec3 currentInput = new Vec3(x, y, z);
        if (!cameraStateSynchronized || yaw != lastSentYaw || pitch != lastSentPitch
                || !currentInput.equals(lastSentInput)) {
            SendUtils.sendMessageToServer(C2SMessageMissileControl.update(yaw, pitch, x, y, z));
            lastSentYaw = yaw;
            lastSentPitch = pitch;
            lastSentInput = currentInput;
            cameraStateSynchronized = true;
        }
        input = currentInput;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void updateClamp(Entity missile, float partialTick) {
        if (!rotationClamp || accelerationLimit <= 0.0f || speedPerTick <= 1.0e-4f) {
            return;
        }
        float missileYaw = -(Mth.lerp(partialTick, missile.yRotO, missile.getYRot()));
        float missilePitch = -(Mth.lerp(partialTick, missile.xRotO, missile.getXRot()));
        double maxDeviationRad = ((double) accelerationLimit / (double) speedPerTick)
                * (double) rotationClampModifier;
        Vec3 currentCameraVec = Vec3.directionFromRotation(pitch, yaw);
        Vec3 missileForwardVec = Vec3.directionFromRotation(missilePitch, missileYaw);
        double dot = Mth.clamp(missileForwardVec.dot(currentCameraVec), -1.0, 1.0);
        double theta = Math.acos(dot);
        if (theta > maxDeviationRad && theta > 1.0e-7) {
            double t = maxDeviationRad / theta;
            Vec3 finalVec = MissileMath.slerp(missileForwardVec, currentCameraVec, t);
            float[] angles = MissileMath.vecToYawPitch(finalVec);
            yaw = angles[0];
            pitch = angles[1];
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void closeAndNotify() {
        int id = entityId;
        resetState();
        Integer boundId = RemoteCameraSession.getBoundEntityId();
        if (boundId != null && boundId == id) {
            RemoteCameraSession.close(true);
        } else {
            SendUtils.sendMessageToServer(C2SMessageMissileControl.unbind());
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void resetState() {
        active = false;
        entityId = -1;
        yaw = 0.0f;
        pitch = 0.0f;
        input = Vec3.ZERO;
        rotationLock = false;
        rotationClamp = false;
        rotationClampModifier = 1.0f;
        accelerationLimit = 0.0f;
        speedPerTick = 0.0f;
        maxSpeedPerTick = 0.0f;
        lastSentYaw = 0.0f;
        lastSentPitch = 0.0f;
        lastSentInput = Vec3.ZERO;
        cameraStateSynchronized = false;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void reset() {
        resetState();
    }
}
