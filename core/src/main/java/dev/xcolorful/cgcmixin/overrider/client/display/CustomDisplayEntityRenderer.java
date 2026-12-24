package dev.xcolorful.cgcmixin.overrider.client.display;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.xcolorful.cgcmixin.overrider.client.display.CustomDisplayClientInstance;
import dev.xcolorful.cgcmixin.overrider.client.display.CustomDisplayClientManager;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.display.CustomDisplayEntity;
import dev.xcolorful.customgun.client.model.GunModelObject;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.AABB;

/**
 * F18 自定义展示实体渲染器（对应上游 {@code client/entity/CustomDisplayEntityRenderer}）。
 * <p>
 * 从 {@link CustomDisplayClientManager} 获取 CGC 基岩模型与动画控制器，按上游变换
 * （实体 yaw-180、pitch、上移 1.5 格、镜像缩放）渲染；模型资源缺失时退化为线框包围盒，
 * 便于无资源包环境确认实体同步与位置。
 */
@NeedHumanReview
@PureAiGenerated
public final class CustomDisplayEntityRenderer extends EntityRenderer<CustomDisplayEntity> {

    private static final ResourceLocation FALLBACK_TEXTURE = new ResourceLocation("minecraft", "textures/misc/white.png");

    public CustomDisplayEntityRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0f;
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    protected boolean shouldShowName(CustomDisplayEntity entity) {
        return false;
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public ResourceLocation getTextureLocation(CustomDisplayEntity entity) {
        CustomDisplayClientInstance instance = CustomDisplayClientManager.getInstance(entity);
        if (instance != null && instance.getTextureLocation() != null) {
            return instance.getTextureLocation();
        }
        return FALLBACK_TEXTURE;
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void render(CustomDisplayEntity entity, float entityYaw, float partialTick,
                       PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        if (!entity.isRenderVisible()) {
            return;
        }
        float scale = entity.getRenderScale();
        CustomDisplayClientInstance instance = CustomDisplayClientManager.getInstance(entity);
        GunModelObject model = instance == null ? null : instance.getModel();
        ResourceLocation texture = instance == null || instance.getTextureLocation() == null
                ? FALLBACK_TEXTURE : instance.getTextureLocation();

        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(Mth.lerp(partialTick, entity.yRotO, entity.getYRot()) - 180.0f));
        poseStack.mulPose(Axis.XP.rotationDegrees(Mth.lerp(partialTick, entity.xRotO, entity.getXRot())));
        poseStack.translate(0.0, 1.5, 0.0);
        poseStack.scale(-scale, -scale, scale);
        if (model != null) {
            if (instance.getController() != null) {
                instance.getController().update();
            }
            model.render(poseStack, ItemDisplayContext.GROUND,
                    RenderType.entityTranslucent(texture), packedLight, OverlayTexture.NO_OVERLAY);
        } else {
            LevelRenderer.renderLineBox(poseStack, bufferSource.getBuffer(RenderType.lines()),
                    new AABB(-0.5, -1.5, -0.5, 0.5, 0.0, 0.5), 0.9f, 0.6f, 0.2f, 1.0f);
        }
        poseStack.popPose();
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
    }
}
