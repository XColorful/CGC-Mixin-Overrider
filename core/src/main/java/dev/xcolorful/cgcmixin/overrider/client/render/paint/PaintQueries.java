package dev.xcolorful.cgcmixin.overrider.client.render.paint;

import org.jetbrains.annotations.Nullable;
import dev.xcolorful.cgcmixin.overrider.client.paint.PaintConfig;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.metadata.IndexMetadata;
import dev.xcolorful.customgun.client.api.resource.ClientResourceApi;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.IAttachment;
import dev.xcolorful.customgun.core.api.item.attachment.AttachmentCategory;
import dev.xcolorful.customgun.core.api.item.attachment.IAttachmentGetter;
import dev.xcolorful.customgun.core.api.item.gun.IGunGetter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/**
 * F20 涂装编辑器查询（对应上游 {@code PaintQueries}）：MODULE 配方与可编辑区域元数据。
 * <p>
 * CGC 的显示 ID 来自 {@link IGun#getGunDisplayLocation(ItemStack)}，配件表面按已安装
 * 配件位置查询；上游的武器显示节点（如 {@code scope_pos}）不再用于筛选配件。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F20 涂装系统：MODULE 配方、可编辑区域与区域标签查询（CGC 适配）"})
public final class PaintQueries {

    private PaintQueries() {
    }

    @NeedHumanReview
    @PureAiGenerated
    static PaintResources.Recipe preparedRecipe(ItemStack stack) {
        @Nullable IGun gun = IGunGetter.fromItemStack(stack);
        if (gun == null) {
            return null;
        }
        AttachmentCategory module = IndexMetadata.getModuleCategory();
        if (module == null || gun.getAttachment(stack, module).isEmpty()) {
            return null;
        }
        return PaintResources.recipe(gun.getAttachmentLocation(stack, module));
    }

    @NeedHumanReview
    @PureAiGenerated
    public static PaintConfig.Recipe recipe(ItemStack stack) {
        PaintResources.Recipe recipe = preparedRecipe(stack);
        return recipe == null ? null : recipe.config();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean[] editableRegions(ItemStack stack) {
        boolean[] result = new boolean[3];
        PaintResources.Recipe recipe = preparedRecipe(stack);
        @Nullable IGun iGun = IGunGetter.fromItemStack(stack);
        if (recipe == null || iGun == null) {
            return result;
        }
        var displayLocation = iGun.getGunDisplayLocation(stack);
        PaintResources.Gun gun = displayLocation == null ? null : PaintResources.gun(displayLocation);
        if (gun != null) {
            addRegions(result, gun.near(), recipe);
        }
        PaintAttachmentSelection.installedAttachments(stack).forEach(attachment -> {
            PaintResources.Attachment surface = PaintResources.attachment(attachment);
            if (surface != null && surface.near() != null) {
                addRegions(result, surface.near(), recipe);
            }
        });
        return result;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void addRegions(boolean[] result, PaintResources.Surface surface,
                                   PaintResources.Recipe recipe) {
        if (surface == null || !PaintResources.ready(surface, recipe)) {
            return;
        }
        for (int i = 0; i < 3; i++) {
            result[i] |= surface.hasRegion(i) && recipe.config().channel(i) != null;
        }
    }

    /**
     * 返回当前显示配置的区域翻译键或字面文本。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static String regionLabel(ItemStack stack, int region) {
        String fallback = PaintConfig.defaultRegionLabel(region);
        @Nullable IGun iGun = IGunGetter.fromItemStack(stack);
        var displayLocation = iGun == null ? null : iGun.getGunDisplayLocation(stack);
        PaintResources.Gun gun = displayLocation == null ? null : PaintResources.gun(displayLocation);
        return gun == null ? fallback : gun.config().regionLabel(region);
    }
}
