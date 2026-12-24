package dev.xcolorful.cgcmixin.overrider.forge.mixin;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.durability.GunDurabilityManager;
import dev.xcolorful.customgun.core.api.entity.ILivingShooter;
import dev.xcolorful.customgun.core.api.gun.attack.IGunAttackRuntime;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.gun.attack._DefaultGunFire;
import dev.xcolorful.customgun.core.resource.data.data.GunData;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Supplier;

/**
 * 在 CGC 默认开火流程入口拦截已损坏的枪械，避免连发后续子弹继续扣弹/生成子弹。
 * <p>
 * {@code ShooterFireEvent} 已在每次开火前拦截，但连发中间某一发导致损坏后，后续连发轮次仍需在此
 * 返回 {@code ERROR} 终止 {@code CycledEvent}（对应上游 {@code shootOnce} 返回 false）。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = _DefaultGunFire.class, remap = false)
public abstract class DefaultGunFireMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "doGunFire", at = @At("HEAD"), cancellable = true, remap = false)
    private static void cgcmoverrider$blockBrokenGun(IGunAttackRuntime.GunFirePropertyCache context,
                                                     IGun iGun, ItemStack gunItem,
                                                     ILivingShooter iLivingShooter, LivingEntity livingShooter,
                                                     Supplier<Float> pitch, Supplier<Float> yaw,
                                                     GunData gunData,
                                                     CallbackInfoReturnable<IGunAttackRuntime.GunFireResult> cir) {
        if (!GunDurabilityManager.isNotBroken(gunItem)) {
            cir.setReturnValue(IGunAttackRuntime.GunFireResult.ERROR);
        }
    }
}
