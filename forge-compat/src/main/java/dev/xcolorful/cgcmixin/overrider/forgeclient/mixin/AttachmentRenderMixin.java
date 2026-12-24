package dev.xcolorful.cgcmixin.overrider.forgeclient.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.xcolorful.cgcmixin.overrider.client.config.ClientConfig;
import dev.xcolorful.cgcmixin.overrider.client.render.flashlight.FlashlightAttachmentRenderer;
import dev.xcolorful.cgcmixin.overrider.client.render.hook.ModelRenderHooks;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.api.resource.ClientResourceApi;
import dev.xcolorful.customgun.client.model.AttachmentModelObject;
import dev.xcolorful.customgun.client.renderer.model.AttachmentRender;
import dev.xcolorful.customgun.client.resource.instance.data.ClientAttachmentIndexInstance;
import dev.xcolorful.customgun.client.util.ClientRenderDistance;
import dev.xcolorful.customgun.core.api.item.IAttachment;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayDeque;

/**
 * F26 配件第一人称与 LOD 渲染钩子：在 {@code AttachmentRender.renderAttachment} 前后按
 * 第一人称/低模选择通知 {@link ModelRenderHooks}。
 * <p>
 * 入口处的 poseStack 尚未执行 {@code translate(0, -1.5, 0)}，LOD 判定在策略上与 CGC 一致，
 * 但回调传递的模型与位置需实机确认。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = AttachmentRender.class, remap = false)
public abstract class AttachmentRenderMixin {

    @Unique
    private static final ThreadLocal<ArrayDeque<boolean[]>> CGCMOVERRIDER$STATE_STACK =
            ThreadLocal.withInitial(ArrayDeque::new);

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "renderAttachment", at = @At("HEAD"), remap = false)
    private static void cgcmoverrider$beforeAttachmentRender(PoseStack poseStack,
                                                             ItemDisplayContext transformType,
                                                             int light, int overlay,
                                                             ItemStack gunItem,
                                                             IAttachment iAttachment,
                                                             ItemStack attachmentItem,
                                                             CallbackInfo ci) {
        boolean[] lod = new boolean[1];
        CGCMOVERRIDER$STATE_STACK.get().push(lod);
        if (!ClientConfig.getEnableRenderFunc()) {
            return;
        }
        ClientAttachmentIndexInstance instance = ClientResourceApi.getClientAttachmentIndexInstance(
                iAttachment.getAttachmentLocation(attachmentItem));
        if (instance == null) {
            return;
        }
        if (transformType.firstPerson()) {
            AttachmentModelObject model = instance.getAttachmentModel();
            if (model != null) {
                ModelRenderHooks.dispatchFirstPersonRenderBefore(model, attachmentItem,
                        poseStack, transformType, light, overlay);
            }
        } else {
            AttachmentModelObject lodModel = instance.getAttachmentModelLod();
            if (lodModel != null && ClientRenderDistance.shouldRenderLod(poseStack)) {
                lod[0] = true;
                ModelRenderHooks.dispatchLodRenderBefore(lodModel, attachmentItem,
                        poseStack, transformType, light, overlay);
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "renderAttachment", at = @At("RETURN"), remap = false)
    private static void cgcmoverrider$afterAttachmentRender(PoseStack poseStack,
                                                            ItemDisplayContext transformType,
                                                            int light, int overlay,
                                                            ItemStack gunItem,
                                                            IAttachment iAttachment,
                                                            ItemStack attachmentItem,
                                                            CallbackInfo ci) {
        ArrayDeque<boolean[]> stack = CGCMOVERRIDER$STATE_STACK.get();
        boolean[] state = stack.isEmpty() ? new boolean[1] : stack.pop();
        if (stack.isEmpty()) {
            CGCMOVERRIDER$STATE_STACK.remove();
        }
        if (!ClientConfig.getEnableRenderFunc()) {
            return;
        }
        ClientAttachmentIndexInstance instance = ClientResourceApi.getClientAttachmentIndexInstance(
                iAttachment.getAttachmentLocation(attachmentItem));
        if (instance == null) {
            return;
        }
        AttachmentModelObject flashlightModel;
        if (transformType.firstPerson()) {
            AttachmentModelObject model = instance.getAttachmentModel();
            flashlightModel = model;
            if (model != null) {
                ModelRenderHooks.dispatchFirstPersonRenderAfter(model, attachmentItem,
                        poseStack, transformType, light, overlay);
            }
        } else if (state[0]) {
            AttachmentModelObject lodModel = instance.getAttachmentModelLod();
            flashlightModel = lodModel;
            if (lodModel != null) {
                ModelRenderHooks.dispatchLodRenderAfter(lodModel, attachmentItem,
                        poseStack, transformType, light, overlay);
            }
        } else {
            flashlightModel = instance.getAttachmentModel();
        }
        if (flashlightModel != null) {
            FlashlightAttachmentRenderer.render(poseStack, transformType, gunItem,
                    iAttachment, attachmentItem, flashlightModel);
        }
    }
}
