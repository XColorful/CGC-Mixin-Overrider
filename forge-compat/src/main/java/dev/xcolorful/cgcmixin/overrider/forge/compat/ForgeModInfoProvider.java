package dev.xcolorful.cgcmixin.overrider.forge.compat;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.compat.ModInfoProvider;
import net.minecraftforge.fml.ModList;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Forge 平台的已加载模组信息适配器（供 F13 {@code HasMod} 条件使用）。
 */
@NeedHumanReview
@PureAiGenerated
public final class ForgeModInfoProvider implements ModInfoProvider.Provider {

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public boolean isModLoaded(String modId) {
        return modId != null && ModList.get().isLoaded(modId);
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public @Nullable String getModVersion(String modId) {
        if (modId == null) {
            return null;
        }
        try {
            return ModList.get().getModContainerById(modId)
                    .map(container -> container.getModInfo().getVersion().toString())
                    .orElse(null);
        } catch (RuntimeException exception) {
            return null;
        }
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public Set<String> getLoadedModIds() {
        Set<String> result = new LinkedHashSet<>();
        try {
            ModList.get().getMods().forEach(info -> result.add(info.getModId()));
        } catch (RuntimeException ignored) {
        }
        return result;
    }
}
