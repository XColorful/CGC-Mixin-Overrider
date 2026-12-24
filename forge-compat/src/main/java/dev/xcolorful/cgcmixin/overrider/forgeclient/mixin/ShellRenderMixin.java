package dev.xcolorful.cgcmixin.overrider.forgeclient.mixin;

import dev.xcolorful.cgcmixin.overrider.client.config.ClientConfig;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtraAmmoResolver;
import dev.xcolorful.customgun.client.model.GunModelObject;
import dev.xcolorful.customgun.client.renderer.model.ShellRender;
import dev.xcolorful.customgun.core.resource.data.data.GunData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * F26 弹壳渲染覆盖：抛壳模型按当前弹种（{@code Extras.ExtraAmmo} / 基础覆盖）选择，
 * 对应上游 {@code MixinShellRender#hookGetAmmoId}。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = ShellRender.class, remap = false)
public abstract class ShellRenderMixin {

    @Shadow
    @Final
    private GunModelObject gunModelObject;

    @NeedHumanReview
    @PureAiGenerated
    @Redirect(method = "render",
            at = @At(value = "INVOKE",
                    target = "Ldev/xcolorful/customgun/core/resource/data/data/GunData;getAmmoLocation()Lnet/minecraft/resources/ResourceLocation;"),
            remap = false)
    private ResourceLocation cgcmoverrider$currentAmmoLocation(GunData gunData) {
        ResourceLocation original = gunData.getAmmoLocation();
        if (!ClientConfig.getEnableRenderFunc()) {
            return original;
        }
        ItemStack gunItem = this.gunModelObject.getCurrentGunItem();
        @Nullable ResourceLocation current = GunExtraAmmoResolver.getCurrentAmmoId(gunData, gunItem);
        return current != null ? current : original;
    }
}
