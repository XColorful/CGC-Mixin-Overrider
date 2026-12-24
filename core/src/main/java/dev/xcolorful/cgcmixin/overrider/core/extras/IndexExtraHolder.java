package dev.xcolorful.cgcmixin.overrider.core.extras;

import com.google.gson.JsonObject;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * 枪械 / 配件 / 弹药索引的自定义元数据（对应 Arcana 索引 POJO 扩展字段）。
 * <p>
 * {@code hidden} 已由 CGC 原版索引解析（{@code hide_in_game} 及旧键 {@code hidden}）读入
 * {@code _DataIndex#getHideInGame()}，这里不再重复存储，统一由 {@link Extras#isHidden} 读取。
 * 其余字段的原始键值保留在 {@link #rawJson()} 中，供 CGC 资源同步原样回传。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"CGC 适配版：统一承载 GunIndex / AttachmentIndex / AmmoIndex 的扩展元数据解析，玩法消费归属 F02 / F27"})
public record IndexExtraHolder(
        boolean misc,
        boolean preview,
        float previewScale,
        float previewOffsetX,
        float previewOffsetY,
        float previewOffsetZ,
        @Nullable String previewTitle,
        @Nullable String previewDetail,
        List<String> tooltipHideFlags,
        JsonObject rawJson
) {

    @NeedHumanReview
    @PureAiGenerated
    public static IndexExtraHolder parse(JsonObject raw, float defaultPreviewScale, String context) {
        return new IndexExtraHolder(
                ExtrasJson.getBoolean(raw, "misc", false, context),
                ExtrasJson.getBoolean(raw, "preview", false, context),
                ExtrasJson.getFloat(raw, "preview_scale", defaultPreviewScale, context),
                ExtrasJson.getFloat(raw, "preview_offset_x", 0.0f, context),
                ExtrasJson.getFloat(raw, "preview_offset_y", 0.0f, context),
                ExtrasJson.getFloat(raw, "preview_offset_z", 0.0f, context),
                ExtrasJson.getString(raw, "preview_title", context),
                ExtrasJson.getString(raw, "preview_detail", context),
                ExtrasJson.getStringList(raw, "tooltip_hide_flags", context),
                raw
        );
    }
}
