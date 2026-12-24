package dev.xcolorful.cgcmixin.overrider.forgeclient.mixin;

import dev.xcolorful.cgcmixin.overrider.client.model.CoplanarFaceSeparation;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.api.resource.ClientResourceApi;
import dev.xcolorful.customgun.client.resource.assets.model.BedrockModel;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * F26 共面分离接入点：CGC 所有枪械/配件/弹药/方块模型都经
 * {@code ClientResourceApi.getBedrockModel} 取得共享 POJO，在返回时按配置命名空间做一次分离。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = ClientResourceApi.class, remap = false)
public abstract class ClientResourceApiMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "getBedrockModel", at = @At("RETURN"), remap = false)
    private static void cgcmoverrider$separateCoplanarFaces(ResourceLocation bedrockModelLocation,
                                                            CallbackInfoReturnable<BedrockModel> cir) {
        CoplanarFaceSeparation.separateOnce(bedrockModelLocation, cir.getReturnValue());
    }
}
