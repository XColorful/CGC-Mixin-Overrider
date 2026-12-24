package dev.xcolorful.cgcmixin.overrider.client.mixin;

import dev.xcolorful.cgcmixin.overrider.client.render.surface.SurfaceRenderer;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * F21 离屏相机画面期间禁用主目标实体描边（描边使用主窗口尺寸，不能作用到较小视口）。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F21 屏幕画面系统：离屏世界 pass 屏蔽实体描边"})
@Mixin(LevelRenderer.class)
public abstract class LevelRendererSurfaceMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "shouldShowEntityOutlines", at = @At("HEAD"), cancellable = true)
    private void cgcmoverrider$surfaceEntityOutlines(CallbackInfoReturnable<Boolean> cir) {
        if (SurfaceRenderer.isWorldPass()) {
            cir.setReturnValue(false);
        }
    }
}
