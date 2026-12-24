package dev.xcolorful.cgcmixin.overrider.forgeclient.mixin;

import dev.xcolorful.cgcmixin.overrider.client.config.RuntimeConfig;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtrasNbt;
import dev.xcolorful.customgun.client.api.entity.LocalShooterProperty;
import dev.xcolorful.customgun.client.entity.shooter.LocalShooterAim;
import dev.xcolorful.customgun.core.api.entity.ILivingShooter;
import dev.xcolorful.customgun.core.api.entity.shooter.ILivingShooterGetter;
import dev.xcolorful.customgun.core.api.item.gun.IGunGetter;
import dev.xcolorful.customgun.core.network.message.shooter.C2SMessageShooterAim;
import dev.xcolorful.customgun.core.util.SendUtils;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 客户端 {@code block_aim_while_reloading} 行为开关（F11，对应上游 {@code MixinLocalPlayerAim}）。
 * 换弹期间若正在瞄准则清空本地瞄准并通知服务端。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = LocalShooterAim.class, remap = false)
public abstract class LocalShooterAimMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "tickAimingProgress", at = @At("HEAD"), remap = false)
    private void cgcmoverrider$blockAimWhileReloading(CallbackInfo ci) {
        LocalShooterAspectAccessor accessor = (LocalShooterAspectAccessor) this;
        LocalPlayer player = accessor.cgcmoverrider$getLocalShooter();
        ItemStack gunItem = player.getMainHandItem();
        if (IGunGetter.fromItemStack(gunItem) == null) {
            return;
        }
        if (!GunExtrasNbt.shouldBlockAimWhileReloading(gunItem, RuntimeConfig.getDefaultBlockAimWhileReloading())) {
            return;
        }
        ILivingShooter livingShooter = ILivingShooterGetter.cgc$fromLivingEntity(player);
        if (!livingShooter.cgc$getSynReloadState().getStateType().isReloading()) {
            return;
        }
        LocalShooterProperty property = accessor.cgcmoverrider$getLocalShooterProperty();
        if (property.clientIsAiming) {
            property.clientIsAiming = false;
            SendUtils.sendMessageToServer(new C2SMessageShooterAim(false));
        }
    }
}
