package dev.xcolorful.cgcmixin.overrider.core.skill;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.CustomGun;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

import java.io.Reader;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 读取各数据包命名空间根目录的 {@code gunpack_skills.json}（枪械 ID -> 技能名列表），
 * 供技能 {@code Name} 匹配使用（对应上游 {@code PackSkillsManager}）。
 */
@NeedHumanReview
@PureAiGenerated
public final class PackSkillsManager extends SimplePreparableReloadListener<Map<String, Map<ResourceLocation, List<String>>>> {

    private static final PackSkillsManager INSTANCE = new PackSkillsManager();
    private static final String FILE_NAME = "gunpack_skills.json";

    @NeedHumanReview
    @PureAiGenerated
    public static PackSkillsManager get() {
        return INSTANCE;
    }
    private static final Map<String, Map<ResourceLocation, List<String>>> DATA_MAP = new LinkedHashMap<>();

    @Override
    @NeedHumanReview
    @PureAiGenerated
    protected Map<String, Map<ResourceLocation, List<String>>> prepare(ResourceManager resourceManager, ProfilerFiller profiler) {
        Map<String, Map<ResourceLocation, List<String>>> output = new LinkedHashMap<>();
        for (String namespace : resourceManager.getNamespaces()) {
            var location = new ResourceLocation(namespace, FILE_NAME);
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
                    Map<ResourceLocation, List<String>> parsed = new LinkedHashMap<>();
                    JsonObject object = root.getAsJsonObject();
                    for (Map.Entry<String, JsonElement> entry : object.entrySet()) {
                        var gunLocation = ResourceLocation.tryParse(entry.getKey());
                        if (gunLocation == null || !entry.getValue().isJsonArray()) {
                            continue;
                        }
                        List<String> skills = new ArrayList<>();
                        for (JsonElement element : entry.getValue().getAsJsonArray()) {
                            if (element.isJsonPrimitive()) {
                                skills.add(element.getAsString());
                            }
                        }
                        parsed.put(gunLocation, skills);
                    }
                    output.put(namespace, parsed);
                }
            } catch (Exception exception) {
                CustomGun.LOGGER.error("[cgcmoverrider] Failed to load '{}' in namespace '{}'", FILE_NAME, namespace, exception);
            }
        }
        return output;
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    protected void apply(Map<String, Map<ResourceLocation, List<String>>> prepared,
                         ResourceManager resourceManager, ProfilerFiller profiler) {
        DATA_MAP.clear();
        DATA_MAP.putAll(prepared);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static List<String> getSkills(ResourceLocation gunLocation) {
        if (gunLocation == null) {
            return List.of();
        }
        Set<String> result = new LinkedHashSet<>();
        for (Map<ResourceLocation, List<String>> namespaceMap : DATA_MAP.values()) {
            List<String> skills = namespaceMap.get(gunLocation);
            if (skills != null) {
                result.addAll(skills);
            }
        }
        return new ArrayList<>(result);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static ResourceLocation listenerLocation() {
        return new ResourceLocation("cgcmoverrider", "pack_skills");
    }
}
