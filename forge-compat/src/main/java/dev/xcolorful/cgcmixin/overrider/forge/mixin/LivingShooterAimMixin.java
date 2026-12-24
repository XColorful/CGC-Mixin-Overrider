package dev.xcolorful.cgcmixin.overrider.forge.mixin;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.config.ServerConfig;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtrasNbt;
import dev.xcolorful.customgun.core.api.entity.ShooterProperty;
import dev.xcolorful.customgun.core.entity.shooter.LivingShooterAim;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 服务端 {@code block_aim_while_reloading} 行为开关：换弹期间强制退出瞄准，
 * 防止仅依赖客户端拦截时被异常封包绕过（F11）。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = LivingShooterAim.class, remap = false)
public abstract class LivingShooterAimMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "tickAimingProgress", at = @At("HEAD"), remap = false)
    private void cgcmoverrider$enforceBlockAimWhileReloading(CallbackInfo ci) {
        LivingShooterAspectAccessor accessor = (LivingShooterAspectAccessor) this;
        LivingEntity livingShooter = accessor.cgcmoverrider$getLivingShooter();
        if (!(livingShooter instanceof ServerPlayer)) {
            return;
        }
        ShooterProperty shooterProperty = accessor.cgcmoverrider$getShooterProperty();
        if (!shooterProperty.isAiming || !shooterProperty.reloadStateType.isReloading()) {
            return;
        }
        ItemStack gunItem = shooterProperty.currentGunItem == null ? ItemStack.EMPTY : shooterProperty.currentGunItem.get();
        if (!GunExtrasNbt.shouldBlockAimWhileReloading(gunItem, ServerConfig.getDefaultBlockAimWhileReloading())) {
            return;
        }
        ((LivingShooterAim) (Object) this).aim(false);
    }
}
