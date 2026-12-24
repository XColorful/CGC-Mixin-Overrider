package dev.xcolorful.cgcmixin.overrider.forgeclient.mixin;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtrasNbt;
import dev.xcolorful.customgun.client.renderer.item.gun.GunCameraHelper;
import dev.xcolorful.customgun.core.api.entity.ILivingShooter;
import dev.xcolorful.customgun.core.api.entity.ShootState;
import dev.xcolorful.customgun.core.api.entity.shooter.modifier.ShooterGunModifierCache;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.gun.modifier.IGunModifierHolder;
import dev.xcolorful.customgun.core.api.item.gun.modifier.IRecoilDataModifier;
import dev.xcolorful.customgun.core.resource.data.data.GunData;
import dev.xcolorful.customgun.core.resource.data.data.gun._RecoilData;
import dev.xcolorful.customgun.core.resource.data.data.gun.recoil._RecoilEntryData;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/**
 * 在 CGC 相机后坐力初始化处叠乘 F11 的 Recoil NBT 乘数（对应上游 {@code MixinCameraSetupEvent}）。
 * 按当前 {@link ShootState} 读取对应状态键（缺失时回退 {@code All}），复制并缩放后坐力关键帧范围。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = GunCameraHelper.Addon.class, remap = false)
public abstract class GunCameraHelperMixin {

    @Unique
    private static @Nullable LivingEntity cgcmoverrider$recoilShooter;
    @Unique
    private static ItemStack cgcmoverrider$recoilGunItem = ItemStack.EMPTY;
    @Unique
    private static float cgcmoverrider$recoilModifier = 1.0f;

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "_initCameraRecoil", at = @At("HEAD"), remap = false)
    private void cgcmoverrider$captureRecoilContext(ShooterGunModifierCache shooterGunModifierCache,
                                                    ILivingShooter iLivingShooter, LivingEntity livingShooter,
                                                    IGun iGun, ItemStack gunItem,
                                                    LocalPlayer localPlayer,
                                                    GunData gunData,
                                                    CallbackInfo ci) {
        cgcmoverrider$recoilShooter = livingShooter;
        cgcmoverrider$recoilGunItem = gunItem;
        ShootState state = ShootState.fromLivingShooter(iLivingShooter, livingShooter);
        cgcmoverrider$recoilModifier = GunExtrasNbt.getRecoilModifier(livingShooter, gunItem, state);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Redirect(method = "_initCameraRecoil",
            at = @At(value = "INVOKE",
                    target = "Ldev/xcolorful/customgun/core/api/item/gun/modifier/IRecoilDataModifier;getValue(Ldev/xcolorful/customgun/core/api/entity/shooter/modifier/ShooterGunModifierCache;Ldev/xcolorful/customgun/core/api/item/gun/modifier/IGunModifierHolder;)Ldev/xcolorful/customgun/core/resource/data/data/gun/_RecoilData;"),
            remap = false)
    private static _RecoilData cgcmoverrider$scaleCacheRecoil(ShooterGunModifierCache cache, IGunModifierHolder modifierType) {
        return cgcmoverrider$scaleRecoilData(IRecoilDataModifier.getValue(cache, modifierType));
    }

    @NeedHumanReview
    @PureAiGenerated
    @Redirect(method = "_initCameraRecoil",
            at = @At(value = "INVOKE",
                    target = "Ldev/xcolorful/customgun/core/resource/data/data/GunData;getRecoilData()Ldev/xcolorful/customgun/core/resource/data/data/gun/_RecoilData;"),
            remap = false)
    private static _RecoilData cgcmoverrider$scaleGunRecoil(GunData gunData) {
        return cgcmoverrider$scaleRecoilData(gunData.getRecoilData());
    }

    @Unique
    private static @Nullable _RecoilData cgcmoverrider$scaleRecoilData(@Nullable _RecoilData data) {
        float modifier = cgcmoverrider$recoilModifier;
        if (data == null || modifier == 1.0f || !(modifier > 0.0f) || !Float.isFinite(modifier)) {
            return data;
        }
        if (data.getPitchRecoils() == null || data.getYawRecoils() == null) {
            return data;
        }
        _RecoilData copy = data.copy();
        cgcmoverrider$scaleEntries(copy.getPitchRecoils(), modifier);
        cgcmoverrider$scaleEntries(copy.getYawRecoils(), modifier);
        return copy;
    }

    @Unique
    private static void cgcmoverrider$scaleEntries(@Nullable List<_RecoilEntryData> entries, float modifier) {
        if (entries == null) {
            return;
        }
        for (_RecoilEntryData entry : entries) {
            float[] range = entry.getRange();
            if (range != null && range.length >= 2) {
                range[0] *= modifier;
                range[1] *= modifier;
            }
        }
    }
}
