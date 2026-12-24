package dev.xcolorful.cgcmixin.overrider.forgeclient.mixin;

import dev.xcolorful.cgcmixin.overrider.client.config.ClientConfig;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.extras.UnderBarrel;
import dev.xcolorful.cgcmixin.overrider.core.underbarrel.GunUnderBarrelResolver;
import dev.xcolorful.customgun.client.model.GunModelObject;
import dev.xcolorful.customgun.client.renderer.model.MuzzleFlashRender;
import dev.xcolorful.customgun.core.api.item.gun.FireSoundType;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * F26 枪口焰渲染覆盖：下挂枪械开启 {@code under_barrel.ignore_silencer} 时忽略消音
 * 对枪口焰的抑制（对应上游 {@code MixinMuzzleFlashRender}）。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = MuzzleFlashRender.class, remap = false)
public abstract class MuzzleFlashRenderMixin {

    @Shadow
    @Final
    private GunModelObject gunModelObject;

    @NeedHumanReview
    @PureAiGenerated
    @Redirect(method = "render",
            at = @At(value = "INVOKE",
                    target = "Ldev/xcolorful/customgun/core/api/item/gun/FireSoundType;isMuzzleFlashSuppressed()Z"),
            remap = false)
    private boolean cgcmoverrider$underBarrelIgnoreSilencer(FireSoundType fireSoundType) {
        boolean suppressed = fireSoundType.isMuzzleFlashSuppressed();
        if (!suppressed || !ClientConfig.getEnableRenderFunc()) {
            return suppressed;
        }
        ItemStack gunItem = this.gunModelObject.getCurrentGunItem();
        if (gunItem == null || gunItem.isEmpty() || !GunUnderBarrelResolver.isUsingUnderBarrel(gunItem)) {
            return suppressed;
        }
        UnderBarrel underBarrel = GunUnderBarrelResolver.getUnderBarrel(gunItem);
        if (underBarrel != null && underBarrel.ignoreSilencer()) {
            return false;
        }
        return suppressed;
    }
}
