package dev.xcolorful.cgcmixin.overrider.client.camera;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.network.message.camera.C2SMessageCameraControl;
import dev.xcolorful.cgcmixin.overrider.core.network.message.camera.S2CMessageRemoteCamera;
import dev.xcolorful.cgcmixin.overrider.core.util.SendUtils;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * F17 客户端远程相机会话（对应上游 {@code RemoteCameraSession}）。
 * <ul>
 *     <li>由 {@code S2CMessageRemoteCamera} 激活，确保原版相机实体指向目标实体并设为第一人称；</li>
 *     <li>每 tick 校验目标实体仍存在/存活/同维度且仍为当前相机实体，失效时恢复玩家相机并通知服务端解绑；</li>
 *     <li>根据 {@code allowMove}/{@code allowRotate} 向输入锁提供移动与转向锁定状态；</li>
 *     <li>目标实体移动速度足够时按其运动方向计算相机 yaw/pitch，否则使用实体视线方向。</li>
 * </ul>
 */
@NeedHumanReview
@PureAiGenerated
public final class RemoteCameraSession {

    private static final double MOVEMENT_EPSILON_SQR = 0.001;

    private static @Nullable Integer boundEntityId;
    private static boolean allowMove = true;
    private static boolean allowRotate = true;
    private static @Nullable CameraType originalCameraType;

    private RemoteCameraSession() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isActive() {
        return boundEntityId != null;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable Integer getBoundEntityId() {
        return boundEntityId;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isMoveLocked() {
        return boundEntityId != null && !allowMove;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isRotateLocked() {
        return boundEntityId != null && !allowRotate;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void apply(S2CMessageRemoteCamera message) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null) {
            close(false);
            return;
        }
        Entity entity = mc.level.getEntity(message.entityId());
        if (entity == null || entity.isRemoved() || entity == player) {
            close(true);
            return;
        }
        if (boundEntityId == null) {
            originalCameraType = mc.options.getCameraType();
        }
        boundEntityId = message.entityId();
        allowMove = message.allowMove();
        allowRotate = message.allowRotate();
        mc.setCameraEntity(entity);
        mc.options.setCameraType(CameraType.FIRST_PERSON);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void onClientTick() {
        Integer entityId = boundEntityId;
        if (entityId == null) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        Entity entity = mc.level == null ? null : mc.level.getEntity(entityId);
        if (player == null || entity == null || entity.isRemoved() || !entity.isAlive()
                || mc.getCameraEntity() != entity) {
            close(player != null);
            return;
        }
        mc.options.setCameraType(CameraType.FIRST_PERSON);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void close(boolean notifyServer) {
        if (boundEntityId == null && originalCameraType == null) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        boundEntityId = null;
        allowMove = true;
        allowRotate = true;
        if (player != null) {
            mc.setCameraEntity(player);
        }
        if (originalCameraType != null) {
            mc.options.setCameraType(originalCameraType);
            originalCameraType = null;
        }
        if (notifyServer && player != null) {
            SendUtils.sendMessageToServer(new C2SMessageCameraControl(
                    C2SMessageCameraControl.Action.UNBIND_CAMERA, null, null));
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void reset() {
        boundEntityId = null;
        allowMove = true;
        allowRotate = true;
        originalCameraType = null;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static float[] resolveCameraAngles(Entity entity, float partialTick) {
        Vec3 movement = entity.getDeltaMovement();
        if (movement.lengthSqr() > MOVEMENT_EPSILON_SQR) {
            double length = movement.length();
            double dy = Mth.clamp(movement.y / length, -1.0, 1.0);
            double dx = movement.x / length;
            double dz = movement.z / length;
            float pitch = (float) Math.toDegrees(-Math.asin(dy));
            float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
            return new float[] {yaw, pitch};
        }
        return new float[] {entity.getViewYRot(partialTick), entity.getViewXRot(partialTick)};
    }
}
