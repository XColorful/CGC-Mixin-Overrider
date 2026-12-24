package dev.xcolorful.cgcmixin.overrider.forgeclient.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.xcolorful.cgcmixin.overrider.client.render.hook.ModelRenderHooks;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.model.bake.BakeDirtyTracker;
import dev.xcolorful.customgun.client.model.bake.DiscardVertexConsumer;
import dev.xcolorful.customgun.client.model.bedrock.BedrockPart;
import net.minecraft.world.item.ItemDisplayContext;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * F26 基岩部件渲染钩子：在即时遍历、静态烘焙状态段与几何段调用 {@link ModelRenderHooks} 部件回调。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = BedrockPart.class, remap = false)
public abstract class BedrockPartMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "render", at = @At("HEAD"), cancellable = true, remap = false)
    private void cgcmoverrider$beforePartRender(PoseStack poseStack,
                                                ItemDisplayContext transformType,
                                                VertexConsumer consumer,
                                                int light, int overlay,
                                                float red, float green, float blue, float alpha,
                                                CallbackInfo ci) {
        if (ModelRenderHooks.dispatchPartRenderBefore((BedrockPart) (Object) this,
                poseStack, transformType, light, overlay)) {
            ci.cancel();
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "render", at = @At("RETURN"), remap = false)
    private void cgcmoverrider$afterPartRender(PoseStack poseStack,
                                               ItemDisplayContext transformType,
                                               VertexConsumer consumer,
                                               int light, int overlay,
                                               float red, float green, float blue, float alpha,
                                               CallbackInfo ci) {
        ModelRenderHooks.dispatchPartRenderAfter((BedrockPart) (Object) this,
                poseStack, transformType, light, overlay);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "renderStatus", at = @At("HEAD"), remap = false)
    private void cgcmoverrider$beforePartStatus(PoseStack poseStack,
                                                ItemDisplayContext transformType,
                                                int light, int overlay,
                                                DiscardVertexConsumer discard,
                                                @Nullable BakeDirtyTracker tracker,
                                                CallbackInfoReturnable<Long> cir) {
        ModelRenderHooks.dispatchPartStatusBefore((BedrockPart) (Object) this,
                poseStack, transformType, light, overlay);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "renderStatus", at = @At("RETURN"), remap = false)
    private void cgcmoverrider$afterPartStatus(PoseStack poseStack,
                                               ItemDisplayContext transformType,
                                               int light, int overlay,
                                               DiscardVertexConsumer discard,
                                               @Nullable BakeDirtyTracker tracker,
                                               CallbackInfoReturnable<Long> cir) {
        ModelRenderHooks.dispatchPartStatusAfter((BedrockPart) (Object) this,
                poseStack, transformType, light, overlay);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "renderGeometry", at = @At("HEAD"), remap = false)
    private void cgcmoverrider$beforePartGeometry(PoseStack poseStack,
                                                  ItemDisplayContext transformType,
                                                  VertexConsumer consumer,
                                                  int light, int overlay,
                                                  float red, float green, float blue, float alpha,
                                                  CallbackInfo ci) {
        ModelRenderHooks.dispatchPartGeometryBefore((BedrockPart) (Object) this,
                poseStack, transformType, light, overlay);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "renderGeometry", at = @At("RETURN"), remap = false)
    private void cgcmoverrider$afterPartGeometry(PoseStack poseStack,
                                                 ItemDisplayContext transformType,
                                                 VertexConsumer consumer,
                                                 int light, int overlay,
                                                 float red, float green, float blue, float alpha,
                                                 CallbackInfo ci) {
        ModelRenderHooks.dispatchPartGeometryAfter((BedrockPart) (Object) this,
                poseStack, transformType, light, overlay);
    }
}
