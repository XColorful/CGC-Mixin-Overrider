package dev.xcolorful.cgcmixin.overrider.forgeclient.mixin;

import dev.xcolorful.cgcmixin.overrider.client.camera.CameraManager;
import dev.xcolorful.cgcmixin.overrider.client.camera.MissileCameraController;
import dev.xcolorful.cgcmixin.overrider.client.camera.RemoteCameraSession;
import dev.xcolorful.cgcmixin.overrider.client.input.ClientActionLockState;
import dev.xcolorful.cgcmixin.overrider.client.rotation.RotationController;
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
 * F15 客户端视角旋转锁与 F16 旋转限制：{@code ROTATE} 锁定时阻止本地玩家鼠标转动（对应上游 {@code MixinEntity}），
 * 否则交由 {@link RotationController} 应用旋转范围限制或强制转向。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(Entity.class)
public abstract class EntityTurnMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "turn", at = @At("HEAD"), cancellable = true)
    private void cgcmoverrider$blockLockedTurn(double yaw, double pitch, CallbackInfo ci) {
        if ((Object) this != Minecraft.getInstance().player) {
            return;
        }
        if (MissileCameraController.isActive()) {
            MissileCameraController.turn(yaw, pitch);
            ci.cancel();
            return;
        }
        if (ClientActionLockState.isLocked(ActionLockAction.ROTATE)
                || CameraManager.isRotateLocked()
                || RemoteCameraSession.isRotateLocked()) {
            ci.cancel();
            return;
        }
        Entity entity = (Entity) (Object) this;
        if (RotationController.turn(entity, yaw, pitch)) {
            ci.cancel();
        }
    }
}
