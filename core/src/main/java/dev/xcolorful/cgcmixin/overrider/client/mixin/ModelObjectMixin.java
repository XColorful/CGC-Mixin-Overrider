package dev.xcolorful.cgcmixin.overrider.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.xcolorful.cgcmixin.overrider.client.render.hook.ModelRenderHooks;
import dev.xcolorful.cgcmixin.overrider.client.render.surface.ModelTargets;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.model.ModelObject;
import dev.xcolorful.customgun.client.model.bake.StaticBake;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.item.ItemDisplayContext;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * F26/F21 模型渲染钩子接入：所有 {@link ModelObject} 子类经 {@code super_render} 或直接渲染时
 * 触发 {@link ModelRenderHooks} 的模型级前后回调；含活跃屏幕画面面的模型禁用 CGC 静态烘焙。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = ModelObject.class, remap = false)
public abstract class ModelObjectMixin {

    @Unique
    private final ThreadLocal<@Nullable ModelObject> cgcmoverrider$currentModel = new ThreadLocal<>();

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "render", at = @At("HEAD"), cancellable = true, remap = false)
    private void cgcmoverrider$beforeModelRender(PoseStack matrixStack,
                                                 ItemDisplayContext transformType,
                                                 RenderType renderType,
                                                 int light, int overlay,
                                                 float red, float green, float blue, float alpha,
                                                 CallbackInfo ci) {
        ModelObject self = (ModelObject) (Object) this;
        this.cgcmoverrider$currentModel.set(self);
        if (ModelRenderHooks.dispatchModelRenderBefore(self,
                matrixStack, transformType, light, overlay)) {
            this.cgcmoverrider$currentModel.remove();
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
        ModelObject self = (ModelObject) (Object) this;
        this.cgcmoverrider$currentModel.remove();
        ModelRenderHooks.dispatchModelRenderAfter(self,
                matrixStack, transformType, light, overlay);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Redirect(method = "render",
            at = @At(value = "INVOKE",
                    target = "Ldev/xcolorful/customgun/client/model/bake/StaticBake;eligible()Z"),
            remap = false)
    private boolean cgcmoverrider$disableStaticBakeForSurfaceFaces() {
        if (!StaticBake.eligible()) {
            return false;
        }
        ModelObject model = this.cgcmoverrider$currentModel.get();
        return model == null || !ModelTargets.shouldDisableBake(model);
    }
}
