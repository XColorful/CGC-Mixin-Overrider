package dev.xcolorful.cgcmixin.overrider.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.xcolorful.cgcmixin.overrider.client.render.surface.SurfaceEngine;
import dev.xcolorful.cgcmixin.overrider.client.render.surface.SurfaceRenderer;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * F21/F17 离屏相机画面接入：主 {@code GameRenderer.render} 进入主关卡前先刷新屏幕画面；
 * 离屏相机渲染期间返回 ScreenCamera 与 Feed 视距（对应上游 {@code MixinGameRenderer}）。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F21 屏幕画面系统：主渲染前调度离屏画面与相机覆盖"})
@Mixin(GameRenderer.class)
public abstract class GameRendererSurfaceMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "render",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/GameRenderer;renderLevel(FJLcom/mojang/blaze3d/vertex/PoseStack;)V"))
    private void cgcmoverrider$beforeRenderLevel(float partialTicks, long nanos,
                                                 boolean renderLevel, CallbackInfo ci) {
        SurfaceEngine.render(partialTicks, nanos);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "getMainCamera", at = @At("HEAD"), cancellable = true)
    private void cgcmoverrider$surfaceCamera(CallbackInfoReturnable<Camera> cir) {
        if (SurfaceRenderer.isCameraView()) {
            cir.setReturnValue(SurfaceRenderer.camera());
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "getRenderDistance", at = @At("HEAD"), cancellable = true)
    private void cgcmoverrider$surfaceDistance(CallbackInfoReturnable<Float> cir) {
        if (SurfaceRenderer.cameraPass()) {
            cir.setReturnValue(SurfaceRenderer.cameraDistance());
        }
    }
}
