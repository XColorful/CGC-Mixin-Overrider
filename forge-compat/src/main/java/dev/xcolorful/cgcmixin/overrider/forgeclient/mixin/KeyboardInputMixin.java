package dev.xcolorful.cgcmixin.overrider.forgeclient.mixin;

import dev.xcolorful.cgcmixin.overrider.client.camera.CameraManager;
import dev.xcolorful.cgcmixin.overrider.client.camera.RemoteCameraSession;
import dev.xcolorful.cgcmixin.overrider.client.input.ClientActionLockState;
import dev.xcolorful.cgcmixin.overrider.core.action.ActionLockAction;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.KeyboardInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * F15 客户端移动/跳跃/疾跑输入拦截（对应上游 {@code MixinKeyboardInput} + {@code KeyInputs.onPostInputTick}），
 * 并合并 F17 镜头路径/远程相机的移动锁定。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(KeyboardInput.class)
public abstract class KeyboardInputMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "tick", at = @At("TAIL"))
    private void cgcmoverrider$applyActionLocks(boolean isSneaking, float sneakingSpeedMultiplier, CallbackInfo ci) {
        Input input = (Input) (Object) this;
        boolean cameraMoveLocked = CameraManager.isMoveLocked() || RemoteCameraSession.isMoveLocked();
        if (cameraMoveLocked || ClientActionLockState.isLocked(ActionLockAction.WALK)) {
            input.up = false;
            input.down = false;
            input.left = false;
            input.right = false;
            input.forwardImpulse = 0.0f;
            input.leftImpulse = 0.0f;
        }
        if (cameraMoveLocked || ClientActionLockState.isLocked(ActionLockAction.JUMP)) {
            input.jumping = false;
        }
        if (cameraMoveLocked || ClientActionLockState.isLocked(ActionLockAction.SPRINT)
                || ClientActionLockState.isLocked(ActionLockAction.WALK)) {
            Minecraft mc = Minecraft.getInstance();
            mc.options.keySprint.setDown(false);
            if (mc.player != null) {
                mc.player.setSprinting(false);
            }
        }
    }
}
