package dev.xcolorful.cgcmixin.overrider.forgeclient.mixin;

import dev.xcolorful.cgcmixin.overrider.client.animation.statemachine.DefaultStateMachineReplacement;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.api.resource.ClientResourceApi;
import dev.xcolorful.customgun.client.resource.assets.display.GunDisplay;
import dev.xcolorful.customgun.client.resource.assets.script.AssetsScript;
import dev.xcolorful.customgun.client.resource.instance.assets.GunDisplayInstance;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * F25 默认状态机替换接入点（对应上游 {@code MixinGunPackLoader} 的默认 Lua 覆盖）：
 * 在 {@link GunDisplayInstance#resetCache()} 解析默认状态机脚本时，
 * 若启用 {@code enableDefaultStateMachineReplacement} 且存在替代脚本，则使用替代脚本构建状态机。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = GunDisplayInstance.class, remap = false)
public abstract class GunDisplayInstanceMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Redirect(method = "resetCache",
            at = @At(value = "INVOKE",
                    target = "Ldev/xcolorful/customgun/client/api/resource/ClientResourceApi;getAssetsScript(Lnet/minecraft/resources/ResourceLocation;)Ldev/xcolorful/customgun/client/resource/assets/script/AssetsScript;"),
            remap = false)
    private static AssetsScript cgcmoverrider$replaceDefaultStateMachine(ResourceLocation scriptLocation) {
        AssetsScript original = ClientResourceApi.getAssetsScript(scriptLocation);
        if (GunDisplay.DEFAULT_SCRIPT_LOCATION.equals(scriptLocation)) {
            AssetsScript replacement = DefaultStateMachineReplacement.resolve(original);
            if (replacement != null) {
                return replacement;
            }
        }
        return original;
    }
}
