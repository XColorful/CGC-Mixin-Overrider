package dev.xcolorful.cgcmixin.overrider.forge.mixin;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.event.OverriderEventBus;
import dev.xcolorful.cgcmixin.overrider.core.state.LivingEntityCrawlSetEvent;
import dev.xcolorful.customgun.core.entity.shooter.LivingShooterProne;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 监听 CGC 趴下状态写入 {@code _setPronePose}，仅在实际变化时于服务端发布
 * {@link LivingEntityCrawlSetEvent}（对应上游 {@code MixinLivingEntityCrawl} 对 TaCZ {@code setCrawling} 的注入）。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = LivingShooterProne.class, remap = false)
public abstract class LivingShooterProneMixin {

    @Shadow
    private boolean isProne;

    @Unique
    private boolean cgcmoverrider$previousProne;

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "_setPronePose", at = @At("HEAD"), remap = false)
    private void cgcmoverrider$capturePreviousProne(boolean isProne, CallbackInfo ci) {
        this.cgcmoverrider$previousProne = this.isProne;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "_setPronePose", at = @At("TAIL"), remap = false)
    private void cgcmoverrider$onProneChanged(boolean isProne, CallbackInfo ci) {
        if (this.cgcmoverrider$previousProne == this.isProne) {
            return;
        }
        LivingEntity livingShooter = ((LivingShooterAspectAccessor) this).cgcmoverrider$getLivingShooter();
        if (livingShooter.level().isClientSide()) {
            return;
        }
        OverriderEventBus.post(new LivingEntityCrawlSetEvent(livingShooter, this.isProne));
    }
}
