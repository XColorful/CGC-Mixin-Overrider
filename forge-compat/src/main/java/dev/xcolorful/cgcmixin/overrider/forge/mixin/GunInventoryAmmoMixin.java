package dev.xcolorful.cgcmixin.overrider.forge.mixin;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunAmmoScopes;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtraAmmoResolver;
import dev.xcolorful.customgun.core.api.entity.ILivingShooter;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.resource.ResourceTag;
import dev.xcolorful.customgun.core.gun.inventory._DefaultGunInventory;
import dev.xcolorful.customgun.core.resource.data.data.GunData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * F03：CGC 默认退弹流程把 {@code GunData#getAmmoLocation()} 替换为当前弹种 ID，
 * 保证切换弹种后卸载/回收到背包的弹药与旧弹种一致。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = _DefaultGunInventory.class, remap = false)
public abstract class GunInventoryAmmoMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "retrieveAmmoFromGun", at = @At("HEAD"), remap = false)
    private static void cgcmoverrider$pushFromGun(IGun iGun, ItemStack gunItem,
                                                  @Nullable ILivingShooter iLivingShooter,
                                                  @Nullable LivingEntity livingShooter,
                                                  CallbackInfo ci) {
        pushForGun(gunItem);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "retrieveAmmoFromGun", at = @At("RETURN"), remap = false)
    private static void cgcmoverrider$popFromGun(IGun iGun, ItemStack gunItem,
                                                 @Nullable ILivingShooter iLivingShooter,
                                                 @Nullable LivingEntity livingShooter,
                                                 CallbackInfo ci) {
        GunAmmoScopes.popAmmoLocation();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "retrieveAmmoToInventory", at = @At("HEAD"), remap = false)
    private static void cgcmoverrider$pushToInventory(IGun iGun, ItemStack gunItem,
                                                      LivingEntity livingShooter, GunData gunData,
                                                      int dropAmmoRemain,
                                                      CallbackInfoReturnable<Integer> cir) {
        pushForGun(gunItem, gunData);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "retrieveAmmoToInventory", at = @At("RETURN"), remap = false)
    private static void cgcmoverrider$popToInventory(IGun iGun, ItemStack gunItem,
                                                     LivingEntity livingShooter, GunData gunData,
                                                     int dropAmmoRemain,
                                                     CallbackInfoReturnable<Integer> cir) {
        GunAmmoScopes.popAmmoLocation();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "dropAmmoToWorld", at = @At("HEAD"), remap = false)
    private static void cgcmoverrider$pushToWorld(IGun iGun, ItemStack gunItem,
                                                  LivingEntity livingShooter, GunData gunData,
                                                  int dropAmmoRemain,
                                                  CallbackInfoReturnable<Integer> cir) {
        pushForGun(gunItem, gunData);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "dropAmmoToWorld", at = @At("RETURN"), remap = false)
    private static void cgcmoverrider$popToWorld(IGun iGun, ItemStack gunItem,
                                                 LivingEntity livingShooter, GunData gunData,
                                                 int dropAmmoRemain,
                                                 CallbackInfoReturnable<Integer> cir) {
        GunAmmoScopes.popAmmoLocation();
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void pushForGun(ItemStack gunItem) {
        pushForGun(gunItem, GunExtraAmmoResolver.getGunData(gunItem));
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void pushForGun(ItemStack gunItem, @Nullable GunData gunData) {
        ResourceLocation ammoLocation = gunData == null ? ResourceTag.NULL_LOCATION
                : GunExtraAmmoResolver.getCurrentAmmoId(gunData, gunItem);
        GunAmmoScopes.pushAmmoLocation(ammoLocation == null ? ResourceTag.NULL_LOCATION : ammoLocation);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Redirect(method = "retrieveAmmoFromGun",
            at = @At(value = "INVOKE",
                    target = "Ldev/xcolorful/customgun/core/resource/data/data/GunData;getAmmoLocation()Lnet/minecraft/resources/ResourceLocation;"),
            remap = false)
    private static ResourceLocation cgcmoverrider$overrideFromGun(GunData gunData) {
        return GunAmmoScopes.peekAmmoLocation(gunData.getAmmoLocation());
    }

    @NeedHumanReview
    @PureAiGenerated
    @Redirect(method = "retrieveAmmoToInventory",
            at = @At(value = "INVOKE",
                    target = "Ldev/xcolorful/customgun/core/resource/data/data/GunData;getAmmoLocation()Lnet/minecraft/resources/ResourceLocation;"),
            remap = false)
    private static ResourceLocation cgcmoverrider$overrideToInventory(GunData gunData) {
        return GunAmmoScopes.peekAmmoLocation(gunData.getAmmoLocation());
    }

    @NeedHumanReview
    @PureAiGenerated
    @Redirect(method = "dropAmmoToWorld",
            at = @At(value = "INVOKE",
                    target = "Ldev/xcolorful/customgun/core/resource/data/data/GunData;getAmmoLocation()Lnet/minecraft/resources/ResourceLocation;"),
            remap = false)
    private static ResourceLocation cgcmoverrider$overrideToWorld(GunData gunData) {
        return GunAmmoScopes.peekAmmoLocation(gunData.getAmmoLocation());
    }
}
