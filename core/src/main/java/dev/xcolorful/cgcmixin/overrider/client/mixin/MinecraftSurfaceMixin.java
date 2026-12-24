package dev.xcolorful.cgcmixin.overrider.client.mixin;

import com.mojang.blaze3d.pipeline.RenderTarget;
import dev.xcolorful.cgcmixin.overrider.client.render.surface.SurfaceRenderer;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * F21 离屏画面目标重定向：屏幕画面世界/合成阶段 {@code getMainRenderTarget()} 返回对应离屏目标，
 * 并禁用着色器透明以保证离屏 pass 状态完整（对应上游 {@code MixinMinecraft}）。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F21 屏幕画面系统：离屏渲染期间主 RenderTarget 与透明模式重定向"})
@Mixin(Minecraft.class)
public abstract class MinecraftSurfaceMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "getMainRenderTarget", at = @At("HEAD"), cancellable = true)
    private void cgcmoverrider$surfaceMainRenderTarget(CallbackInfoReturnable<RenderTarget> cir) {
        RenderTarget target = SurfaceRenderer.target();
        if (target != null) {
            cir.setReturnValue(target);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "useShaderTransparency", at = @At("HEAD"), cancellable = true)
    private static void cgcmoverrider$surfaceShaderTransparency(CallbackInfoReturnable<Boolean> cir) {
        if (SurfaceRenderer.isRendering()) {
            cir.setReturnValue(false);
        }
    }
}
