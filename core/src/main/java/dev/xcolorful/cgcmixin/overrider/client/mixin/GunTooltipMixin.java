package dev.xcolorful.cgcmixin.overrider.client.mixin;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtraAmmoResolver;
import dev.xcolorful.customgun.core.api.item.AmmoProperty;
import dev.xcolorful.customgun.core.api.item.IAmmo;
import dev.xcolorful.customgun.core.api.item.ammo.IAmmoGetter;
import dev.xcolorful.customgun.core.api.item.builder.AmmoBuilder;
import dev.xcolorful.customgun.core.gui.tooltip.gun.GunTooltip;
import dev.xcolorful.customgun.core.init.registry.ModItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * F27 枪械 Tooltip 当前弹种适配（对应上游 {@code MixinClientGunTooltip} 中重建 ammo 物品的逻辑）：
 * {@code GunTooltip.fromItem} 原先固定使用枪械默认弹种，这里改为
 * {@link GunExtraAmmoResolver#getCurrentAmmoLocation(ItemStack)} 解析出的当前弹种，
 * 使弹药名称与弹药 Tooltip 跟随多弹种切换。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = GunTooltip.class, remap = false)
public abstract class GunTooltipMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "fromItem", at = @At("RETURN"), cancellable = true, remap = false)
    private static void cgcmoverrider$useCurrentAmmo(@Nullable ItemStack gunItem,
                                                     CallbackInfoReturnable<GunTooltip> cir) {
        GunTooltip original = cir.getReturnValue();
        if (original == null || gunItem == null) {
            return;
        }
        var currentAmmoLocation = GunExtraAmmoResolver.getCurrentAmmoLocation(gunItem);
        if (currentAmmoLocation == null) {
            return;
        }
        @Nullable IAmmo currentAmmo = IAmmoGetter.fromItemStack(original.ammoItem());
        if (currentAmmo != null && currentAmmoLocation.equals(currentAmmo.getAmmoLocation(original.ammoItem()))) {
            return;
        }
        ItemStack ammoItem = AmmoBuilder.create(ModItems.AMMO.get())
                .setProperty(AmmoProperty.AMMO_LOCATION, ResourceLocation.class, currentAmmoLocation)
                .build();
        cir.setReturnValue(new GunTooltip(original.iGun(), original.gunItem(), ammoItem,
                original.gunLocation()));
    }
}
