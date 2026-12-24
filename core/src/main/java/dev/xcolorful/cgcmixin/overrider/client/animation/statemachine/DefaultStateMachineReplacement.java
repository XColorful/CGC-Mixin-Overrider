package dev.xcolorful.cgcmixin.overrider.client.animation.statemachine;

import dev.xcolorful.cgcmixin.overrider.CgcmOverrider;
import dev.xcolorful.cgcmixin.overrider.client.config.PreLoadConfig;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.api.resource.ClientResourceApi;
import dev.xcolorful.customgun.client.resource.assets.script.AssetsScript;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * F25 默认状态机替换（对应上游 {@code MixinGunPackLoader} 对默认枪包
 * {@code default_state_machine.lua} 的覆盖）。
 * <p>
 * CGC 没有 GunPackLoader 的解包目录，默认状态机由 {@code ClientScriptManager} 作为资源包脚本加载，
 * 因此在 {@code GunDisplayInstance#resetCache} 解析脚本时按以下优先级替换：
 * <ol>
 *     <li>{@link #setReplacementScriptLocation(ResourceLocation)} 显式注册的脚本；</li>
 *     <li>配置目录下的 {@code config/cgcmoverrider/default_state_machine.lua}；</li>
 *     <li>资源包提供的 {@code cgcmoverrider:default_state_machine} 脚本（位于
 *     {@code assets/cgcmoverrider/cgc_scripts/} 或 {@code scripts/}）。</li>
 * </ol>
 * 仅在 {@link PreLoadConfig#isDefaultStateMachineReplacementEnabled()} 为 true 时生效；
 * 开启但找不到有效替换脚本时记录警告并回退原脚本。
 */
@NeedHumanReview
@PureAiGenerated
public final class DefaultStateMachineReplacement {

    public static final ResourceLocation PACK_REPLACEMENT_LOCATION =
            dev.xcolorful.customgun.CustomGun.getMcRegistry().createResourceLocation("cgcmoverrider:default_state_machine");

    private static @Nullable ResourceLocation registeredLocation;
    private static @Nullable Path cachedFilePath;
    private static long cachedFileModified = Long.MIN_VALUE;
    private static long cachedFileSize = Long.MIN_VALUE;
    private static @Nullable AssetsScript cachedFileScript;
    private static boolean warnedMissing = false;

    private DefaultStateMachineReplacement() {
    }

    /**
     * 注册替代默认状态机的脚本位置（需为客户端脚本管理器可解析的资源）；传入 {@code null} 清除。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void setReplacementScriptLocation(@Nullable ResourceLocation location) {
        registeredLocation = location;
        warnedMissing = false;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void reset() {
        registeredLocation = null;
        cachedFilePath = null;
        cachedFileModified = Long.MIN_VALUE;
        cachedFileSize = Long.MIN_VALUE;
        cachedFileScript = null;
        warnedMissing = false;
    }

    /**
     * 在默认状态机脚本位置解析时返回替代脚本；未开启、无替代或替代无效时返回 {@code null}（调用方回退原脚本）。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable AssetsScript resolve(@Nullable AssetsScript original) {
        if (!PreLoadConfig.isDefaultStateMachineReplacementEnabled()) {
            return null;
        }
        AssetsScript replacement = resolveReplacement();
        if (replacement != null && replacement.isValid()) {
            return replacement;
        }
        if (!warnedMissing) {
            warnedMissing = true;
            CgcmOverrider.LOGGER.warn(
                    "[cgcmoverrider] enableDefaultStateMachineReplacement is enabled but no valid replacement script was found "
                            + "(checked registered location, config/cgcmoverrider/default_state_machine.lua, and {}); keeping original default state machine",
                    PACK_REPLACEMENT_LOCATION);
        }
        return null;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static @Nullable AssetsScript resolveReplacement() {
        if (registeredLocation != null) {
            AssetsScript script = ClientResourceApi.getAssetsScript(registeredLocation);
            if (script != null && script.isValid()) {
                return script;
            }
        }
        AssetsScript fileScript = resolveConfigFileScript();
        if (fileScript != null && fileScript.isValid()) {
            return fileScript;
        }
        AssetsScript packScript = ClientResourceApi.getAssetsScript(PACK_REPLACEMENT_LOCATION);
        if (packScript != null && packScript.isValid()) {
            return packScript;
        }
        return null;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static @Nullable AssetsScript resolveConfigFileScript() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.gameDirectory == null) {
            return null;
        }
        Path file = minecraft.gameDirectory.toPath()
                .resolve("config").resolve("cgcmoverrider").resolve("default_state_machine.lua");
        if (!Files.isRegularFile(file)) {
            cachedFilePath = null;
            cachedFileModified = Long.MIN_VALUE;
            cachedFileSize = Long.MIN_VALUE;
            cachedFileScript = null;
            return null;
        }
        try {
            long modified = Files.getLastModifiedTime(file).toMillis();
            long size = Files.size(file);
            if (cachedFileScript != null && file.equals(cachedFilePath)
                    && modified == cachedFileModified && size == cachedFileSize) {
                return cachedFileScript;
            }
            AssetsScript script;
            try (InputStream inputStream = Files.newInputStream(file)) {
                script = AssetsScript.fromStream(inputStream, PACK_REPLACEMENT_LOCATION);
            }
            script.validate();
            cachedFilePath = file;
            cachedFileModified = modified;
            cachedFileSize = size;
            cachedFileScript = script.isValid() ? script : null;
            if (!script.isValid()) {
                CgcmOverrider.LOGGER.error(
                        "[cgcmoverrider] Failed to load replacement default state machine script {}", file);
            }
            return cachedFileScript;
        } catch (IOException | RuntimeException error) {
            CgcmOverrider.LOGGER.error(
                    "[cgcmoverrider] Failed to read replacement default state machine script {}", file, error);
            cachedFileScript = null;
            return null;
        }
    }
}
