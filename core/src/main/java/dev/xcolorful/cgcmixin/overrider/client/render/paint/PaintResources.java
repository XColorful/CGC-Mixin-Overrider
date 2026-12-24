package dev.xcolorful.cgcmixin.overrider.client.render.paint;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.stream.JsonReader;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.xcolorful.cgcmixin.overrider.CgcmOverrider;
import dev.xcolorful.cgcmixin.overrider.client.paint.PaintConfig;
import dev.xcolorful.cgcmixin.overrider.client.paint.PaintCompositor;
import dev.xcolorful.cgcmixin.overrider.client.paint.PaintPbr;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.metadata.IndexMetadata;
import dev.xcolorful.customgun.client.api.resource.ClientResourceApi;
import dev.xcolorful.customgun.client.resource.assets.display.AttachmentDisplay;
import dev.xcolorful.customgun.client.resource.assets.display.GunDisplay;
import dev.xcolorful.customgun.client.resource.assets.display._LodDisplay;
import dev.xcolorful.customgun.client.resource.instance.data.ClientAttachmentIndexInstance;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;

import java.io.DataInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

/**
 * F20 涂装资源配置与资源代际（对应上游 {@code PaintResources}）。
 * <p>
 * 与上游差异：CGC 的枪械显示配置来自 {@link ClientResourceApi#getAllGunDisplay()}，
 * 配件显示配置来自 {@link ClientResourceApi#getAllClientAttachmentIndexInstance()} 的
 * {@link ClientAttachmentIndexInstance#getAttachmentDisplay()}；显示与默认涂装定义直接读取
 * {@code cgc_display/<folder>/<path>.json}（兼容旧 {@code display/} 目录）及
 * {@code paint_defaults/<folder>/<path>.json}，避免修改 F01 的 Pojo 解析链。
 * CGC 没有上游的配件变体/槽位适配器索引，相关绘制表面只覆盖基础配件与 LOD。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F20 涂装系统：CGC 显示/配件资源适配与涂装表面/配方编译"})
public final class PaintResources {

    private static long epoch;
    private static Map<ResourceLocation, Gun> guns = Map.of();
    private static Map<ResourceLocation, Recipe> recipes = Map.of();
    private static Map<ResourceLocation, Attachment> attachments = Map.of();
    private static PaintInputs inputs;

    private PaintResources() {
    }

    @NeedHumanReview
    @PureAiGenerated
    record Base(PaintInputs.Slot<PaintPbr.Image> image, PaintConfig.Pbr pbr) {
    }

    @NeedHumanReview
    @PureAiGenerated
    static final class Surface {
        private final ResourceLocation original;
        private final ResourceLocation mask;
        private final int width;
        private final int height;
        private final PaintConfig.Pbr pbr;
        private final Map<String, Base> bases;
        private final PaintInputs owner;
        private final PaintInputs.Slot<PaintPbr.Image> image;
        private final PaintInputs.Slot<PaintCompositor.Template> template;
        private CompletableFuture<Void> preparation;
        boolean prepared;
        volatile boolean valid;

        Surface(ResourceLocation original, ResourceLocation mask, int width, int height,
                PaintConfig.Pbr pbr, Map<String, Base> bases, PaintInputs owner) {
            this.original = original;
            this.mask = mask;
            this.width = width;
            this.height = height;
            this.pbr = pbr;
            this.bases = bases;
            this.owner = owner;
            this.image = owner.image(original, width, height);
            this.template = owner.template(mask, width, height);
            owner.surfaces.add(this);
        }

        @NeedHumanReview
        @PureAiGenerated
        ResourceLocation original() {
            return original;
        }

        @NeedHumanReview
        @PureAiGenerated
        ResourceLocation mask() {
            return mask;
        }

        @NeedHumanReview
        @PureAiGenerated
        int width() {
            return width;
        }

        @NeedHumanReview
        @PureAiGenerated
        int height() {
            return height;
        }

        @NeedHumanReview
        @PureAiGenerated
        PaintConfig.Pbr pbr() {
            return pbr;
        }

        @NeedHumanReview
        @PureAiGenerated
        Base base(String name) {
            return name == null ? null : bases.get(name);
        }

        @NeedHumanReview
        @PureAiGenerated
        PaintInputs.Slot<PaintPbr.Image> image() {
            return image;
        }

        @NeedHumanReview
        @PureAiGenerated
        PaintInputs.Slot<PaintCompositor.Template> template() {
            return template;
        }

        @NeedHumanReview
        @PureAiGenerated
        PaintInputs owner() {
            return owner;
        }

        @NeedHumanReview
        @PureAiGenerated
        void poll() {
            if (preparation != null && preparation.isDone()) {
                preparation.join();
                preparation = null;
                prepared = true;
            }
        }

        @NeedHumanReview
        @PureAiGenerated
        boolean ready() {
            poll();
            if (!prepared && preparation == null) {
                preparation = CompletableFuture.runAsync(() -> owner.prepare(this), PaintTexture.COMPOSITOR);
            }
            return prepared && valid;
        }

        @NeedHumanReview
        @PureAiGenerated
        boolean hasRegion(int region) {
            return template.counts != null && template.counts[region] > 0;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    record Gun(ResourceLocation displayLocation, PaintConfig.Surface config, ResourceLocation model,
               ResourceLocation lodModel, Surface near, Surface far) {
    }

    @NeedHumanReview
    @PureAiGenerated
    static final class Recipe {
        private final ResourceLocation displayLocation;
        volatile PaintConfig.Recipe config;
        private final PaintInputs owner;
        private final PaintInputs.Slot<PaintCompositor.Pattern>[] patterns;
        private CompletableFuture<Void> preparation;
        boolean prepared;

        Recipe(ResourceLocation displayLocation, PaintConfig.Recipe config, PaintInputs owner,
               PaintInputs.Slot<PaintCompositor.Pattern>[] patterns) {
            this.displayLocation = displayLocation;
            this.config = config;
            this.owner = owner;
            this.patterns = patterns;
            owner.recipes.add(this);
        }

        @NeedHumanReview
        @PureAiGenerated
        ResourceLocation displayLocation() {
            return displayLocation;
        }

        @NeedHumanReview
        @PureAiGenerated
        PaintConfig.Recipe config() {
            return config;
        }

        @NeedHumanReview
        @PureAiGenerated
        PaintInputs.Slot<PaintCompositor.Pattern>[] patterns() {
            return patterns;
        }

        @NeedHumanReview
        @PureAiGenerated
        void poll() {
            if (preparation != null && preparation.isDone()) {
                preparation.join();
                preparation = null;
                prepared = true;
            }
        }

        @NeedHumanReview
        @PureAiGenerated
        boolean ready() {
            poll();
            if (!prepared && preparation == null) {
                preparation = CompletableFuture.runAsync(() -> owner.prepare(this), PaintTexture.COMPOSITOR);
            }
            return prepared && !config.empty();
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    static boolean ready(Surface surface, Recipe recipe) {
        return surface.owner().ready(surface, recipe);
    }

    @NeedHumanReview
    @PureAiGenerated
    static void endFrame() {
        if (inputs != null) {
            inputs.endFrame();
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    record Attachment(String kind, ResourceLocation displayLocation, PaintConfig.Surface config,
                      ResourceLocation model, ResourceLocation lodModel, Surface near, Surface far) {
    }

    @NeedHumanReview
    @PureAiGenerated
    static long epoch() {
        return epoch;
    }

    @NeedHumanReview
    @PureAiGenerated
    static Gun gun(ResourceLocation displayLocation) {
        return guns.get(displayLocation);
    }

    @NeedHumanReview
    @PureAiGenerated
    static Recipe recipe(ResourceLocation attachmentLocation) {
        return recipes.get(attachmentLocation);
    }

    @NeedHumanReview
    @PureAiGenerated
    static Attachment attachment(ResourceLocation attachmentLocation) {
        return attachments.get(attachmentLocation);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void clear() {
        if (!RenderSystem.isOnRenderThreadOrInit()) {
            Minecraft.getInstance().execute(PaintResources::clear);
            return;
        }
        if (inputs != null) {
            inputs.retire();
            inputs = null;
        }
        PaintPreviewCache.clear();
        PaintTextureCache.clear();
        PaintMaterialKeys.clear();
        PaintResolver.clear();
        guns = Map.of();
        recipes = Map.of();
        attachments = Map.of();
        epoch++;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void reload() {
        if (!RenderSystem.isOnRenderThreadOrInit()) {
            Minecraft.getInstance().execute(PaintResources::reload);
            return;
        }
        // 资源重载换代：释放上一代生成贴图与性能缓存并递增 epoch，避免旧表面/贴图在重载后复用。
        clear();
        ResourceManager manager = Minecraft.getInstance().getResourceManager();
        inputs = new PaintInputs(manager);
        Map<ResourceLocation, Dimensions> images = new HashMap<>();
        Set<ResourceLocation> failed = new HashSet<>();
        Map<ResourceLocation, Gun> nextGuns = new HashMap<>();
        Map<ResourceLocation, Recipe> nextRecipes = new HashMap<>();
        Map<ResourceLocation, Attachment> nextAttachments = new HashMap<>();
        Map<ResourceLocation, DisplayPaint> attachmentPaintCache = new HashMap<>();

        for (var entry : ClientResourceApi.getAllGunDisplay()) {
            var displayLocation = entry.getKey();
            GunDisplay display = entry.getValue();
            JsonElement paint = displayPaint(manager, "guns", displayLocation);
            PaintConfig.Surface config = PaintConfig.compileSurface(paint, displayLocation, PaintResources::diagnostic);
            if (config == null) {
                continue;
            }
            Surface near = surface(displayLocation, display.getTextureLocation(), config, false, manager, images, failed);
            _LodDisplay lod = display.getLodDisplay();
            boolean shared = lod == null || (Objects.equals(lod.getModelLocation(), display.getModelLocation())
                    && Objects.equals(lod.getTextureLocation(), display.getTextureLocation()));
            Surface far = shared ? near : config.lodMask() == null ? null
                    : surface(displayLocation, lod.getTextureLocation(), config, true, manager, images, failed);
            if (!shared && config.lodMask() == null) {
                diagnostic(displayLocation + ": independent gun LOD has no paint.lod_mask; retaining LOD original");
            }
            nextGuns.put(displayLocation, new Gun(displayLocation, config, display.getModelLocation(),
                    lod == null ? null : lod.getModelLocation(), near, far));
        }

        for (var entry : ClientResourceApi.getAllClientAttachmentIndexInstance()) {
            var attachmentLocation = entry.getKey();
            ClientAttachmentIndexInstance instance = entry.getValue();
            AttachmentDisplay display = instance.getAttachmentDisplay();
            var displayLocation = instance.getPojo().getDisplayIndexLocation();
            if (display == null || displayLocation == null) {
                continue;
            }
            DisplayPaint paint = attachmentPaintCache.computeIfAbsent(displayLocation,
                    id -> compileAttachmentPaint(manager, id));
            if (paint.surface() != null) {
                Surface near = surface(displayLocation, display.getTextureLocation(), paint.surface(), false,
                        manager, images, failed);
                _LodDisplay lod = display.getLodDisplay();
                boolean shared = lod == null || (Objects.equals(lod.getModelLocation(), display.getModelLocation())
                        && Objects.equals(lod.getTextureLocation(), display.getTextureLocation()));
                Surface far = shared ? near : paint.surface().lodMask() == null ? null
                        : surface(displayLocation, lod.getTextureLocation(), paint.surface(), true,
                                manager, images, failed);
                if (!shared && paint.surface().lodMask() == null) {
                    diagnostic("attachment " + displayLocation
                            + ": independent attachment LOD has no paint.lod_mask; retaining original");
                }
                nextAttachments.put(attachmentLocation, new Attachment("attachment", displayLocation,
                        paint.surface(), display.getModelLocation(),
                        lod == null ? null : lod.getModelLocation(), near, far));
            }
            if (paint.recipe() != null
                    && IndexMetadata.isModuleCategory(instance.getPojo().getAttachmentCategory())) {
                Recipe compiled = compileRecipe(attachmentLocation, displayLocation, paint.recipe(), manager, images, failed);
                if (compiled != null) {
                    nextRecipes.put(attachmentLocation, compiled);
                }
            }
        }

        guns = Map.copyOf(nextGuns);
        recipes = Map.copyOf(nextRecipes);
        attachments = Collections.unmodifiableMap(nextAttachments);
        CgcmOverrider.LOGGER.info(
                "[cgcmoverrider-debug] paint reload epoch={} gunDisplays={} moduleRecipes={} attachmentSurfaces={}",
                epoch, guns.size(), recipes.size(), attachments.size());
    }

    @NeedHumanReview
    @PureAiGenerated
    private static Recipe compileRecipe(ResourceLocation attachmentLocation, ResourceLocation displayLocation,
                                        PaintConfig.Recipe config, ResourceManager manager,
                                        Map<ResourceLocation, Dimensions> images, Set<ResourceLocation> failed) {
        PaintConfig.Channel[] channels = new PaintConfig.Channel[3];
        @SuppressWarnings("unchecked")
        PaintInputs.Slot<PaintCompositor.Pattern>[] patterns =
                new PaintInputs.Slot[3];
        for (int i = 0; i < 3; i++) {
            PaintConfig.Channel channel = config.channel(i);
            if (channel == null) {
                continue;
            }
            channels[i] = channel;
            if (channel.texture() != null) {
                Dimensions size = dimensions(channel.texture(), manager, images, failed);
                if (size != null) {
                    patterns[i] = inputs.pattern(channel.texture(), size.width(), size.height());
                } else {
                    channels[i] = null;
                }
            }
            if (channels[i] != null && channel.pbr() != null) {
                PaintConfig.Pbr pbr = new PaintConfig.Pbr(
                        patternMap(channel.pbr().normal(), manager, images, failed),
                        patternMap(channel.pbr().specular(), manager, images, failed));
                channels[i] = new PaintConfig.Channel(channel.baseRgb(), channel.h(), channel.s(), channel.v(),
                        channel.mix(), channel.texture(), channel.scale(),
                        pbr.normal() == null && pbr.specular() == null ? null : pbr);
            }
        }
        PaintConfig.Recipe valid = new PaintConfig.Recipe(channels[0], channels[1], channels[2],
                config.switchPbr(), config.base());
        return valid.empty() ? null : new Recipe(displayLocation, valid, inputs, patterns);
    }

    @NeedHumanReview
    @PureAiGenerated
    private record DisplayPaint(PaintConfig.Surface surface, PaintConfig.Recipe recipe) {
    }

    @NeedHumanReview
    @PureAiGenerated
    private static DisplayPaint compileAttachmentPaint(ResourceManager manager, ResourceLocation displayLocation) {
        JsonElement paint = displayPaint(manager, "attachments", displayLocation);
        PaintConfig.Surface surface = null;
        PaintConfig.Recipe recipe = null;
        if (paint != null && paint.isJsonObject()) {
            JsonObject object = paint.getAsJsonObject();
            if (object.has("channels") || object.has("base")) {
                recipe = PaintConfig.compileRecipe(object, displayLocation, PaintResources::diagnostic);
            }
            if (object.has("mask")) {
                surface = PaintConfig.compileSurface(object, displayLocation, PaintResources::diagnostic);
            }
        } else if (paint != null && !paint.isJsonNull()) {
            recipe = PaintConfig.compileRecipe(paint, displayLocation, PaintResources::diagnostic);
        }
        return new DisplayPaint(surface, recipe);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static JsonElement displayPaint(ResourceManager manager, String folder, ResourceLocation displayLocation) {
        JsonElement display = readJson(manager,
                new ResourceLocation(displayLocation.getNamespace(), "cgc_display/" + folder + "/" + displayLocation.getPath() + ".json"));
        if (display == null) {
            display = readJson(manager,
                    new ResourceLocation(displayLocation.getNamespace(), "display/" + folder + "/" + displayLocation.getPath() + ".json"));
        }
        if (display != null && display.isJsonObject() && display.getAsJsonObject().has("paint")) {
            return display.getAsJsonObject().get("paint");
        }
        return readJson(manager,
                new ResourceLocation(displayLocation.getNamespace(), "paint_defaults/" + folder + "/" + displayLocation.getPath() + ".json"));
    }

    @NeedHumanReview
    @PureAiGenerated
    private static JsonElement readJson(ResourceManager manager, ResourceLocation file) {
        var resource = manager.getResource(file);
        if (resource.isEmpty()) {
            return null;
        }
        try (var reader = resource.get().openAsReader()) {
            JsonReader json = new JsonReader(reader);
            json.setLenient(true);
            return JsonParser.parseReader(json);
        } catch (IOException | RuntimeException ex) {
            diagnostic(file + ": unreadable paint definition: " + ex.getMessage());
            return null;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static Surface surface(ResourceLocation displayLocation, ResourceLocation original,
                                   PaintConfig.Surface config, boolean lod, ResourceManager manager,
                                   Map<ResourceLocation, Dimensions> images, Set<ResourceLocation> failed) {
        var mask = lod ? config.lodMask() : config.mask();
        Dimensions base = dimensions(original, manager, images, failed);
        Dimensions template = dimensions(mask, manager, images, failed);
        if (base == null || template == null) {
            return null;
        }
        if (base.width() != template.width() || base.height() != template.height()) {
            diagnostic(displayLocation + ": mask " + mask + " dimensions differ from " + original);
            return null;
        }
        Map<String, Base> bases = Map.of();
        if (!config.bases().isEmpty()) {
            bases = new HashMap<>();
            for (var entry : config.bases().entrySet()) {
                var declared = entry.getValue();
                var texture = lod ? declared.lodTexture() : declared.texture();
                if (texture == null) {
                    diagnostic(displayLocation + ": paint.bases." + entry.getKey()
                            + " has no lod_texture; retaining LOD original base");
                    continue;
                }
                Dimensions size = dimensions(texture, manager, images, failed);
                if (size == null) {
                    continue;
                }
                if (size.width() != template.width() || size.height() != template.height()) {
                    diagnostic(displayLocation + ": base " + texture + " dimensions differ from mask " + mask);
                    continue;
                }
                bases.put(entry.getKey(), new Base(inputs.image(texture, size.width(), size.height()),
                        availablePbr(displayLocation, declared.pbr(), manager)));
            }
        }
        return new Surface(original, mask, base.width(), base.height(),
                availablePbr(displayLocation, lod ? config.lodPbr() : config.pbr(), manager), bases, inputs);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static PaintConfig.Pbr availablePbr(ResourceLocation displayLocation, PaintConfig.Pbr pbr,
                                                ResourceManager manager) {
        return pbr == null ? null : new PaintConfig.Pbr(
                pbrMap(displayLocation, pbr.normal(), manager), pbrMap(displayLocation, pbr.specular(), manager));
    }

    @NeedHumanReview
    @PureAiGenerated
    private static ResourceLocation pbrMap(ResourceLocation displayLocation, ResourceLocation map, ResourceManager manager) {
        if (map == null || manager.getResource(map).isPresent()) {
            return map;
        }
        diagnostic(displayLocation + ": painted PBR map " + map + " is missing; using fallback for that map");
        return null;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static ResourceLocation patternMap(ResourceLocation map, ResourceManager manager,
                                               Map<ResourceLocation, Dimensions> images,
                                               Set<ResourceLocation> failed) {
        if (map == null) {
            return null;
        }
        Dimensions size = dimensions(map, manager, images, failed);
        if (size == null) {
            return null;
        }
        inputs.image(map, size.width(), size.height());
        return map;
    }

    @NeedHumanReview
    @PureAiGenerated
    record Dimensions(int width, int height) {
    }

    @NeedHumanReview
    @PureAiGenerated
    static Dimensions dimensions(ResourceLocation id, ResourceManager manager,
                                 Map<ResourceLocation, Dimensions> sizes, Set<ResourceLocation> failed) {
        if (id == null || failed.contains(id)) {
            return null;
        }
        var cached = sizes.get(id);
        if (cached != null) {
            return cached;
        }
        try (var stream = new DataInputStream(manager.open(id))) {
            if (stream.readLong() != 0x89504e470d0a1a0aL || stream.readInt() != 13
                    || stream.readInt() != 0x49484452) {
                throw new IOException("Expected PNG IHDR");
            }
            int width = stream.readInt();
            int height = stream.readInt();
            if (width <= 0 || height <= 0) {
                throw new IOException("Invalid PNG dimensions");
            }
            var size = new Dimensions(width, height);
            sizes.put(id, size);
            return size;
        } catch (IOException ex) {
            failed.add(id);
            diagnostic("cannot prepare " + id + ": " + ex.getMessage());
            return null;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    static int swapRedBlue(int pixel) {
        return (pixel & 0xff00ff00) | ((pixel & 255) << 16) | ((pixel >>> 16) & 255);
    }

    @NeedHumanReview
    @PureAiGenerated
    static void diagnostic(String message) {
        CgcmOverrider.LOGGER.warn("[cgcmoverrider-debug] paint: {}", message);
    }
}
