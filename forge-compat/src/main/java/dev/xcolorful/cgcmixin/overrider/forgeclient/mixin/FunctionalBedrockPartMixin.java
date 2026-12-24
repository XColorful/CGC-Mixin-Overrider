package dev.xcolorful.cgcmixin.overrider.forgeclient.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.xcolorful.cgcmixin.overrider.client.render.hook.ModelRenderHooks;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.model.bake.BakeDirtyTracker;
import dev.xcolorful.customgun.client.model.bake.DiscardVertexConsumer;
import dev.xcolorful.customgun.client.model.bedrock.BedrockPart;
import dev.xcolorful.customgun.client.model.bedrock.FunctionalBedrockPart;
import net.minecraft.world.item.ItemDisplayContext;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * F26 功能性部件渲染钩子：{@link FunctionalBedrockPart} 重写了父类渲染方法，需单独转发钩子。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = FunctionalBedrockPart.class, remap = false)
public abstract class FunctionalBedrockPartMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "render", at = @At("HEAD"), cancellable = true, remap = false)
    private void cgcmoverrider$beforeFunctionalRender(PoseStack poseStack,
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
    private void cgcmoverrider$afterFunctionalRender(PoseStack poseStack,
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
    private void cgcmoverrider$beforeFunctionalStatus(PoseStack poseStack,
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
    private void cgcmoverrider$afterFunctionalStatus(PoseStack poseStack,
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
    private void cgcmoverrider$beforeFunctionalGeometry(PoseStack poseStack,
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
    private void cgcmoverrider$afterFunctionalGeometry(PoseStack poseStack,
                                                       ItemDisplayContext transformType,
                                                       VertexConsumer consumer,
                                                       int light, int overlay,
                                                       float red, float green, float blue, float alpha,
                                                       CallbackInfo ci) {
        ModelRenderHooks.dispatchPartGeometryAfter((BedrockPart) (Object) this,
                poseStack, transformType, light, overlay);
    }
}
