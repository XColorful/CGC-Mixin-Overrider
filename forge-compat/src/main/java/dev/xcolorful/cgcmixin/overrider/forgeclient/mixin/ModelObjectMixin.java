package dev.xcolorful.cgcmixin.overrider.forgeclient.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.xcolorful.cgcmixin.overrider.client.render.hook.ModelRenderHooks;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.model.ModelObject;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.item.ItemDisplayContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * F26 模型渲染钩子接入：所有 {@link ModelObject} 子类经 {@code super_render} 或直接渲染时
 * 触发 {@link ModelRenderHooks} 的模型级前后回调。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = ModelObject.class, remap = false)
public abstract class ModelObjectMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "render", at = @At("HEAD"), cancellable = true, remap = false)
    private void cgcmoverrider$beforeModelRender(PoseStack matrixStack,
                                                 ItemDisplayContext transformType,
                                                 RenderType renderType,
                                                 int light, int overlay,
                                                 float red, float green, float blue, float alpha,
                                                 CallbackInfo ci) {
        if (ModelRenderHooks.dispatchModelRenderBefore((ModelObject) (Object) this,
                matrixStack, transformType, light, overlay)) {
            ci.cancel();
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "render", at = @At("RETURN"), remap = false)
    private void cgcmoverrider$afterModelRender(PoseStack matrixStack,
                                                ItemDisplayContext transformType,
                                                RenderType renderType,
                                                int light, int overlay,
                                                float red, float green, float blue, float alpha,
                                                CallbackInfo ci) {
        ModelRenderHooks.dispatchModelRenderAfter((ModelObject) (Object) this,
                matrixStack, transformType, light, overlay);
    }
}
