package dev.xcolorful.cgcmixin.overrider.core.missile;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.extras.BulletExtraHolder;
import dev.xcolorful.cgcmixin.overrider.core.extras.FlightProfileType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * 单枚导弹的运行时状态（对应上游 {@code BulletExtraData} 中与 F09 相关的字段）。
 */
@NeedHumanReview
@PureAiGenerated
public final class MissileRuntimeState {

    boolean needsInit = true;
    @Nullable Entity target;
    @Nullable Vec3 targetPos;
    int radarCheckTickCount = 0;
    int jammingCheckTickCount = 20;
    @Nullable Entity jammingTarget;
    boolean isClimbing = false;
    boolean isStriking = false;
    boolean enforcingSimpleLocking = false;
    @Nullable FlightProfileType flightProfileType;
    @Nullable Vec3 launchPosition;
    int launchTick = -1;
    boolean proximityFuzeArmed = false;
    /**
     * 上一 tick 的制导速度。CGC 在 physicMove 中应用阻力与重力，制导期间用此值作为
     * 下一 tick 的初始速度，避免阻力把导弹持续减速。
     */
    @Nullable Vec3 guidedVelocity;

    MissileRuntimeState() {
    }

    /**
     * 近炸引信是否已解除保险（对应上游 {@code BulletExtraData#isProximityFuzeArmed}）。
     */
    @NeedHumanReview
    @PureAiGenerated
    boolean isProximityFuzeArmed(Entity missile, BulletExtraHolder extras, int missileArmingTicks,
                                 float missileArmingDistance) {
        if (this.proximityFuzeArmed) {
            return true;
        }
        if (this.launchPosition == null) {
            this.launchPosition = missile.position();
            this.launchTick = missile.tickCount;
        }
        int armingTicks = Math.max(0, Math.max(extras.proximityFuzeArmingTicks(), missileArmingTicks));
        double armingDistance = Math.max(0.0, Math.max(extras.proximityFuzeArmingDistance(),
                missileArmingDistance));
        int elapsedTicks = Math.max(0, missile.tickCount - this.launchTick);
        double traveledDistanceSqr = missile.position().distanceToSqr(this.launchPosition);
        this.proximityFuzeArmed = elapsedTicks >= armingTicks
                && traveledDistanceSqr >= armingDistance * armingDistance;
        return this.proximityFuzeArmed;
    }
}
