package dev.xcolorful.cgcmixin.overrider.client.render.flashlight;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.xcolorful.cgcmixin.overrider.client.config.ClientConfig;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.extras.Flashlight;
import dev.xcolorful.cgcmixin.overrider.core.flashlight.FlashlightResolver;
import dev.xcolorful.customgun.client.compat.iris.IrisCompat;
import dev.xcolorful.customgun.client.model.AttachmentModelObject;
import dev.xcolorful.customgun.client.model.bedrock.BedrockPart;
import dev.xcolorful.customgun.core.api.item.IAttachment;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * F22 附件渲染入口：在 CGC {@code AttachmentRender.renderAttachment} 返回后调用，
 * 匹配当前附件为启用 flashlight 的配件时，交由 {@link FlashlightEmitterRenderer}
 * 在该附件的 {@code flashlight} 定位节点处绘制手电筒近似几何。
 */
@NeedHumanReview
@PureAiGenerated
public final class FlashlightAttachmentRenderer {

    private FlashlightAttachmentRenderer() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void render(PoseStack poseStack,
                              ItemDisplayContext transformType,
                              ItemStack gunItem,
                              IAttachment iAttachment,
                              ItemStack attachmentItem,
                              AttachmentModelObject model) {
        if (!ClientConfig.getEnableRenderFunc() || IrisCompat.isRenderShadow()) {
            return;
        }
        if (gunItem == null || gunItem.isEmpty() || attachmentItem == null || attachmentItem.isEmpty()) {
            return;
        }
        if (!transformType.firstPerson()
                && transformType != ItemDisplayContext.THIRD_PERSON_LEFT_HAND
                && transformType != ItemDisplayContext.THIRD_PERSON_RIGHT_HAND) {
            return;
        }
        ResourceLocation flashlightLocation = FlashlightResolver.getFlashlightLocation(gunItem);
        if (flashlightLocation == null) {
            return;
        }
        if (!flashlightLocation.equals(iAttachment.getAttachmentLocation(attachmentItem))) {
            return;
        }
        if (!FlashlightClientState.isEnabled(gunItem)) {
            return;
        }
        Flashlight flashlight = FlashlightResolver.getFlashlight(gunItem);
        if (flashlight == null || !flashlight.enable()) {
            return;
        }
        List<BedrockPart> path = FlashlightLodRenderer.resolvePath(model);
        if (path.isEmpty()) {
            return;
        }
        FlashlightData data = FlashlightData.from(flashlight, transformType.firstPerson());
        FlashlightEmitterRenderer.render(poseStack, transformType, data, path);
    }
}
