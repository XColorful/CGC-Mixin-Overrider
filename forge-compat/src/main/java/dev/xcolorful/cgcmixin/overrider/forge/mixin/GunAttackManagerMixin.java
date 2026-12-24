package dev.xcolorful.cgcmixin.overrider.forge.mixin;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtrasNbt;
import dev.xcolorful.customgun.core.api.entity.ILivingShooter;
import dev.xcolorful.customgun.core.api.entity.ShooterProperty;
import dev.xcolorful.customgun.core.api.entity.ShootState;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.entity.IGunProjectile;
import dev.xcolorful.customgun.core.gun.attack.GunAttackManager;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 在 CGC 子弹散布消费点叠乘 F11 的 Spread/JumpSpread NBT 乘数
 * （对应上游 {@code MixinModernKineticGunScriptAPI#modifySpread}）。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = GunAttackManager.class, remap = false)
public abstract class GunAttackManagerMixin {

    @Unique
    private static @Nullable LivingEntity cgcmoverrider$spreadShooter;
    @Unique
    private static ItemStack cgcmoverrider$spreadGunItem = ItemStack.EMPTY;

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "doBulletSpread", at = @At("HEAD"), remap = false)
    private void cgcmoverrider$captureSpreadContext(ShooterProperty shooterProperty,
                                                    IGun iGun, ItemStack gunItem,
                                                    ILivingShooter iLivingShooter, LivingEntity livingShooter,
                                                    IGunProjectile iGunProjectile,
                                                    net.minecraft.world.entity.projectile.Projectile projectile,
                                                    int bulletId, float xRot, float yRot, float pow, float uncertainty,
                                                    CallbackInfo ci) {
        cgcmoverrider$spreadShooter = livingShooter;
        cgcmoverrider$spreadGunItem = gunItem;
    }

    @NeedHumanReview
    @PureAiGenerated
    @ModifyArg(method = "doBulletSpread",
            at = @At(value = "INVOKE",
                    target = "Ldev/xcolorful/customgun/core/gun/attack/_DefaultGunAttack;doBulletSpread(Lnet/minecraft/world/entity/LivingEntity;Ldev/xcolorful/customgun/core/api/entity/IGunProjectile;Lnet/minecraft/world/entity/projectile/Projectile;FFFF)V"),
            index = 6, remap = false)
    private float cgcmoverrider$modifyDefaultSpread(float uncertainty) {
        return cgcmoverrider$applySpreadModifier(uncertainty);
    }

    @NeedHumanReview
    @PureAiGenerated
    @ModifyArg(method = "doBulletSpread",
            at = @At(value = "INVOKE",
                    target = "Lorg/luaj/vm2/LuaValue;valueOf(F)Lorg/luaj/vm2/LuaValue;"),
            index = 0, remap = false)
    private float cgcmoverrider$modifyScriptSpread(float uncertainty) {
        return cgcmoverrider$applySpreadModifier(uncertainty);
    }

    @Unique
    private static float cgcmoverrider$applySpreadModifier(float uncertainty) {
        LivingEntity shooter = cgcmoverrider$spreadShooter;
        ItemStack gunItem = cgcmoverrider$spreadGunItem;
        if (shooter == null || gunItem == null || gunItem.isEmpty()) {
            return uncertainty;
        }
        ShootState state = ShootState.fromLivingShooter(shooter);
        float modifier = GunExtrasNbt.getSpreadModifier(shooter, gunItem, state);
        if (!shooter.onGround() && !shooter.isSwimming() && !shooter.isFallFlying()
                && !shooter.isPassenger() && !shooter.onClimbable()) {
            modifier *= GunExtrasNbt.getJumpSpreadModifier(shooter, gunItem);
        }
        return uncertainty * modifier;
    }
}
