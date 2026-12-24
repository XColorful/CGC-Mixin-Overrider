package dev.xcolorful.cgcmixin.overrider.forgeclient.mixin;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.extras.ExtrasLookup;
import dev.xcolorful.customgun.client.api.event.IPrepareRenderGuiEvent;
import dev.xcolorful.customgun.client.api.event.IRenderGuiEvent;
import dev.xcolorful.customgun.client.gui.overlay.gunhud.DefaultGunHud;
import dev.xcolorful.customgun.core.api.item.gun.IGunGetter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * F24：当主手枪械 {@code extras.show_hud=false} 时隐藏 CGC 内置 {@code DefaultGunHud}
 * 的 action bar 消息与归零距离文字（对应上游 {@code MixinGunHudOverlay} 的 HEAD cancel 行为）。
 * 附加弹药、淡出与过热条由 {@code CustomGunHudOverlay} 自行绘制。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = DefaultGunHud.class, remap = false)
public abstract class DefaultGunHudMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "onPrepareRenderGui", at = @At("HEAD"), cancellable = true, remap = false)
    private void cgcmoverrider$hidePrepareRenderGui(IPrepareRenderGuiEvent event, CallbackInfo ci) {
        if (cgcmoverrider$shouldHideGunHud()) {
            ci.cancel();
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "onRenderGui", at = @At("HEAD"), cancellable = true, remap = false)
    private void cgcmoverrider$hideRenderGui(IRenderGuiEvent event, CallbackInfo ci) {
        if (cgcmoverrider$shouldHideGunHud()) {
            ci.cancel();
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @Unique
    private static boolean cgcmoverrider$shouldHideGunHud() {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return false;
        }
        ItemStack stack = player.getMainHandItem();
        if (IGunGetter.fromItemStack(stack) == null) {
            return false;
        }
        return !ExtrasLookup.getGunExtras(stack).showHud();
    }
}
