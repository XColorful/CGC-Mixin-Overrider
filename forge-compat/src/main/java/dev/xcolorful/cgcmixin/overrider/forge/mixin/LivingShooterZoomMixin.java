package dev.xcolorful.cgcmixin.overrider.forge.mixin;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.event.OverriderEventBus;
import dev.xcolorful.cgcmixin.overrider.core.state.LivingEntityZoomSetEvent;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.entity.shooter.LivingShooterZoom;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 在 CGC 服务端写入瞄具倍率索引 {@code AttachmentNBTAccessor#setScopeViewIndex} 前发布可取消的
 * {@link LivingEntityZoomSetEvent}（对应上游 {@code MixinLivingEntityAim} 对 TaCZ {@code setZoomNumberToTag} 的拦截）。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = LivingShooterZoom.class, remap = false)
public abstract class LivingShooterZoomMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "_doZoom",
            at = @At(value = "INVOKE",
                    target = "Ldev/xcolorful/customgun/core/api/item/attachment/AttachmentNBTAccessor;setScopeViewIndex(Lnet/minecraft/nbt/CompoundTag;I)V"),
            cancellable = true, remap = false)
    private void cgcmoverrider$onZoomSet(IGun iGun, ItemStack gunItem,
                                         int fromScopeViewIndex, int toScopeViewIndex,
                                         CallbackInfo ci) {
        LivingEntity livingShooter = ((LivingShooterAspectAccessor) this).cgcmoverrider$getLivingShooter();
        LivingEntityZoomSetEvent event = OverriderEventBus.post(
                new LivingEntityZoomSetEvent(livingShooter, toScopeViewIndex));
        if (event.isCanceled()) {
            ci.cancel();
        }
    }
}
