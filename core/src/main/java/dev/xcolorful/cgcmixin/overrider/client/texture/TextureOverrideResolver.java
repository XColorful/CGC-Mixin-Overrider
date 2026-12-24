package dev.xcolorful.cgcmixin.overrider.client.texture;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtrasNbt;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * F25 静态贴图覆盖适配（对应上游 {@code PaintResolver.staticOverride} 的 {@code OverrideTexture} 部分）。
 * <p>
 * 读取枪械 {@code Extras.OverrideTexture} 字符串，校验为合法 {@link ResourceLocation} 且客户端资源存在；
 * 供 F23/F26 贴图/渲染覆盖与 SBM 等外接渲染桥使用。缓存按原字符串保存解析结果，
 * 资源重载或断开连接时需要调用 {@link #clearCache()}。
 */
@NeedHumanReview
@PureAiGenerated
public final class TextureOverrideResolver {

    private static final Map<String, Optional<ResourceLocation>> STATIC_OVERRIDES = new HashMap<>();

    private TextureOverrideResolver() {
    }

    /**
     * 解析物品的静态贴图覆盖；未配置、解析失败或资源不存在时返回 {@code null}。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable ResourceLocation resolveStaticOverride(@Nullable ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return null;
        }
        String value = GunExtrasNbt.getOverrideTexture(stack);
        if (value == null || value.isEmpty()) {
            return null;
        }
        return STATIC_OVERRIDES.computeIfAbsent(value, TextureOverrideResolver::parseAndCheck).orElse(null);
    }

    /**
     * 若物品存在有效静态覆盖则返回覆盖贴图，否则返回原贴图。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable ResourceLocation resolve(@Nullable ItemStack stack, @Nullable ResourceLocation original) {
        ResourceLocation override = resolveStaticOverride(stack);
        return override != null ? override : original;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void clearCache() {
        STATIC_OVERRIDES.clear();
    }

    @NeedHumanReview
    @PureAiGenerated
    private static Optional<ResourceLocation> parseAndCheck(String key) {
        ResourceLocation location = ResourceLocation.tryParse(key);
        if (location == null) {
            return Optional.empty();
        }
        return Minecraft.getInstance().getResourceManager().getResource(location).isPresent()
                ? Optional.of(location) : Optional.empty();
    }
}
