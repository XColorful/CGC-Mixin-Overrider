package dev.xcolorful.cgcmixin.overrider.forgeclient.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.xcolorful.cgcmixin.overrider.client.render.BeamRendererOverride;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.model.bedrock.BedrockPart;
import dev.xcolorful.customgun.client.renderer.model.BeamRender;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/**
 * F26 高级光束渲染覆盖：开启配置时由 {@link BeamRendererOverride} 接管 CGC {@code BeamRender.render}。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = BeamRender.class, remap = false)
public abstract class BeamRenderMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "render", at = @At("HEAD"), cancellable = true, remap = false)
    private static void cgcmoverrider$advancedBeamRender(PoseStack poseStack,
                                                         ItemDisplayContext transformType,
                                                         List<BedrockPart> path,
                                                         ItemStack pojoItem,
                                                         CallbackInfo ci) {
        if (BeamRendererOverride.render(poseStack, transformType, path, pojoItem)) {
            ci.cancel();
        }
    }
}
