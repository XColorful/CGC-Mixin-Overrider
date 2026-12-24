package dev.xcolorful.cgcmixin.overrider.client.mixin;

import dev.xcolorful.cgcmixin.overrider.client.gui.paint.PaintRefitEditor;
import dev.xcolorful.cgcmixin.overrider.client.gui.refit.PaintRefitScreenHost;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.gui.screen.GunRefitScreen;
import dev.xcolorful.customgun.client.gui.screen.NoBackgroundScreen;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;

/**
 * F20 改装界面宿主混入：为 {@link PaintRefitScreenHost} 提供访问 {@code GunRefitScreen}
 * 受保护组件操作的能力，并处理涂装面板指针捕获释放、焦点与界面移除清理
 * （对应上游 {@code MixinGunRefitScreen} 的宿主部分；init/render/close 生命周期仍由 F27
 * {@code GunRefitScreenExtensionMixin} 转发到 {@code PaintEditorEntry}）。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F20 涂装系统：GunRefitScreen 宿主方法、指针捕获释放与移除清理"})
@Mixin(value = GunRefitScreen.class, remap = false)
public abstract class GunRefitScreenPaintMixin extends NoBackgroundScreen implements PaintRefitScreenHost {

    protected GunRefitScreenPaintMixin(Component title) {
        super(title);
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void cgcmoverrider$invalidatePaint() {
        PaintRefitEditor.invalidate((Screen) (Object) this);
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void cgcmoverrider$addPaintWidget(AbstractWidget widget) {
        this.addRenderableWidget(widget);
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void cgcmoverrider$removePaintWidget(AbstractWidget widget) {
        this.removeWidget(widget);
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void cgcmoverrider$rebuildPaintWidgets() {
        this.rebuildWidgets();
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void setFocused(GuiEventListener listener) {
        if (this.getFocused() != listener) {
            super.setFocused(listener);
        }
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (PaintRefitEditor.mouseReleased((Screen) (Object) this, mouseX, mouseY, button)) {
            this.setDragging(false);
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void removed() {
        PaintRefitEditor.onScreenRemoved((Screen) (Object) this);
        super.removed();
    }
}
