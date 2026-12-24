package dev.xcolorful.cgcmixin.overrider.core.dash;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 服务端冲刺管理器（对应上游 TaCZ Arcana {@code DashManager}，扩展持续时间、冷却与任意实体支持）。
 * <p>
 * 供 F14 技能动作及调试指令调用 {@link #startDash(LivingEntity, DashSpec)}；当前 tick 由
 * {@code DashTickHandler} 订阅 CGC {@code SERVER_TICK_EVENT} 驱动。
 */
@NeedHumanReview
@PureAiGenerated
public final class DashManager {

    private static final Map<UUID, DashInstance> ACTIVE_DASHES = new HashMap<>();
    private static final Map<UUID, Integer> COOLDOWNS = new HashMap<>();

    private DashManager() {
    }

    /**
     * 为实体启动一次冲刺；实体已失效、正在冲刺、处于冷却或参数非法时返回 {@code false}。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static boolean startDash(LivingEntity entity, DashSpec spec) {
        if (entity.level().isClientSide() || !entity.isAlive() || entity.isRemoved()) {
            return false;
        }
        if (spec == null || spec.mode() == null || spec.direction() == null || spec.damageType() == null) {
            return false;
        }
        if (!isValidDirection(spec.direction())) {
            return false;
        }
        if (!Double.isFinite(spec.speed()) || spec.speed() <= 0.0
                || !Double.isFinite(spec.drag()) || spec.drag() < 0.0
                || spec.durationTicks() < 0 || spec.cooldownTicks() < 0
                || Float.isNaN(spec.impactDamage()) || spec.impactDamage() < 0.0f
                || Float.isNaN(spec.selfImpactDamage()) || spec.selfImpactDamage() < 0.0f) {
            return false;
        }
        UUID id = entity.getUUID();
        if (ACTIVE_DASHES.containsKey(id) || COOLDOWNS.getOrDefault(id, 0) > 0) {
            return false;
        }
        ACTIVE_DASHES.put(id, new DashInstance(
                entity,
                spec.mode(),
                spec.direction().normalize(),
                spec.speed(),
                spec.drag(),
                spec.durationTicks(),
                spec.cooldownTicks(),
                spec.applyEnvironment(),
                spec.damageType(),
                spec.impactDamage(),
                spec.selfImpactDamage()
        ));
        return true;
    }

    /**
     * 主动停止实体当前冲刺；正常结束或主动停止均施加该次冲刺配置的冷却。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static boolean stopDash(LivingEntity entity) {
        DashInstance instance = ACTIVE_DASHES.remove(entity.getUUID());
        if (instance == null) {
            return false;
        }
        instance.finish();
        if (instance.getCooldownTicks() > 0) {
            COOLDOWNS.put(entity.getUUID(), instance.getCooldownTicks());
        }
        return true;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isDashing(LivingEntity entity) {
        return ACTIVE_DASHES.containsKey(entity.getUUID());
    }

    @NeedHumanReview
    @PureAiGenerated
    public static int getCooldownTicks(LivingEntity entity) {
        return COOLDOWNS.getOrDefault(entity.getUUID(), 0);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable DashInstance getActiveDash(LivingEntity entity) {
        return ACTIVE_DASHES.get(entity.getUUID());
    }

    /**
     * 玩家登出时移除冲刺与冷却，不施加新冷却，避免重新登录后残留状态。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void onPlayerLoggedOut(LivingEntity player) {
        DashInstance instance = ACTIVE_DASHES.remove(player.getUUID());
        if (instance != null) {
            instance.finish();
        }
        COOLDOWNS.remove(player.getUUID());
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void onServerTick() {
        if (ACTIVE_DASHES.isEmpty() && COOLDOWNS.isEmpty()) {
            return;
        }
        COOLDOWNS.entrySet().removeIf(entry -> {
            int remaining = entry.getValue() - 1;
            entry.setValue(remaining);
            return remaining <= 0;
        });
        List<UUID> ids = new ArrayList<>(ACTIVE_DASHES.keySet());
        for (UUID id : ids) {
            DashInstance instance = ACTIVE_DASHES.get(id);
            if (instance == null) {
                continue;
            }
            if (!instance.tick()) {
                ACTIVE_DASHES.remove(id);
                if (instance.getCooldownTicks() > 0) {
                    COOLDOWNS.put(id, instance.getCooldownTicks());
                }
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void clear() {
        for (DashInstance instance : ACTIVE_DASHES.values()) {
            instance.finish();
        }
        ACTIVE_DASHES.clear();
        COOLDOWNS.clear();
    }

    /**
     * 由 yaw/pitch 计算单位方向向量（与上游 {@code DashManager.getDirectionVec} 一致）。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static Vec3 getDirectionVec(float yaw, float pitch) {
        float yawRad = (float) Math.toRadians(yaw);
        float pitchRad = (float) Math.toRadians(-pitch);
        float cosPitch = (float) Math.cos(pitchRad);
        return new Vec3(
                -Math.sin(yawRad) * cosPitch,
                Math.sin(pitchRad),
                Math.cos(yawRad) * cosPitch
        ).normalize();
    }

    /**
     * 按模式计算冲刺方向：仅 {@link DashMode#OMNI_DIRECTIONAL} 使用 pitch，其余模式水平冲刺。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static Vec3 getDashDirection(DashMode mode, float yaw, float pitch) {
        return getDirectionVec(yaw, mode == DashMode.OMNI_DIRECTIONAL ? pitch : 0.0f);
    }

    private static boolean isValidDirection(Vec3 direction) {
        return Double.isFinite(direction.x) && Double.isFinite(direction.y) && Double.isFinite(direction.z)
                && direction.lengthSqr() > 1.0e-12;
    }
}
