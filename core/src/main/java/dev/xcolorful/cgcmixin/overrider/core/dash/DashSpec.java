package dev.xcolorful.cgcmixin.overrider.core.dash;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

/**
 * 一次冲刺的参数（对应上游 {@code Dash} 动作配置与 {@code DashInstance} 字段）。
 * <p>
 * {@code durationTicks} 为 0 表示不限制持续时间，直到速度衰减到低于最小值、撞到方块或实体失效为止；
 * 大于 0 时最多持续指定 tick 数。{@code applyEnvironment} 为上游技能环境修正开关，当前仅保留字段，
 * 尚未接入环境修正管线（见 F14）。
 */
@NeedHumanReview
@PureAiGenerated
public record DashSpec(
        DashMode mode,
        Vec3 direction,
        double speed,
        double drag,
        int durationTicks,
        int cooldownTicks,
        boolean applyEnvironment,
        ResourceLocation damageType,
        float impactDamage,
        float selfImpactDamage
) {
}
