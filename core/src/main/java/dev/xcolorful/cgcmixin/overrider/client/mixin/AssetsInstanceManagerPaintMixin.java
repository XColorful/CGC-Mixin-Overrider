package dev.xcolorful.cgcmixin.overrider.client.mixin;

import dev.xcolorful.cgcmixin.overrider.client.render.paint.PaintResources;
import dev.xcolorful.cgcmixin.overrider.client.render.surface.SurfaceResources;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.resource._AssetsInstanceManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * F20 涂装资源生命周期挂接：CGC 在资源重载与数据包同步后重建 {@code _AssetsInstanceManager}
 * 的客户端索引/显示实例，此时同步清理并重建涂装资源（对应上游 {@code MixinClientIndexManager}）。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F20 涂装系统：CGC 客户端资源实例重建时清理/重载涂装表面与配方"})
@Mixin(value = _AssetsInstanceManager.class, remap = false)
public abstract class AssetsInstanceManagerPaintMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "clear", at = @At("HEAD"), remap = false)
    private static void cgcmoverrider$clearPaintResources(CallbackInfo ci) {
        PaintResources.clear();
        SurfaceResources.clear();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "reload", at = @At("TAIL"), remap = false)
    private static void cgcmoverrider$reloadPaintResources(CallbackInfo ci) {
        PaintResources.reload();
        SurfaceResources.reload();
    }
}
