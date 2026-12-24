package dev.xcolorful.cgcmixin.overrider.core.extras;

import com.google.gson.JsonObject;
import com.google.gson.stream.JsonReader;
import dev.xcolorful.cgcmixin.overrider.CgcmOverrider;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.resource.data.data.AttachmentData;
import dev.xcolorful.customgun.core.resource.data.data.gun._BulletData;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.io.StringReader;

/**
 * 对应扩展数据 {@code ammo_types} 中的单个弹药条目，也用于 {@code AMMO_DATA} 文件结构。
 * <p>
 * {@code reference} 指向外部弹药数据文件（{@code AMMO_DATA}）的解析与同步暂缓，
 * 当前只保留引用标识；内联字段已完整解析并随 {@code extras} 原样同步。
 */
@NeedHumanReview
@PureAiGenerated
public record GunExtraAmmo(
        @Nullable ResourceLocation reference,
        boolean inherit,
        boolean overrideGunBaseAmmo,
        boolean triggerBaseAmmoReloadEvent,
        @Nullable ResourceLocation ammoLocation,
        int ammoAmount,
        int @Nullable [] extendedMagAmmoAmount,
        @Nullable _BulletData bulletData,
        boolean hide,
        boolean autoModelControl,
        float changeModelDelay,
        @Nullable AttachmentData hiddenAttachment,
        JsonObject rawJson
) {

    @NeedHumanReview
    @PureAiGenerated
    public static GunExtraAmmo parse(JsonObject raw, String context) {
        JsonObject bulletObject = ExtrasJson.getObject(raw, "bullet", context);
        JsonObject hiddenAttachmentObject = ExtrasJson.getObject(raw, "hidden_attachment", context);
        return new GunExtraAmmo(
                ExtrasJson.getResourceLocation(raw, "reference", context),
                ExtrasJson.getBoolean(raw, "inherit", false, context),
                ExtrasJson.getBoolean(raw, "override_gun_base_ammo", false, context),
                ExtrasJson.getBoolean(raw, "trigger_base_ammo_reload_event", false, context),
                ExtrasJson.getResourceLocation(raw, "ammo", context),
                ExtrasJson.getInt(raw, "ammo_amount", 0, context),
                ExtrasJson.getIntArrayOrNull(raw, "extended_mag_ammo_amount", context),
                parseBulletData(bulletObject, context + ".bullet"),
                ExtrasJson.getBoolean(raw, "hide", false, context),
                ExtrasJson.getBoolean(raw, "auto_model_control", false, context),
                ExtrasJson.getFloat(raw, "change_model_delay", 0.0f, context),
                parseAttachmentData(hiddenAttachmentObject, context + ".hidden_attachment"),
                raw
        );
    }

    @NeedHumanReview
    @PureAiGenerated
    private static @Nullable _BulletData parseBulletData(@Nullable JsonObject raw, String context) {
        if (raw == null) {
            return null;
        }
        try (JsonReader reader = new JsonReader(new StringReader(raw.toString()))) {
            _BulletData bulletData = _BulletData.fromJson(reader);
            bulletData.validate();
            if (!bulletData.isValid()) {
                CgcmOverrider.LOGGER.warn("[cgcmoverrider] Invalid nested bullet data at '{}'", context);
                return null;
            }
            return bulletData;
        } catch (Exception e) {
            CgcmOverrider.LOGGER.warn("[cgcmoverrider] Failed to parse nested bullet data at '{}': {}", context, e.getMessage());
            return null;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static @Nullable AttachmentData parseAttachmentData(@Nullable JsonObject raw, String context) {
        if (raw == null) {
            return null;
        }
        try (JsonReader reader = new JsonReader(new StringReader(raw.toString()))) {
            AttachmentData attachmentData = AttachmentData.fromJson(reader);
            attachmentData.validate();
            if (!attachmentData.isValid()) {
                CgcmOverrider.LOGGER.warn("[cgcmoverrider] Invalid nested attachment data at '{}'", context);
                return null;
            }
            return attachmentData;
        } catch (Exception e) {
            CgcmOverrider.LOGGER.warn("[cgcmoverrider] Failed to parse nested attachment data at '{}': {}", context, e.getMessage());
            return null;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean isInherit() {
        return inherit;
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean isOverrideGunBaseAmmo() {
        return overrideGunBaseAmmo;
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean isTriggerBaseAmmoReloadEvent() {
        return triggerBaseAmmoReloadEvent;
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean isHide() {
        return hide || overrideGunBaseAmmo;
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean isAutoModelControl() {
        return autoModelControl;
    }

    @NeedHumanReview
    @PureAiGenerated
    public float getChangeModelDelay() {
        return changeModelDelay;
    }
}
