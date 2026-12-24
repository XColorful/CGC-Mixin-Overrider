package dev.xcolorful.cgcmixin.overrider.core.skill;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.CustomGun;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import org.jetbrains.annotations.Nullable;

import java.io.Reader;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 读取各数据包命名空间根目录的 {@code values.json}，作为表达式 {@code Val_} 变量的数据包值来源
 * （对应上游 {@code PackValuesManager}）。
 */
@NeedHumanReview
@PureAiGenerated
public final class PackValuesManager extends SimplePreparableReloadListener<Map<String, Map<String, Object>>> {

    private static final PackValuesManager INSTANCE = new PackValuesManager();
    private static final String FILE_NAME = "values.json";

    @NeedHumanReview
    @PureAiGenerated
    public static PackValuesManager get() {
        return INSTANCE;
    }
    private static final Map<String, Map<String, Object>> DATA_MAP = new LinkedHashMap<>();

    @Override
    @NeedHumanReview
    @PureAiGenerated
    protected Map<String, Map<String, Object>> prepare(ResourceManager resourceManager, ProfilerFiller profiler) {
        Map<String, Map<String, Object>> output = new LinkedHashMap<>();
        for (String namespace : resourceManager.getNamespaces()) {
            ResourceLocation location = new ResourceLocation(namespace, FILE_NAME);
            try {
                var optional = resourceManager.getResource(location);
                if (optional.isEmpty()) {
                    continue;
                }
                try (Reader reader = optional.get().openAsReader()) {
                    JsonElement root = JsonParser.parseReader(reader);
                    if (!root.isJsonObject()) {
                        continue;
                    }
                    Map<String, Object> parsed = new LinkedHashMap<>();
                    JsonObject object = root.getAsJsonObject();
                    for (Map.Entry<String, JsonElement> entry : object.entrySet()) {
                        parsed.put(entry.getKey(), toJava(entry.getValue()));
                    }
                    output.put(namespace, parsed);
                }
            } catch (Exception exception) {
                CustomGun.LOGGER.error("[cgcmoverrider] Failed to load '{}' in namespace '{}'", FILE_NAME, namespace, exception);
            }
        }
        return output;
    }

    private static @Nullable Object toJava(JsonElement element) {
        if (element == null || element.isJsonNull()) {
            return null;
        }
        if (element.isJsonPrimitive()) {
            var primitive = element.getAsJsonPrimitive();
            if (primitive.isBoolean()) {
                return primitive.getAsBoolean();
            }
            if (primitive.isNumber()) {
                return primitive.getAsDouble();
            }
            return primitive.getAsString();
        }
        return element.toString();
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    protected void apply(Map<String, Map<String, Object>> prepared, ResourceManager resourceManager, ProfilerFiller profiler) {
        DATA_MAP.clear();
        DATA_MAP.putAll(prepared);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable Object getValue(String key) {
        for (Map<String, Object> namespaceMap : DATA_MAP.values()) {
            if (namespaceMap.containsKey(key)) {
                return namespaceMap.get(key);
            }
        }
        return null;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static ResourceLocation listenerId() {
        return new ResourceLocation("cgcmoverrider", "pack_values");
    }
}
