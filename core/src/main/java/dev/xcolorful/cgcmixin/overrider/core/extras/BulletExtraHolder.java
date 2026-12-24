package dev.xcolorful.cgcmixin.overrider.core.extras;

import com.google.gson.JsonObject;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import org.jetbrains.annotations.Nullable;

/**
 * CGC 子弹数据（{@code _BulletData}）的 {@code extras} 扩展数据。
 * <p>
 * 原始 {@code extras} JSON 完整保留在 {@link #rawJson()} 中，供 CGC 资源同步通过
 * {@code writeCustomValue} 原样回传；错误字段记录警告并使用默认值。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"CGC 适配版：由 ResourcePojo Mixin 在解析 _BulletData 的 extras 字段时构建，字段语义对应 TaCZ Arcana BulletExtraHolder"})
public record BulletExtraHolder(
        int penetration,
        boolean penetrationDecay,
        MissileData missileData,
        HookData hookData,
        ResistanceTable resistanceTable,
        float proximityFuzeRange,
        int proximityFuzeArmingTicks,
        float proximityFuzeArmingDistance,
        float proximityFuzeMinSpeed,
        boolean startExplosionDelayOnImpact,
        boolean deflection,
        int maxDeflectionCount,
        float deflectionSpeedFactor,
        float deflectionDamageFactor,
        float minIncidenceAngle,
        boolean renderPenetrationBulletHole,
        boolean renderDeflectionBulletHole,
        boolean renderNormalBulletHole,
        JsonObject rawJson
) {

    @NeedHumanReview
    @PureAiGenerated
    public static BulletExtraHolder parse(@Nullable JsonObject raw, String context) {
        JsonObject object = raw == null ? new JsonObject() : raw;
        JsonObject missileObject = ExtrasJson.getObject(object, "missile", context);
        JsonObject hookObject = ExtrasJson.getObject(object, "hook", context);
        JsonObject blockTableObject = ExtrasJson.getObject(object, "block_table", context);
        return new BulletExtraHolder(
                ExtrasJson.getInt(object, "penetration", 0, context),
                ExtrasJson.getBoolean(object, "penetration_decay", true, context),
                MissileData.parse(missileObject, context + ".missile"),
                HookData.parse(hookObject, context + ".hook"),
                ResistanceTable.parse(blockTableObject, context + ".block_table"),
                ExtrasJson.getFloat(object, "proximity_fuze_range", 0.0f, context),
                ExtrasJson.getInt(object, "proximity_fuze_arming_ticks", 0, context),
                ExtrasJson.getFloat(object, "proximity_fuze_arming_distance", 0.0f, context),
                ExtrasJson.getFloat(object, "proximity_fuze_min_speed", 0.0f, context),
                ExtrasJson.getBoolean(object, "start_explosion_delay_on_impact", false, context),
                ExtrasJson.getBoolean(object, "deflection", false, context),
                ExtrasJson.getInt(object, "max_deflection_count", 1, context),
                ExtrasJson.getFloat(object, "deflection_speed_factor", 0.5f, context),
                ExtrasJson.getFloat(object, "deflection_damage_factor", 0.5f, context),
                ExtrasJson.getFloat(object, "min_incidence_angle", 0.0f, context),
                ExtrasJson.getBoolean(object, "render_penetration_bullet_hole", true, context),
                ExtrasJson.getBoolean(object, "render_deflection_bullet_hole", true, context),
                ExtrasJson.getBoolean(object, "render_normal_bullet_hole", true, context),
                object
        );
    }
}
