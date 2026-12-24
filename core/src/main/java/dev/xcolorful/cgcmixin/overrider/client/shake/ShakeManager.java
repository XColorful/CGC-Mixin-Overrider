package dev.xcolorful.cgcmixin.overrider.client.shake;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.extras.AimShake;
import dev.xcolorful.cgcmixin.overrider.core.extras.ExtrasLookup;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtrasNbt;
import dev.xcolorful.customgun.client.api.event.IComputeCameraAnglesEvent;
import dev.xcolorful.customgun.core.api.entity.shooter.ILivingShooterGetter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * 客户端镜头抖动管理（对应上游 {@code ShakeManager}）。
 * <ul>
 *     <li>瞄准抖动：每客户端 tick 读取主手枪械的 {@code aim_shake} 数据与瞄准状态，维护持续抖动；</li>
 *     <li>服务端触发抖动：由 S2C 消息加入列表，按持续时间自动结束；</li>
 *     <li>渲染阶段在 CGC {@code COMPUTE_CAMERA_ANGLES_EVENT} 中叠加俯仰/偏航偏移。</li>
 * </ul>
 */
@NeedHumanReview
@PureAiGenerated
public final class ShakeManager {

    public static final long AIM_SHAKE_DURATION_MILLIS = 24L * 60L * 60L * 1000L;

    private static final List<Shake> TRIGGERED_SHAKES = new ArrayList<>();
    private static @Nullable Shake aimShake;

    private ShakeManager() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void onClientTick() {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null) {
            aimShake = null;
            return;
        }

        ItemStack gun = player.getMainHandItem();
        AimShake data = ExtrasLookup.getGunExtras(gun).aimShake();
        if (data == null) {
            aimShake = null;
            return;
        }

        if (!ILivingShooterGetter.cgc$fromLivingEntity(player).cgc$getSynIsAiming()) {
            aimShake = null;
            return;
        }

        if (aimShake == null) {
            aimShake = new Shake(
                    data.amplitudeYRot(),
                    data.amplitudeXRot(),
                    AIM_SHAKE_DURATION_MILLIS,
                    data.frequencyHz(),
                    data.randomness(),
                    data.dynamicPhaseOffset(),
                    data.phaseOffsetYRot(),
                    data.phaseOffsetXRot(),
                    data.delay()
            );
        }

        aimShake.setAmplitudeXRot(data.amplitudeXRot() * GunExtrasNbt.getAimShakeXModifier(player, gun));
        aimShake.setAmplitudeYRot(data.amplitudeYRot() * GunExtrasNbt.getAimShakeYModifier(player, gun));
        aimShake.setFrequencyHz(data.frequencyHz() * GunExtrasNbt.getAimShakeFrequencyModifier(player, gun));
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void add(Shake shake) {
        TRIGGERED_SHAKES.add(shake);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void stopTriggeredShakes() {
        TRIGGERED_SHAKES.clear();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void reset() {
        TRIGGERED_SHAKES.clear();
        aimShake = null;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void applyToCamera(IComputeCameraAnglesEvent event) {
        long now = System.currentTimeMillis();
        float pitch = event.getPitch();
        float yaw = event.getYaw();
        boolean changed = false;

        Iterator<Shake> iterator = TRIGGERED_SHAKES.iterator();
        while (iterator.hasNext()) {
            Shake shake = iterator.next();
            float[] offset = shake.sample(now);
            if (offset == null) {
                iterator.remove();
                continue;
            }
            pitch = Mth.clamp(pitch + offset[0], -90.0f, 90.0f);
            yaw += offset[1];
            changed = true;
        }

        if (aimShake != null) {
            float[] offset = aimShake.sample(now);
            if (offset == null) {
                aimShake = null;
            } else {
                pitch = Mth.clamp(pitch + offset[0], -90.0f, 90.0f);
                yaw += offset[1];
                changed = true;
            }
        }

        if (changed) {
            event.setPitch(pitch);
            event.setYaw(yaw);
        }
    }
}
