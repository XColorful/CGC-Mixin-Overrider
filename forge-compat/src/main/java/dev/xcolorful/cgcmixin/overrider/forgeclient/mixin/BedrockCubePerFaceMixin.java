package dev.xcolorful.cgcmixin.overrider.forgeclient.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.xcolorful.cgcmixin.overrider.client.render.hook.ModelRenderHooks;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.model.bedrock.BedrockCubePerFace;
import dev.xcolorful.customgun.client.model.bedrock.BedrockPolygon;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * F26 逐面 UV 立方体渲染钩子：编译前/后通知立方体与多边形回调。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = BedrockCubePerFace.class, remap = false)
public abstract class BedrockCubePerFaceMixin {

    @Shadow
    @Final
    private BedrockPolygon[] polygons;

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "compile", at = @At("HEAD"), remap = false)
    private void cgcmoverrider$beforeCubeCompile(PoseStack.Pose pose,
                                                 VertexConsumer consumer,
                                                 int light, int overlay,
                                                 float red, float green, float blue, float alpha,
                                                 CallbackInfo ci) {
        BedrockCubePerFace cube = (BedrockCubePerFace) (Object) this;
        ModelRenderHooks.dispatchCubeRenderBefore(cube, pose, light, overlay);
        if (this.polygons != null) {
            for (BedrockPolygon polygon : this.polygons) {
                ModelRenderHooks.dispatchPolygonRenderBefore(polygon, pose, light, overlay);
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "compile", at = @At("RETURN"), remap = false)
    private void cgcmoverrider$afterCubeCompile(PoseStack.Pose pose,
                                                VertexConsumer consumer,
                                                int light, int overlay,
                                                float red, float green, float blue, float alpha,
                                                CallbackInfo ci) {
        BedrockCubePerFace cube = (BedrockCubePerFace) (Object) this;
        if (this.polygons != null) {
            for (BedrockPolygon polygon : this.polygons) {
                ModelRenderHooks.dispatchPolygonRenderAfter(polygon, pose, light, overlay);
            }
        }
        ModelRenderHooks.dispatchCubeRenderAfter(cube, pose, light, overlay);
    }
}
