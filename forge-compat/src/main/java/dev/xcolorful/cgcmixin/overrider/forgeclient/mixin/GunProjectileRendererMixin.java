package dev.xcolorful.cgcmixin.overrider.forgeclient.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.xcolorful.cgcmixin.overrider.client.config.ClientConfig;
import dev.xcolorful.cgcmixin.overrider.client.render.hook.RenderOverrideHooks;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.renderer.entity.GunProjectileRenderer;
import dev.xcolorful.customgun.core.entity.projectile.GunProjectile;
import net.minecraft.client.renderer.MultiBufferSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * F26 弹药实体与曳光弹渲染覆盖接入：允许扩展钩子接管或包裹
 * {@link GunProjectileRenderer#render} 的模型与曳光弹绘制。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = GunProjectileRenderer.class, remap = false)
public abstract class GunProjectileRendererMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "render", at = @At("HEAD"), cancellable = true, remap = false)
    private void cgcmoverrider$beforeProjectileRender(GunProjectile gunProjectile,
                                                      float entityYaw,
                                                      float partialTicks,
                                                      PoseStack poseStack,
                                                      MultiBufferSource buffer,
                                                      int packedLight,
                                                      CallbackInfo ci) {
        if (!ClientConfig.getEnableRenderFunc()) {
            return;
        }
        if (RenderOverrideHooks.dispatchProjectileRenderBefore(gunProjectile, entityYaw, partialTicks,
                poseStack, buffer, packedLight)) {
            ci.cancel();
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "render", at = @At("RETURN"), remap = false)
    private void cgcmoverrider$afterProjectileRender(GunProjectile gunProjectile,
                                                     float entityYaw,
                                                     float partialTicks,
                                                     PoseStack poseStack,
                                                     MultiBufferSource buffer,
                                                     int packedLight,
                                                     CallbackInfo ci) {
        if (!ClientConfig.getEnableRenderFunc()) {
            return;
        }
        RenderOverrideHooks.dispatchProjectileRenderAfter(gunProjectile, entityYaw, partialTicks,
                poseStack, buffer, packedLight);
    }
}
