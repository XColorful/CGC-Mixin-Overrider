package dev.xcolorful.cgcmixin.overrider.core.extras;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.entity.ShootState;
import org.jetbrains.annotations.Nullable;

/**
 * 枪械物品 NBT {@code Extras} 扩展键名（对应上游 {@code GunKeys}）。
 * <p>
 * 属性乘数键与玩家扩展数据中的同名键相乘；Recoil/Spread 支持按射击状态分别配置，
 * 找不到对应状态键时回退到 {@code All} 前缀键。CGC 的 {@link ShootState#PRONE} 对应上游 {@code Lie}。
 */
@NeedHumanReview
@PureAiGenerated
public final class GunKeys {

    public static final String ROOT = "Extras";
    public static final String UNDER_BARREL_ROOT = "UnderBarrelRoot";
    public static final String USING_UNDER_BARREL = "UsingUnderBarrel";
    public static final String EXTRA_AMMO = "ExtraAmmo";
    public static final String OVERRIDE_BULLET_AMOUNT = "OverrideBulletAmount";
    public static final String HIDE_AMMO_COUNT = "HideAmmoCount";
    public static final String OVERRIDE_AMMO_COUNT = "OverrideAmmoCount";

    public static final String RPM_MODIFIER = "RPMModifier";
    public static final String AIM_SHAKE_X_MODIFIER = "AimShakeXModifier";
    public static final String AIM_SHAKE_Y_MODIFIER = "AimShakeYModifier";
    public static final String AIM_SHAKE_FREQUENCY_MODIFIER = "AimShakeFrequencyModifier";
    public static final String RELOAD_TIME_MODIFIER = "ReloadTimeModifier";
    public static final String AIM_TIME_MODIFIER = "AimTimeModifier";
    public static final String DRAW_TIME_MODIFIER = "DrawSpeedModifier";
    public static final String BOLT_TIME_MODIFIER = "BoltSpeedModifier";
    public static final String JUMP_SPREAD_MODIFIER = "JumpSpreadModifier";

    public static final String DURABILITY_DAMAGE = "DurabilityDamage";
    public static final String OVERRIDE_BLOCKING_POWER = "OverrideBlockingPower";
    public static final String MISSILE_FLIGHT_PROFILE_TYPE = "MissileFlightProfileType";
    public static final String ENFORCING_SIMPLE_LOCK_MODE = "EnforcingSimpleLockMode";
    public static final String OVERRIDE_TEXTURE = "OverrideTexture";
    public static final String OVERRIDE_NIGHT_VISION = "OverrideNightVision";
    public static final String OVERRIDE_THERMAL_IMAGING = "OverrideThermalImaging";
    public static final String OVERRIDE_MONOCHROME = "OverrideMonochrome";
    public static final String FLASHLIGHT = "Flashlight";
    public static final String GUN_UUID = "GunUUID";

    public static final String RECOIL_SUFFIX = "RecoilModifier";
    public static final String SPREAD_SUFFIX = "SpreadModifier";

    private GunKeys() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static String getRecoilKey(@Nullable ShootState state) {
        return getStatePrefix(state) + RECOIL_SUFFIX;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static String getSpreadKey(@Nullable ShootState state) {
        return getStatePrefix(state) + SPREAD_SUFFIX;
    }

    /**
     * 状态前缀使用上游 TaCZ 名称（{@code Lie} 对应 CGC {@code PRONE}），
     * {@code RIDE}/{@code LEVITATE} 没有独立上游键，回退到 {@code All}。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static String getStatePrefix(@Nullable ShootState state) {
        if (state == null) {
            return "All";
        }
        return switch (state) {
            case STAND -> "Stand";
            case MOVE -> "Move";
            case SNEAK -> "Sneak";
            case PRONE -> "Lie";
            case AIM -> "Aim";
            case RIDE, LEVITATE -> "All";
        };
    }
}
