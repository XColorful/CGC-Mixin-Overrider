package dev.xcolorful.cgcmixin.overrider.forge.mixin;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtrasNbt;
import dev.xcolorful.customgun.core.api.entity.ShooterProperty;
import dev.xcolorful.customgun.core.entity.shooter.LivingShooterDraw;
import dev.xcolorful.customgun.core.resource.data.data.GunData;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 在 CGC 服务端切枪冷却/收枪时长计算中叠乘 F11 {@code DrawSpeedModifier}
 * （对应上游 {@code MixinLivingEntityDrawGun}）。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = LivingShooterDraw.class, remap = false)
public abstract class LivingShooterDrawMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Redirect(method = "_calculatePutAwayTime",
            at = @At(value = "INVOKE",
                    target = "Ldev/xcolorful/customgun/core/resource/data/data/GunData;getPutAwayTime()F"),
            remap = false)
    private float cgcmoverrider$modifyPutAwayTime(GunData gunData) {
        LivingShooterAspectAccessor accessor = (LivingShooterAspectAccessor) this;
        ShooterProperty shooterProperty = accessor.cgcmoverrider$getShooterProperty();
        ItemStack gunItem = shooterProperty.currentGunItem == null ? ItemStack.EMPTY : shooterProperty.currentGunItem.get();
        return gunData.getPutAwayTime() * GunExtrasNbt.getDrawTimeModifier(accessor.cgcmoverrider$getLivingShooter(), gunItem);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Redirect(method = "getDrawCooldown",
            at = @At(value = "INVOKE",
                    target = "Ldev/xcolorful/customgun/core/resource/data/data/GunData;getDrawTime()F"),
            remap = false)
    private float cgcmoverrider$modifyDrawTime(GunData gunData) {
        LivingShooterAspectAccessor accessor = (LivingShooterAspectAccessor) this;
        ShooterProperty shooterProperty = accessor.cgcmoverrider$getShooterProperty();
        ItemStack gunItem = shooterProperty.currentGunItem == null ? ItemStack.EMPTY : shooterProperty.currentGunItem.get();
        return gunData.getDrawTime() * GunExtrasNbt.getDrawTimeModifier(accessor.cgcmoverrider$getLivingShooter(), gunItem);
    }
}
