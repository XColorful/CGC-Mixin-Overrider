package dev.xcolorful.cgcmixin.overrider.core.extras;

import com.google.gson.JsonObject;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * CGC 枪械数据（{@code GunData}）的 {@code extras} 扩展数据。
 * <p>
 * 原始 {@code extras} JSON 完整保留在 {@link #rawJson()} 中，供 CGC 资源同步通过
 * {@code writeCustomValue} 原样回传；错误字段记录警告并使用默认值，不影响其他字段和枪包加载。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"CGC 适配版：由 ResourcePojo Mixin 在解析 GunData 的 extras 字段时构建，字段语义对应 TaCZ Arcana GunExtraHolder"})
public record GunExtraHolder(
        SwitchAmmoCondition switchAmmoCondition,
        @Nullable List<GunExtraAmmo> ammoTypes,
        @Nullable UnderBarrel underBarrel,
        boolean applyBuiltinAttachmentsModifiers,
        int durability,
        float damageProbability,
        boolean showVanillaDamageBar,
        boolean removeOnDamaged,
        int removeDelay,
        @Nullable Boolean showOverheatBar,
        boolean showHud,
        boolean disableScrollOnAim,
        boolean onlyBoltOnRelease,
        @Nullable Boolean blockAimWhileReloading,
        @Nullable Shield shield,
        @Nullable AimShake aimShake,
        float jumpSpreadModifier,
        @Nullable List<String> jammingEntities,
        JsonObject rawJson
) {

    @NeedHumanReview
    @PureAiGenerated
    public static GunExtraHolder parse(@Nullable JsonObject raw, String context) {
        JsonObject object = raw == null ? new JsonObject() : raw;
        List<GunExtraAmmo> ammoTypes = ExtrasJson.getObjectListOrNull(object, "ammo_types", context,
                element -> GunExtraAmmo.parse(element, context + ".ammo_types"));
        JsonObject underBarrelObject = ExtrasJson.getObject(object, "under_barrel", context);
        JsonObject shieldObject = ExtrasJson.getObject(object, "shield", context);
        JsonObject aimShakeObject = ExtrasJson.getObject(object, "aim_shake", context);
        return new GunExtraHolder(
                ExtrasJson.getEnum(object, "switch_ammo_condition", SwitchAmmoCondition.NONE,
                        SwitchAmmoCondition::fromString, context),
                ammoTypes,
                underBarrelObject == null ? null : UnderBarrel.parse(underBarrelObject, context + ".under_barrel"),
                ExtrasJson.getBoolean(object, "apply_builtin_attachments_modifiers", false, context),
                ExtrasJson.getInt(object, "durability", 0, context),
                ExtrasJson.getFloat(object, "damage_probability", 1.0f, context),
                ExtrasJson.getBoolean(object, "show_vanilla_damage_bar", false, context),
                ExtrasJson.getBoolean(object, "remove_on_damaged", false, context),
                ExtrasJson.getInt(object, "remove_delay", 0, context),
                ExtrasJson.getNullableBoolean(object, "show_overheat_bar", context),
                ExtrasJson.getBoolean(object, "show_hud", true, context),
                ExtrasJson.getBoolean(object, "disable_scroll_on_aim", false, context),
                ExtrasJson.getBoolean(object, "only_bolt_on_release", false, context),
                ExtrasJson.getNullableBoolean(object, "block_aim_while_reloading", context),
                shieldObject == null ? null : Shield.parse(shieldObject, context + ".shield"),
                aimShakeObject == null ? null : AimShake.parse(aimShakeObject, context + ".aim_shake"),
                ExtrasJson.getFloat(object, "jump_spread_modifier", 1.0f, context),
                ExtrasJson.getStringListOrNull(object, "jamming_entities", context),
                object
        );
    }
}
