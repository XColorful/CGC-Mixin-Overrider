package dev.xcolorful.cgcmixin.overrider.client.mixin;

import dev.xcolorful.customgun.core.util.InventoryUtils;
import dev.xcolorful.cgcmixin.overrider.client.gui.refit.RefitScreenExtensions;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.animation.screen.RefitScreenTransformState;
import dev.xcolorful.customgun.client.gui.screen.GunRefitScreen;
import dev.xcolorful.customgun.client.gui.screen.refit.AttachmentCategorySlot;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Inventory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * F27 改装界面扩展挂接：在 {@code init}/{@code render}/{@code onClose} 以及安装、卸载按钮
 * 触发前通知 {@link RefitScreenExtensions}（槽位偏移与 F20 涂装入口）。
 * <p>
 * CGC 生产 Jar 中 {@code Screen#init} 与 {@code Screen#onClose} 的重写方法以 SRG 名称
 * {@code m_7856_} / {@code m_7379_} / {@code m_88315_} 存在，因此这里使用 SRG 名称并关闭 remap。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F27 改装界面挂接：目标方法为 SRG 名称，CGC 自定义私有方法保持原名"})
@Mixin(value = GunRefitScreen.class, remap = false)
public abstract class GunRefitScreenExtensionMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "m_7856_", at = @At("TAIL"), remap = false)
    private void cgcmoverrider$onInit(CallbackInfo ci) {
        RefitScreenExtensions.onRefitInit((Screen) (Object) this);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "m_88315_", at = @At("TAIL"), remap = false)
    private void cgcmoverrider$onRender(GuiGraphics graphics, int mouseX, int mouseY,
                                        float partialTick, CallbackInfo ci) {
        RefitScreenExtensions.onRefitRender((Screen) (Object) this, graphics,
                mouseX, mouseY, partialTick);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "_onInstallButtonPress", at = @At("HEAD"), remap = false)
    private void cgcmoverrider$beforeInstall(Button button, LocalPlayer localPlayer,
                                             Inventory inventory, CallbackInfo ci) {
        RefitScreenExtensions.dispatchBeforeRefit((Screen) (Object) this,
                InventoryUtils.getSelectedSlot(inventory), RefitScreenTransformState.get().getCurrentTransformType());
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "_onUnloadButtonPress", at = @At("HEAD"), remap = false)
    private void cgcmoverrider$beforeUnload(LocalPlayer localPlayer, Inventory inventory,
                                            AttachmentCategorySlot button, CallbackInfo ci) {
        RefitScreenExtensions.dispatchBeforeRefit((Screen) (Object) this,
                InventoryUtils.getSelectedSlot(inventory), button.getCategory());
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "m_7379_", at = @At("TAIL"), remap = false)
    private void cgcmoverrider$onClose(CallbackInfo ci) {
        RefitScreenExtensions.onRefitClose((Screen) (Object) this);
    }
}
