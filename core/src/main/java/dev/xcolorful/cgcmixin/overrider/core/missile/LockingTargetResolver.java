package dev.xcolorful.cgcmixin.overrider.core.missile;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.extras.BulletExtraHolder;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtrasNbt;
import dev.xcolorful.customgun.core.api.entity.ShooterProperty;
import dev.xcolorful.customgun.core.api.entity.shooter.ILivingShooterGetter;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;

/**
 * F09 导弹锁定目标解析（对应上游 {@code LockingTargetResolver}）。
 * <p>
 * 支持 {@code EFFECTIVE}/{@code SIMPLE}/{@code RAW}/{@code SKILL} 四种模式：
 * <ul>
 *     <li>{@code RAW}：直接读取玩家原始锁定目标；</li>
 *     <li>{@code SKILL}：读取 F12 技能设置的锁定目标；</li>
 *     <li>{@code SIMPLE}：要求当前弹种锁定时间达到 {@code locking_time}；</li>
 *     <li>{@code EFFECTIVE}：简单锁定/强制简单锁定时同 {@code SIMPLE}，否则同 {@code SKILL}。</li>
 * </ul>
 */
@NeedHumanReview
@PureAiGenerated
public final class LockingTargetResolver {

    /**
     * 锁定解析模式（{@code parameterValue} 用于调试指令参数解析）。
     */
    @NeedHumanReview
    @PureAiGenerated
    public enum Mode {
        EFFECTIVE("effective", true),
        SIMPLE("simple", true),
        RAW("raw", false),
        SKILL("skill", false);

        private final String parameterValue;
        private final boolean defaultRequireAiming;

        Mode(String parameterValue, boolean defaultRequireAiming) {
            this.parameterValue = parameterValue;
            this.defaultRequireAiming = defaultRequireAiming;
        }

        @NeedHumanReview
        @PureAiGenerated
        public String getParameterValue() {
            return this.parameterValue;
        }

        @NeedHumanReview
        @PureAiGenerated
        public boolean isDefaultRequireAiming() {
            return this.defaultRequireAiming;
        }

        @NeedHumanReview
        @PureAiGenerated
        public static @Nullable Mode fromParameter(@Nullable String value) {
            if (value == null) {
                return null;
            }
            String normalized = value.toLowerCase(Locale.ROOT);
            for (Mode mode : values()) {
                if (mode.parameterValue.equals(normalized)) {
                    return mode;
                }
            }
            return null;
        }
    }

    private LockingTargetResolver() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable Entity resolve(ServerPlayer player, Mode mode) {
        return resolve(player, mode, mode.defaultRequireAiming);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable Entity resolve(ServerPlayer player, Mode mode, boolean requireAiming) {
        if (player == null) {
            return null;
        }
        if (requireAiming && !isAiming(player)) {
            return null;
        }
        MissileManager.PlayerState state = MissileManager.getPlayerState(player);
        Entity target;
        switch (mode) {
            case RAW -> target = state.lockingTarget;
            case SKILL -> target = state.skillLockingTarget;
            case SIMPLE -> {
                BulletExtraHolder extras = getCurrentMissileHolder(player);
                if (extras == null) {
                    return null;
                }
                if (state.lockingTime < extras.missileData().lockingTime()) {
                    return null;
                }
                target = state.lockingTarget;
            }
            case EFFECTIVE -> {
                BulletExtraHolder extras = getCurrentMissileHolder(player);
                if (extras == null) {
                    return null;
                }
                if (extras.missileData().isSimpleLocking()
                        || GunExtrasNbt.getEnforcingSimpleLocking(player.getMainHandItem())) {
                    if (state.lockingTime < extras.missileData().lockingTime()) {
                        return null;
                    }
                    target = state.lockingTarget;
                } else {
                    target = state.skillLockingTarget;
                }
            }
            default -> target = null;
        }
        if (target == null || target.isRemoved() || target.level() != player.level()) {
            return null;
        }
        if (target instanceof LivingEntity living && !living.isAlive()) {
            return null;
        }
        return target;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static @Nullable BulletExtraHolder getCurrentMissileHolder(ServerPlayer player) {
        BulletExtraHolder extras = MissileManager.getMainHandBulletExtras(player);
        if (extras == null || !extras.missileData().isMissile()) {
            return null;
        }
        return extras;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean isAiming(ServerPlayer player) {
        ShooterProperty property = ILivingShooterGetter.cgc$fromLivingEntity(player).cgc$getShooterProperty();
        return property != null && property.isAiming;
    }
}
