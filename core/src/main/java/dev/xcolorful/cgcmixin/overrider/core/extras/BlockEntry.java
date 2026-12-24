package dev.xcolorful.cgcmixin.overrider.core.extras;

import com.google.gson.JsonObject;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import org.jetbrains.annotations.Nullable;

/**
 * 对应扩展数据 {@code block_table.table} 中的单个方块条目。
 */
@NeedHumanReview
@PureAiGenerated
public record BlockEntry(
        @Nullable String key,
        int resistance,
        boolean destroyable,
        boolean showParticle,
        boolean accumulateDamage,
        boolean deflectable,
        boolean bypassGlobalDestroyLimit
) {

    @NeedHumanReview
    @PureAiGenerated
    public static BlockEntry parse(JsonObject raw, String context) {
        return new BlockEntry(
                ExtrasJson.getString(raw, "key", context),
                ExtrasJson.getInt(raw, "resistance", 0, context),
                ExtrasJson.getBoolean(raw, "destroyable", false, context),
                ExtrasJson.getBoolean(raw, "show_particle", false, context),
                ExtrasJson.getBoolean(raw, "accumulate_damage", false, context),
                ExtrasJson.getBoolean(raw, "deflectable", false, context),
                ExtrasJson.getBoolean(raw, "bypass_global_destroy_limit", false, context)
        );
    }
}
