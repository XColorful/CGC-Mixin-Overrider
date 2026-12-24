package dev.xcolorful.cgcmixin.overrider.client.render.surface;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.stream.JsonReader;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.xcolorful.cgcmixin.overrider.CgcmOverrider;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.api.resource.ClientResourceApi;
import dev.xcolorful.customgun.client.resource.instance.assets.GunDisplayInstance;
import dev.xcolorful.customgun.client.resource.instance.data.ClientAttachmentIndexInstance;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * F21 屏幕画面资源加载：扫描 {@code expansions/surfaces} 与 {@code surfaces} 下的 JSON，
 * 读取本地覆盖配置，并从显示 JSON 解析模型面绑定 {@code faces}。
 * <p>
 * 与上游差异：配置目录由平台层通过 {@link #setConfigDirectory(Path)} 注入（避免 core 引用 Forge），
 * 本地覆盖文件为 {@code cgcmoverrider-surfaces.json} 并兼容 {@code arcana-surfaces.json}。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F21 屏幕画面系统：资源包/本地覆盖加载、显示 JSON 面绑定解析"})
public final class SurfaceResources {

    private static final Gson GSON = new Gson();
    private static Path configDirectory = Paths.get("config");
    private static Map<String, JsonElement> resources = Map.of();

    private SurfaceResources() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setConfigDirectory(Path directory) {
        if (directory != null) {
            configDirectory = directory;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void clear() {
        resources = Map.of();
        ModelTargets.clear();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void reload() {
        if (!RenderSystem.isOnRenderThreadOrInit()) {
            Minecraft.getInstance().execute(SurfaceResources::reload);
            return;
        }
        clear();
        ResourceManager manager = Minecraft.getInstance().getResourceManager();
        Map<String, JsonElement> loaded = new TreeMap<>();
        for (String root : List.of("expansions/surfaces", "surfaces")) {
            Map<ResourceLocation, Resource> found = manager.listResources(root,
                    location -> location.getPath().endsWith(".json"));
            for (Map.Entry<ResourceLocation, Resource> entry : found.entrySet()) {
                var file = entry.getKey();
                String path = file.getPath();
                String relative = path.substring(root.length() + 1, path.length() - ".json".length());
                String id = file.getNamespace() + ":" + relative;
                JsonElement json = readResource(entry.getValue(), file);
                if (json != null) {
                    loaded.put(id, json);
                }
            }
        }
        resources = Map.copyOf(loaded);

        SurfaceConfig combined = new SurfaceConfig();
        for (Map.Entry<String, JsonElement> entry : resources.entrySet()) {
            String source = "asset " + entry.getKey();
            addDefinition(combined, entry.getKey(), entry.getValue(), source);
        }
        loadLocalOverrides(combined);
        loadFaces(manager);
        SurfaceEngine.install(combined);
        CgcmOverrider.LOGGER.info(
                "[cgcmoverrider-debug] surface reload feeds={} sources={} shaderpack={}",
                combined.feeds.size(), resources.size(), SurfaceBackend.shaderPackActive());
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void loadLocalOverrides(SurfaceConfig combined) {
        Path local = configDirectory.resolve("cgcmoverrider-surfaces.json");
        if (!Files.exists(local)) {
            local = configDirectory.resolve("arcana-surfaces.json");
        }
        if (!Files.exists(local)) {
            return;
        }
        try (Reader reader = Files.newBufferedReader(local, StandardCharsets.UTF_8)) {
            JsonReader json = new JsonReader(reader);
            json.setLenient(true);
            JsonObject overrides = GSON.fromJson(json, JsonObject.class);
            if (overrides == null || !overrides.has("feeds") || !overrides.get("feeds").isJsonObject()) {
                throw new IllegalArgumentException("feeds must be an object");
            }
            for (Map.Entry<String, JsonElement> entry : overrides.getAsJsonObject("feeds").entrySet()) {
                addDefinition(combined, entry.getKey(), entry.getValue(), local + "#feeds/" + entry.getKey());
            }
        } catch (IOException | JsonParseException | IllegalArgumentException exception) {
            CgcmOverrider.LOGGER.error("[cgcmoverrider-debug] surface: failed to load local overrides {}",
                    local, exception);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void addDefinition(SurfaceConfig target, String id, JsonElement json, String source) {
        try {
            SurfaceConfig.Feed definition = GSON.fromJson(json, SurfaceConfig.Feed.class);
            SurfaceConfig.validateFeed(id, definition);
            target.feeds.put(id, definition);
        } catch (JsonParseException | IllegalArgumentException exception) {
            CgcmOverrider.LOGGER.error("[cgcmoverrider-debug] surface: failed to load definition {}",
                    source, exception);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void loadFaces(ResourceManager manager) {
        Map<ResourceLocation, List<SurfaceConfig.Face>> guns = new HashMap<>();
        for (Map.Entry<ResourceLocation, GunDisplayInstance> entry : ClientResourceApi.getAllGunDisplayInstance()) {
            List<SurfaceConfig.Face> faces = readFaces(manager, "guns", entry.getKey());
            if (!faces.isEmpty()) {
                guns.put(entry.getKey(), faces);
            }
        }
        Map<ResourceLocation, List<SurfaceConfig.Face>> attachments = new HashMap<>();
        for (Map.Entry<ResourceLocation, ClientAttachmentIndexInstance> entry
                : ClientResourceApi.getAllClientAttachmentIndexInstance()) {
            var displayLocation = entry.getValue().getPojo().getDisplayIndexLocation();
            if (displayLocation == null || attachments.containsKey(displayLocation)) {
                continue;
            }
            List<SurfaceConfig.Face> faces = readFaces(manager, "attachments", displayLocation);
            if (!faces.isEmpty()) {
                attachments.put(displayLocation, faces);
            }
        }
        ModelTargets.setFaces(guns, attachments);
        ModelTargets.refresh();
        if (!guns.isEmpty() || !attachments.isEmpty()) {
            CgcmOverrider.LOGGER.info("[cgcmoverrider-debug] surface faces bound gunDisplays={} attachmentDisplays={} anyFaces={}",
                    guns.size(), attachments.size(), ModelTargets.anyFaces());
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static List<SurfaceConfig.Face> readFaces(ResourceManager manager, String folder,
                                                      ResourceLocation displayLocation) {
        JsonElement display = readJson(manager,
                new ResourceLocation(displayLocation.getNamespace(),
                        "cgc_display/" + folder + "/" + displayLocation.getPath() + ".json"));
        if (display == null) {
            display = readJson(manager,
                    new ResourceLocation(displayLocation.getNamespace(),
                            "display/" + folder + "/" + displayLocation.getPath() + ".json"));
        }
        if (display == null || !display.isJsonObject()) {
            return List.of();
        }
        JsonObject object = display.getAsJsonObject();
        if (!object.has("faces")) {
            return List.of();
        }
        try {
            SurfaceConfig.Face[] definitions = GSON.fromJson(object.get("faces"), SurfaceConfig.Face[].class);
            return SurfaceConfig.parseFaces(definitions);
        } catch (JsonParseException | IllegalArgumentException exception) {
            CgcmOverrider.LOGGER.warn("[cgcmoverrider-debug] surface: invalid faces in {} {}: {}",
                    folder, displayLocation, exception.getMessage());
            return List.of();
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static JsonElement readJson(ResourceManager manager, ResourceLocation file) {
        var resource = manager.getResource(file);
        if (resource.isEmpty()) {
            return null;
        }
        return readResource(resource.get(), file);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static JsonElement readResource(Resource resource, ResourceLocation file) {
        try (Reader reader = resource.openAsReader()) {
            JsonReader json = new JsonReader(reader);
            json.setLenient(true);
            return JsonParser.parseReader(json);
        } catch (IOException | RuntimeException exception) {
            CgcmOverrider.LOGGER.warn("[cgcmoverrider-debug] surface: unreadable resource {}: {}",
                    file, exception.getMessage());
            return null;
        }
    }
}
