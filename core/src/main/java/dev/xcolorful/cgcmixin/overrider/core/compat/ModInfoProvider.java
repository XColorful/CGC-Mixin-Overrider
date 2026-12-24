package dev.xcolorful.cgcmixin.overrider.core.compat;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.CustomGun;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.Set;

/**
 * 跨平台已加载模组信息查询入口（供 F13 {@code HasMod} 条件使用）。
 * <p>
 * CGC 的 {@code IMcRegistry} 只暴露 {@code isModLoaded}，无法提供模组版本与模组 ID 列表；
 * 平台侧适配器通过本接口提供，未注册时降级为 CGC {@code isModLoaded} 且版本为空。
 */
@NeedHumanReview
@PureAiGenerated
public final class ModInfoProvider {

    @NeedHumanReview
    @PureAiGenerated
    public interface Provider {
        @NeedHumanReview
        @PureAiGenerated
        boolean isModLoaded(String modId);

        @NeedHumanReview
        @PureAiGenerated
        @Nullable String getModVersion(String modId);

        @NeedHumanReview
        @PureAiGenerated
        Set<String> getLoadedModIds();
    }

    private static volatile Provider provider;

    private ModInfoProvider() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setProvider(@Nullable Provider newProvider) {
        provider = newProvider;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isModLoaded(String modId) {
        if (modId == null) {
            return false;
        }
        Provider current = provider;
        if (current != null) {
            return current.isModLoaded(modId);
        }
        return CustomGun.getMcRegistry().isModLoaded(modId);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable String getModVersion(String modId) {
        Provider current = provider;
        return current == null ? null : current.getModVersion(modId);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Set<String> getLoadedModIds() {
        Provider current = provider;
        return current == null ? Collections.emptySet() : current.getLoadedModIds();
    }
}
