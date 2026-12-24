package dev.xcolorful.cgcmixin.overrider.forgeclient.mixin;

import dev.xcolorful.cgcmixin.overrider.client.gui.refit.PaintInteractionGuard;
import dev.xcolorful.cgcmixin.overrider.client.input.ClientActionLockState;
import dev.xcolorful.cgcmixin.overrider.core.action.ActionLockAction;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * F15 客户端背包/丢弃按键释放（对应上游 {@code MixinMinecraft#handleKeybinds} 与 {@code KeyInputs.onHandleKeybinds}）。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(Minecraft.class)
public abstract class MinecraftKeybindMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "handleKeybinds", at = @At("HEAD"))
    private void cgcmoverrider$releaseLockedKeybinds(CallbackInfo ci) {
        Minecraft mc = (Minecraft) (Object) this;
        Options options = mc.options;
        if (ClientActionLockState.isLocked(ActionLockAction.INVENTORY)
                || PaintInteractionGuard.shouldBlockInventoryInteraction()) {
            release(options.keyInventory);
            release(options.keyPickItem);
            release(options.keySwapOffhand);
            for (KeyMapping key : options.keyHotbarSlots) {
                release(key);
            }
        }
        if (ClientActionLockState.isLocked(ActionLockAction.DROP)) {
            release(options.keyDrop);
        }
    }

    private static void release(KeyMapping key) {
        key.setDown(false);
        while (key.consumeClick()) {
            // 清空普通按键点击计数，避免下一 tick 的 consumeClick() 仍触发原版逻辑
        }
    }
}
