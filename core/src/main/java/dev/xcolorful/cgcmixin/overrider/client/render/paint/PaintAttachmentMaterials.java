package dev.xcolorful.cgcmixin.overrider.client.render.paint;

import dev.xcolorful.cgcmixin.overrider.client.texture.TextureOverrideResolver;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * F20 组合材质标识（对应上游 {@code PaintAttachmentMaterials} 的降级版本）。
 * <p>
 * CGC 的枪械与配件分别通过独立模型/贴图渲染，静态烘焙缓存按 {@code RenderType} 区分，
 * 不需要上游外部展示快照的复合材质键；这里仍提供轻量组合键辅助（贴图覆盖 +
 * 已安装配件贴图），供后续外部渲染接入复用。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F20 涂装系统：组合材质标识辅助（CGC 静态烘焙无需外部快照）"})
public final class PaintAttachmentMaterials {

    private PaintAttachmentMaterials() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static ResourceLocation textureKey(ItemStack gun, ResourceLocation gunTexture) {
        if (gunTexture == null) {
            return new ResourceLocation("cgcmoverrider", "paint/material/empty");
        }
        if (gun == null || gun.isEmpty()) {
            return gunTexture;
        }
        ResourceLocation override = TextureOverrideResolver.resolveStaticOverride(gun);
        if (override != null) {
            return override;
        }
        List<ResourceLocation> materials = new ArrayList<>();
        materials.add(gunTexture);
        for (ResourceLocation attachmentLocation : PaintAttachmentSelection.installedAttachments(gun)) {
            PaintResources.Attachment attachment = PaintResources.attachment(attachmentLocation);
            if (attachment != null && attachment.near() != null) {
                materials.add(attachment.near().original());
            }
        }
        return materials.size() == 1 ? gunTexture : PaintMaterialKeys.resolve(materials);
    }
}
