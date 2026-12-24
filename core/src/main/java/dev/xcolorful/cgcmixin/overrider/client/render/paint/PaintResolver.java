package dev.xcolorful.cgcmixin.overrider.client.render.paint;

import org.jetbrains.annotations.Nullable;
import dev.xcolorful.cgcmixin.overrider.client.paint.PaintConfig;
import dev.xcolorful.cgcmixin.overrider.client.paint.PaintParameters;
import dev.xcolorful.cgcmixin.overrider.client.texture.TextureOverrideResolver;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.metadata.IndexMetadata;
import dev.xcolorful.cgcmixin.overrider.core.paint.PaintState;
import dev.xcolorful.customgun.client.resource.instance.assets.GunDisplayInstance;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.attachment.AttachmentCategory;
import dev.xcolorful.customgun.core.api.item.gun.IGunGetter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.Objects;

/**
 * F20 涂装贴图解析（对应上游 {@code PaintResolver}）。
 * <p>
 * 选择静态覆盖（{@code Extras.OverrideTexture}，复用 F25
 * {@link TextureOverrideResolver}）或 MODULE 涂装生成贴图；非涂装表面保持原贴图。
 * 渲染侧只替换 {@code RenderType} 使用的贴图，CGC 静态烘焙缓存以 {@code RenderType}
 * 为键，因此无需替换模型材质。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F20 涂装系统：枪械/配件渲染贴图解析，静态覆盖优先"})
public final class PaintResolver {

    private PaintResolver() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static ResourceLocation resolve(ItemStack stack, GunDisplayInstance display,
                                           ResourceLocation original, boolean useGunLod) {
        if (display == null || original == null) {
            return original;
        }
        @Nullable IGun iGun = IGunGetter.fromItemStack(stack);
        var displayLocation = iGun == null ? null : iGun.getGunDisplayLocation(stack);
        PaintResources.Gun gun = displayLocation == null ? null : PaintResources.gun(displayLocation);
        var override = TextureOverrideResolver.resolveStaticOverride(stack);
        boolean independent = independentLod(display, gun, original, useGunLod);
        // 与上游一致：独立 LOD UV 表面上的旧静态覆盖会被抑制，保留原贴图。
        if (override != null) {
            return independent ? original : override;
        }
        PaintResources.Recipe recipe = PaintQueries.preparedRecipe(stack);
        if (gun == null || recipe == null) {
            return original;
        }
        PaintResources.Surface surface = independent ? gun.far() : gun.near();
        if (surface == null || !surface.original().equals(original)) {
            return original;
        }
        return painted(stack, "gun", displayLocation, independent ? gun.lodModel() : gun.model(),
                gun.config(), surface, recipe, original);
    }

    /**
     * 解析配件贴图；CGC 没有配件变体/槽位适配器索引，直接按配件位置查表面。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static ResourceLocation resolveAttachment(ItemStack gun, ResourceLocation attachmentLocation,
                                                     ResourceLocation original, boolean useLod) {
        if (original == null) {
            return null;
        }
        if (gun == null || gun.isEmpty() || attachmentLocation == null) {
            return original;
        }
        PaintResources.Attachment attachment = PaintResources.attachment(attachmentLocation);
        PaintResources.Recipe recipe = PaintQueries.preparedRecipe(gun);
        if (attachment == null || recipe == null) {
            return original;
        }
        PaintResources.Surface surface = useLod ? attachment.far() : attachment.near();
        if (surface == null || !surface.original().equals(original)) {
            return original;
        }
        boolean independent = useLod && attachment.far() != attachment.near();
        return painted(gun, attachment.kind(), attachment.displayLocation(),
                independent ? attachment.lodModel() : attachment.model(), attachment.config(),
                surface, recipe, original);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static ResourceLocation painted(ItemStack stack, String kind, ResourceLocation display,
                                            ResourceLocation model, PaintConfig.Surface config,
                                            PaintResources.Surface surface, PaintResources.Recipe recipe,
                                            ResourceLocation original) {
        if (!PaintResources.ready(surface, recipe)) {
            return original;
        }
        @Nullable IGun item = IGunGetter.fromItemStack(stack);
        AttachmentCategory module = IndexMetadata.getModuleCategory();
        if (item == null || module == null) {
            return original;
        }
        CompoundTag tag = item.getAttachmentCustomDataTag(stack, module);
        PaintParameters.Resolved resolved = PaintParameters.resolve(recipe.config(), PaintState.read(tag).values());
        PaintParameters.Effective[] effective = new PaintParameters.Effective[3];
        boolean painted = surface.base(recipe.config().base()) != null
                || (recipe.config().base() != null && recipe.config().switchPbr() && surface.pbr() != null);
        for (int region = 0; region < 3; region++) {
            PaintParameters.Effective value = resolved.channel(region);
            if (surface.hasRegion(region) && value != null
                    && (value.mix() == 0 || recipe.patterns()[region] != null)) {
                effective[region] = value;
            }
            painted |= effective[region] != null;
        }
        if (!painted) {
            return original;
        }
        resolved = new PaintParameters.Resolved(effective[0], effective[1], effective[2]);
        PaintInput input = new PaintInput(config, surface, recipe, resolved);
        return PaintPreviewCache.matches(stack)
                ? PaintPreviewCache.resolve(kind, display, model, original, surface.mask(), input)
                : PaintTextureCache.resolve(kind, display, model, original, surface.mask(),
                        recipe.displayLocation(), input);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean independentLod(GunDisplayInstance display, PaintResources.Gun gun,
                                          ResourceLocation original, boolean useGunLod) {
        if (!useGunLod) {
            return false;
        }
        if (!Objects.equals(original, display.getPojo().getTextureLocation())) {
            return true;
        }
        if (gun != null) {
            return gun.far() != gun.near();
        }
        var lod = display.getPojo().getLodDisplay();
        return lod != null && lod.getModelLocation() != null
                && !Objects.equals(display.getPojo().getModelLocation(), lod.getModelLocation());
    }

    @NeedHumanReview
    @PureAiGenerated
    static void clear() {
        // 静态覆盖缓存由 F25 TextureOverrideResolver 统一在资源重载/登出时清理。
    }
}
