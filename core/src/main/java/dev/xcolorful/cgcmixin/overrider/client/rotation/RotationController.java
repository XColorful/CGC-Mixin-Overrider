package dev.xcolorful.cgcmixin.overrider.client.rotation;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.network.message.rotation.S2CMessageForceRotation;
import dev.xcolorful.cgcmixin.overrider.core.network.message.rotation.S2CMessageRotationState;
import dev.xcolorful.cgcmixin.overrider.core.rotation.RotationLimit;
import dev.xcolorful.cgcmixin.overrider.core.rotation.RotationMath;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * F16 客户端旋转限制与强制转向执行（对应上游 {@code RotationController} 与 {@code Rotation}）。
 * <ul>
 *     <li>接收服务端 {@link S2CMessageRotationState}，只接受 revision 递增且同实体/同维度的状态；</li>
 *     <li>在实体转向阶段（{@code Entity#turn} Mixin）应用 {@link RotationMath} 交集钳制；</li>
 *     <li>接收 {@link S2CMessageForceRotation} 后在客户端 tick 内平滑插值本地玩家视角，强制期间忽略鼠标转向。</li>
 * </ul>
 */
@NeedHumanReview
@PureAiGenerated
public final class RotationController {

    private static final int LEASE_TICKS = 60;
    private static final double MOUSE_TURN_SCALE = 0.15;
    private static final double EPSILON = 1.0e-4;

    private static final class ForceTask {
        private final float startYaw;
        private final float startPitch;
        private final float targetYaw;
        private final float targetPitch;
        private final int durationTicks;
        private int elapsedTicks;

        private ForceTask(float startYaw, float startPitch, float targetYaw, float targetPitch, int durationTicks) {
            this.startYaw = startYaw;
            this.startPitch = startPitch;
            this.targetYaw = targetYaw;
            this.targetPitch = targetPitch;
            this.durationTicks = durationTicks;
        }
    }

    private static List<RotationLimit> limits = List.of();
    private static @Nullable Entity owner;
    private static @Nullable ClientLevel level;
    private static long revision = -1L;
    private static int lease;
    private static boolean applyingTurn;
    private static @Nullable ForceTask forceTask;

    private RotationController() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void acceptState(S2CMessageRotationState packet) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null || packet.revision() <= revision) {
            return;
        }
        if (packet.entityId() != minecraft.player.getId()
                || !packet.dimension().equals(minecraft.level.dimension().location().toString())) {
            return;
        }
        revision = packet.revision();
        limits = packet.limits();
        owner = minecraft.player;
        level = minecraft.level;
        lease = LEASE_TICKS;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void acceptForceRotation(S2CMessageForceRotation packet) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null) {
            return;
        }
        if (packet.durationTicks() <= 0) {
            forceTask = null;
            applyImmediate(player, packet.targetYaw(), packet.targetPitch());
            return;
        }
        forceTask = new ForceTask(packet.startYaw(), packet.startPitch(),
                packet.targetYaw(), packet.targetPitch(), packet.durationTicks());
    }

    /**
     * 实体转向阶段调用：对本地玩家应用旋转限制；强制转向期间取消鼠标转向。
     *
     * @return true 表示已处理（原转向调用应被取消）
     */
    @NeedHumanReview
    @PureAiGenerated
    public static boolean turn(Entity entity, double yaw, double pitch) {
        if (applyingTurn) {
            return false;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (entity != minecraft.player || entity != owner || minecraft.level != level || !entity.isAlive()) {
            return false;
        }
        if (forceTask != null) {
            return true;
        }
        if (limits.isEmpty() || lease <= 0) {
            return false;
        }
        double oldYaw = entity.getYRot();
        double oldPitch = entity.getXRot();
        double[] next = RotationMath.apply(limits, oldYaw, oldPitch,
                oldYaw + yaw * MOUSE_TURN_SCALE, oldPitch + pitch * MOUSE_TURN_SCALE);
        double adjustedYaw = (next[0] - oldYaw) / MOUSE_TURN_SCALE;
        double adjustedPitch = (next[1] - oldPitch) / MOUSE_TURN_SCALE;
        applyingTurn = true;
        try {
            entity.turn(adjustedYaw, adjustedPitch);
        } finally {
            applyingTurn = false;
        }
        return true;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void onClientTick() {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || minecraft.level == null || player != owner || minecraft.level != level
                || !player.isAlive() || --lease <= 0) {
            clearLimits();
        }
        ForceTask task = forceTask;
        if (task == null) {
            return;
        }
        if (player == null || !player.isAlive()) {
            forceTask = null;
            return;
        }
        task.elapsedTicks++;
        double progress = Math.min(1.0, task.elapsedTicks / (double) task.durationTicks);
        double eased = progress * progress * (3.0 - 2.0 * progress);
        float yaw = (float) (task.startYaw + RotationMath.wrap(task.targetYaw - task.startYaw) * eased);
        float pitch = (float) (task.startPitch + (task.targetPitch - task.startPitch) * eased);
        applyImmediate(player, yaw, pitch);
        if (progress >= 1.0) {
            forceTask = null;
        }
    }

    private static void applyImmediate(LocalPlayer player, float yaw, float pitch) {
        float safePitch = Mth.clamp(pitch, -90.0f, 90.0f);
        player.setYRot(yaw);
        player.setXRot(safePitch);
        player.yRotO = yaw;
        player.xRotO = safePitch;
    }

    private static void clearLimits() {
        limits = List.of();
        owner = null;
        level = null;
        lease = 0;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void reset() {
        clearLimits();
        revision = -1L;
        forceTask = null;
        applyingTurn = false;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean hasLimits() {
        return !limits.isEmpty() && lease > 0;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isForcing() {
        return forceTask != null;
    }
}
