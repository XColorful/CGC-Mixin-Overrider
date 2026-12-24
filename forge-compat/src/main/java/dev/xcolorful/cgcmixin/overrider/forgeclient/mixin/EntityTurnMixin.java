package dev.xcolorful.cgcmixin.overrider.forgeclient.mixin;

import dev.xcolorful.cgcmixin.overrider.client.input.ClientActionLockState;
import dev.xcolorful.cgcmixin.overrider.core.action.ActionLockAction;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * F15 客户端视角旋转锁：{@code ROTATE} 锁定时阻止本地玩家鼠标转动（对应上游 {@code MixinEntity}）。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(Entity.class)
public abstract class EntityTurnMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "turn", at = @At("HEAD"), cancellable = true)
    private void cgcmoverrider$blockLockedTurn(double yaw, double pitch, CallbackInfo ci) {
        if (!ClientActionLockState.isLocked(ActionLockAction.ROTATE)) {
            return;
        }
        if ((Object) this == Minecraft.getInstance().player) {
            ci.cancel();
        }
    }
}
