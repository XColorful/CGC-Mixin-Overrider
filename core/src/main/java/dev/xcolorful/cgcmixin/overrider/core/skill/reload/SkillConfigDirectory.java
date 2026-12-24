package dev.xcolorful.cgcmixin.overrider.core.skill.reload;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import org.jetbrains.annotations.Nullable;

import java.nio.file.Path;

/**
 * 技能本地配置目录（{@code <config>/cgcmoverrider}）的平台注入点；
 * core 不直接依赖 Forge 的 {@code FMLPaths}，由 forge-compat 初始化时设置。
 */
@NeedHumanReview
@PureAiGenerated
public final class SkillConfigDirectory {

    private static volatile @Nullable Path configDirectory;

    private SkillConfigDirectory() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setConfigDirectory(@Nullable Path directory) {
        configDirectory = directory;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable Path getConfigDirectory() {
        return configDirectory;
    }
}
