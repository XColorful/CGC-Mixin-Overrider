package dev.xcolorful.cgcmixin.overrider.core.extras;

import com.google.gson.JsonObject;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * CGC 配件数据（{@code AttachmentData}）的 {@code extras} 扩展数据。
 * <p>
 * 原始 {@code extras} JSON 完整保留在 {@link #rawJson()} 中，供 CGC 资源同步通过
 * {@code writeCustomValue} 原样回传；错误字段记录警告并使用默认值。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"CGC 适配版：由 ResourcePojo Mixin 在解析 AttachmentData 的 extras 字段时构建，字段语义对应 TaCZ Arcana AttachmentExtraHolder"})
public record AttachmentExtraHolder(
        @Nullable Boolean advancedRendering,
        Flashlight flashlight,
        boolean thermalImaging,
        boolean monochrome,
        boolean nightVision,
        @Nullable UnderBarrel underBarrel,
        SwitchAmmoCondition switchAmmoCondition,
        @Nullable List<GunExtraAmmo> ammoTypes,
        JsonObject rawJson
) {

    @NeedHumanReview
    @PureAiGenerated
    public static AttachmentExtraHolder parse(@Nullable JsonObject raw, String context) {
        JsonObject object = raw == null ? new JsonObject() : raw;
        List<GunExtraAmmo> ammoTypes = ExtrasJson.getObjectListOrNull(object, "ammo_types", context,
                element -> GunExtraAmmo.parse(element, context + ".ammo_types"));
        JsonObject underBarrelObject = ExtrasJson.getObject(object, "under_barrel", context);
        JsonObject flashlightObject = ExtrasJson.getObject(object, "flashlight", context);
        return new AttachmentExtraHolder(
                ExtrasJson.getNullableBoolean(object, "advanced_rendering", context),
                Flashlight.parse(flashlightObject, context + ".flashlight"),
                ExtrasJson.getBoolean(object, "thermal_imaging", false, context),
                ExtrasJson.getBoolean(object, "monochrome", false, context),
                ExtrasJson.getBoolean(object, "night_vision", false, context),
                underBarrelObject == null ? null : UnderBarrel.parse(underBarrelObject, context + ".under_barrel"),
                ExtrasJson.getEnum(object, "switch_ammo_condition", SwitchAmmoCondition.NONE,
                        SwitchAmmoCondition::fromString, context),
                ammoTypes,
                object
        );
    }
}
