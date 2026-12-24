package dev.xcolorful.cgcmixin.overrider.forgeclient.mixin;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtrasNbt;
import dev.xcolorful.customgun.client.entity.shooter.LocalShooterBolt;
import dev.xcolorful.customgun.client.input.shooter.ShootKey;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * {@code only_bolt_on_release} 行为开关（F11，对应上游 {@code MixinLocalPlayerBolt}）：
 * 按住开火键期间禁止自动拉栓。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = LocalShooterBolt.class, remap = false)
public abstract class LocalShooterBoltMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "canAutoBolt", at = @At("HEAD"), cancellable = true, remap = false)
    private void cgcmoverrider$onlyBoltOnRelease(CallbackInfoReturnable<Boolean> cir) {
        LocalShooterAspectAccessor accessor = (LocalShooterAspectAccessor) this;
        LocalPlayer player = accessor.cgcmoverrider$getLocalShooter();
        if (!GunExtrasNbt.shouldOnlyBoltOnRelease(player.getMainHandItem())) {
            return;
        }
        if (ShootKey.get().getKeyMapping().get().isDown()) {
            cir.setReturnValue(false);
        }
    }
}
