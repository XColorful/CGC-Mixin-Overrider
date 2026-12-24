package dev.xcolorful.cgcmixin.overrider.core.skill.reload;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.skill.SkillManager;
import dev.xcolorful.cgcmixin.overrider.core.skill.ValuesConfig;
import dev.xcolorful.cgcmixin.overrider.core.skill.VolatileVariablesConfig;
import dev.xcolorful.customgun.CustomGun;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * 技能定义资源/本地文件加载器（对应上游 {@code PlainSkillDefinitionManager}）。
 * <p>
 * 资源路径同时兼容上游 {@code expansions/{skills,conditions,actions}/*.yaml} 与
 * {@code cgcmoverrider/{skills,conditions,actions}/*.yaml}；本地目录为
 * {@code <config>/cgcmoverrider/{skills,conditions,actions}} 与 {@code values.yml}/{@code volatile_variables.yml}。
 * 作为服务端资源重载监听器在 {@code prepare} 读取资源包字节，{@code apply} 仅请求协调器执行事务重载。
 */
@NeedHumanReview
@PureAiGenerated
public final class PlainSkillDefinitionManager extends SimplePreparableReloadListener<List<PlainSkillDefinition>> {

    private static final PlainSkillDefinitionManager INSTANCE = new PlainSkillDefinitionManager();
    private static volatile List<PlainSkillDefinition> resourceDefinitions = List.of();

    private PlainSkillDefinitionManager() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static PlainSkillDefinitionManager get() {
        return INSTANCE;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static ResourceLocation listenerId() {
        return new ResourceLocation("cgcmoverrider", "skill_definitions");
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    protected List<PlainSkillDefinition> prepare(ResourceManager resourceManager, ProfilerFiller profiler) {
        Map<String, PlainSkillDefinition> definitions = new LinkedHashMap<>();
        for (PlainSkillDefinitionType type : PlainSkillDefinitionType.values()) {
            String[] prefixes = {"expansions/" + type.getDirectory(), "cgcmoverrider/" + type.getDirectory()};
            for (String prefix : prefixes) {
                Map<ResourceLocation, Resource> found = resourceManager.listResources(prefix,
                        location -> isYamlPath(location.getPath()));
                for (Map.Entry<ResourceLocation, Resource> entry : found.entrySet()) {
                    ResourceLocation location = entry.getKey();
                    String source = "resource:" + location;
                    if (definitions.containsKey(source)) {
                        continue;
                    }
                    try (InputStream input = entry.getValue().open()) {
                        definitions.put(source, new PlainSkillDefinition(type, source, input.readAllBytes()));
                    } catch (IOException exception) {
                        throw new IllegalStateException("Failed to read " + source, exception);
                    }
                }
            }
        }
        List<PlainSkillDefinition> result = new ArrayList<>(definitions.values());
        result.sort(Comparator.comparing(PlainSkillDefinition::source));
        return result;
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    protected void apply(List<PlainSkillDefinition> definitions, ResourceManager resourceManager, ProfilerFiller profiler) {
        resourceDefinitions = List.copyOf(definitions);
        SkillReloadCoordinator.requestResourceReload();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static SkillReloadResult reloadNow() {
        SkillManager.beginReload();
        ValuesConfig.clear();
        VolatileVariablesConfig.clear();
        try {
            Path configPath = SkillConfigDirectory.getConfigDirectory();
            if (configPath != null) {
                loadConfiguration(configPath.resolve("volatile_variables.yml"), VolatileVariablesConfig::appendData);
                loadConfiguration(configPath.resolve("volatile_variables.yaml"), VolatileVariablesConfig::appendData);
                loadConfiguration(configPath.resolve("values.yml"), ValuesConfig::appendData);
                loadConfiguration(configPath.resolve("values.yaml"), ValuesConfig::appendData);
                for (LocalDefinition definition : discoverLocalDefinitions(configPath)) {
                    try {
                        SkillManager.appendPlainData(definition.type().getDataType(), Files.readAllBytes(definition.path()),
                                SkillDefinitionSourceGroup.LOCAL, definition.source());
                    } catch (Exception exception) {
                        SkillManager.reportDefinitionError(definition.source(), exception);
                    }
                }
            }
            for (PlainSkillDefinition definition : resourceDefinitions) {
                SkillManager.appendPlainData(definition.type().getDataType(), definition.data(),
                        SkillDefinitionSourceGroup.RESOURCE_PACK, definition.source());
            }
        } catch (Exception exception) {
            SkillManager.reportReloadError("local", exception);
        }
        if (SkillManager.hasReloadErrors()) {
            for (String error : SkillManager.getReloadErrors()) {
                CustomGun.LOGGER.error("[cgcmoverrider] Skill reload aborted: {}", error);
            }
            SkillManager.discardReload();
            return new SkillReloadResult(0, 0, false);
        }
        try {
            SkillReloadCounts counts = SkillManager.publishReload();
            return new SkillReloadResult(counts.serverSkills(), counts.packSkills(), true);
        } catch (RuntimeException exception) {
            SkillManager.reportReloadError("publish", exception);
            SkillManager.discardReload();
            return new SkillReloadResult(0, 0, false);
        }
    }

    private static void loadConfiguration(Path file, java.util.function.Consumer<byte[]> consumer) {
        if (file == null || !Files.isRegularFile(file)) {
            return;
        }
        try {
            consumer.accept(Files.readAllBytes(file));
        } catch (Exception exception) {
            SkillManager.reportDefinitionError("local:" + file.getFileName(), exception);
        }
    }

    private static List<LocalDefinition> discoverLocalDefinitions(Path configPath) {
        List<LocalDefinition> definitions = new ArrayList<>();
        Path normalizedRoot = configPath.toAbsolutePath().normalize();
        for (PlainSkillDefinitionType type : PlainSkillDefinitionType.values()) {
            Path directory = configPath.resolve(type.getDirectory());
            if (!Files.exists(directory)) {
                continue;
            }
            if (!Files.isDirectory(directory)) {
                SkillManager.reportReloadError("local:" + type.getDirectory(),
                        new IllegalStateException("Expected a definition directory"));
                continue;
            }
            try (Stream<Path> stream = Files.walk(directory)) {
                stream.filter(Files::isRegularFile)
                        .filter(path -> isYamlPath(path.getFileName().toString()))
                        .forEach(path -> {
                            Path normalized = path.toAbsolutePath().normalize();
                            String relative = normalizedRoot.relativize(normalized).toString().replace('\\', '/');
                            definitions.add(new LocalDefinition(type, "local:" + relative, normalized));
                        });
            } catch (IOException exception) {
                SkillManager.reportReloadError("local:" + type.getDirectory(), exception);
            }
        }
        definitions.sort(Comparator.comparing(LocalDefinition::source));
        return definitions;
    }

    private static boolean isYamlPath(String path) {
        return path.endsWith(".yml") || path.endsWith(".yaml");
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void resetResourceDefinitionsForTest() {
        resourceDefinitions = List.of();
    }

    private record LocalDefinition(PlainSkillDefinitionType type, String source, Path path) {
    }
}
