package dev.xcolorful.cgcmixin.overrider.core.extras;

import com.google.gson.JsonObject;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.CustomGun;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * 对应扩展数据 {@code under_barrel}。
 */
@NeedHumanReview
@PureAiGenerated
public record UnderBarrel(
        @Nullable ResourceLocation gunLocation,
        @Nullable String gunDisplayNamespace,
        String gunDisplayPrefix,
        boolean ignoreSilencer,
        float animationLockTime
) {

    @NeedHumanReview
    @PureAiGenerated
    public static UnderBarrel parse(JsonObject raw, String context) {
        return new UnderBarrel(
                ExtrasJson.getResourceLocation(raw, "gun", context),
                ExtrasJson.getString(raw, "gun_display_namespace", context),
                ExtrasJson.getStringOrDefault(raw, "gun_display_prefix", "sub_", context),
                ExtrasJson.getBoolean(raw, "ignore_silencer", true, context),
                ExtrasJson.getFloat(raw, "animation_lock_time", 0.0f, context)
        );
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable ResourceLocation getDisplayLocation(@Nullable ResourceLocation original) {
        if (original == null) {
            return null;
        }
        String namespace = this.gunDisplayNamespace != null ? this.gunDisplayNamespace : original.getNamespace();
        return CustomGun.getMcRegistry().createResourceLocation(namespace + ":" + this.gunDisplayPrefix + original.getPath());
    }
}
