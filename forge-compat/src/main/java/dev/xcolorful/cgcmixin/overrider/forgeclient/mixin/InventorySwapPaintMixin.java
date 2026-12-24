package dev.xcolorful.cgcmixin.overrider.forgeclient.mixin;

import dev.xcolorful.cgcmixin.overrider.client.gui.refit.PaintInteractionGuard;
import dev.xcolorful.cgcmixin.overrider.client.input.ClientActionLockState;
import dev.xcolorful.cgcmixin.overrider.core.action.ActionLockAction;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.world.entity.player.Inventory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * F15 客户端滚轮切换快捷栏拦截：{@code INVENTORY} 锁定时禁止 {@code Inventory.swapPaint}。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(Inventory.class)
public abstract class InventorySwapPaintMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "swapPaint", at = @At("HEAD"), cancellable = true)
    private void cgcmoverrider$blockLockedHotbarScroll(double amount, CallbackInfo ci) {
        if (ClientActionLockState.isLocked(ActionLockAction.INVENTORY)
                || PaintInteractionGuard.shouldBlockInventoryInteraction()) {
            ci.cancel();
        }
    }
}
