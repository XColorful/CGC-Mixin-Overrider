package dev.xcolorful.cgcmixin.overrider.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.xcolorful.cgcmixin.overrider.client.render.hook.ModelRenderHooks;
import dev.xcolorful.cgcmixin.overrider.client.render.surface.SurfaceConfig;
import dev.xcolorful.cgcmixin.overrider.client.render.surface.SurfaceCubeAccess;
import dev.xcolorful.cgcmixin.overrider.client.render.surface.SurfaceCubeRenderer;
import dev.xcolorful.cgcmixin.overrider.client.render.surface.SurfaceFace;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.model.bedrock.BedrockCubePerFace;
import dev.xcolorful.customgun.client.model.bedrock.BedrockPolygon;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/**
 * F26/F21 逐面 UV 立方体渲染钩子：编译前/后通知立方体与多边形回调；
 * 若绑定了 F21 屏幕画面面，则以动态面顶点循环替代原编译并补齐后置回调。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = BedrockCubePerFace.class, remap = false)
public abstract class BedrockCubePerFaceMixin implements SurfaceCubeAccess {

    @Shadow
    @Final
    private BedrockPolygon[] polygons;

    @Unique
    private @Nullable Map<BedrockPolygon, SurfaceFace> cgcmoverrider$surfaceFaces;

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void cgcmoverrider$bindSurfaceFaces(List<SurfaceConfig.Face> faces) {
        if (faces == null || faces.isEmpty() || this.polygons == null) {
            this.cgcmoverrider$surfaceFaces = null;
            return;
        }
        Map<BedrockPolygon, SurfaceFace> bindings = new IdentityHashMap<>();
        for (SurfaceConfig.Face definition : faces) {
            int index = SurfaceConfig.faceIndex(definition.face);
            if (index < this.polygons.length) {
                BedrockPolygon polygon = this.polygons[index];
                bindings.put(polygon, new SurfaceFace(definition, polygon));
            }
        }
        this.cgcmoverrider$surfaceFaces = bindings;
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public @Nullable Map<BedrockPolygon, SurfaceFace> cgcmoverrider$surfaceFaces() {
        return this.cgcmoverrider$surfaceFaces;
    }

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
        if (SurfaceCubeRenderer.compile(this.polygons, this.cgcmoverrider$surfaceFaces,
                pose, consumer, light, overlay, red, green, blue, alpha)) {
            if (this.polygons != null) {
                for (BedrockPolygon polygon : this.polygons) {
                    ModelRenderHooks.dispatchPolygonRenderAfter(polygon, pose, light, overlay);
                }
            }
            ModelRenderHooks.dispatchCubeRenderAfter(cube, pose, light, overlay);
            ci.cancel();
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
