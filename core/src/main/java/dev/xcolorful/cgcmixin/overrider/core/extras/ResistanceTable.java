package dev.xcolorful.cgcmixin.overrider.core.extras;

import com.google.gson.JsonObject;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * 对应扩展数据 {@code block_table}。
 * <p>
 * {@code reference} 指向外部抗性表文件（{@code RESISTANCE_TABLE_DATA}）的解析与同步暂缓，
 * 当前只保留引用标识；内联 {@code table} 条目已完整解析并随 {@code extras} 原样同步。
 */
@NeedHumanReview
@PureAiGenerated
public record ResistanceTable(
        @Nullable ResourceLocation reference,
        List<BlockEntry> entries,
        JsonObject rawJson
) {

    @NeedHumanReview
    @PureAiGenerated
    public static ResistanceTable parse(@Nullable JsonObject raw, String context) {
        JsonObject object = raw == null ? new JsonObject() : raw;
        String elementContext = context + ".table";
        List<BlockEntry> entries = ExtrasJson.getObjectListOrNull(object, "table", context,
                element -> BlockEntry.parse(element, elementContext));
        return new ResistanceTable(
                ExtrasJson.getResourceLocation(object, "reference", context),
                entries == null ? List.of() : entries,
                object
        );
    }
}
