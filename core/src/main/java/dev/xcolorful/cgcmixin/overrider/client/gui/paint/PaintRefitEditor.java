package dev.xcolorful.cgcmixin.overrider.client.gui.paint;

import dev.xcolorful.cgcmixin.overrider.client.gui.refit.PaintRefitScreenHost;
import dev.xcolorful.cgcmixin.overrider.client.gui.refit.RefitScreenExtensions;
import dev.xcolorful.customgun.core.api.item.attachment.AttachmentCategory;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.item.ItemStack;

/**
 * F20 涂装编辑器改装界面入口实现：注册到 F27 {@link RefitScreenExtensions.PaintEditorEntry}，
 * 转发改装界面的 init/render/beforeRefit/close 回调到 {@link PaintEditorController}。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F20 涂装系统：F27 PaintEditorEntry 的具体实现，并暴露出指针释放与界面移除钩子"})
public final class PaintRefitEditor implements RefitScreenExtensions.PaintEditorEntry {

    private static final java.util.List<PaintRefitEditor> EDITORS =
            new java.util.concurrent.CopyOnWriteArrayList<>();

    private Screen activeScreen;
    private PaintEditorController controller;

    public PaintRefitEditor() {
        EDITORS.add(this);
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void onRefitInit(Screen screen, ItemStack gunItem) {
        if (!(screen instanceof PaintRefitScreenHost host)) {
            return;
        }
        if (this.activeScreen != screen || this.controller == null) {
            this.activeScreen = screen;
            this.controller = new PaintEditorController(screen, host);
        }
        this.controller.initialize();
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void onRefitRender(Screen screen, GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if (this.controller != null && this.activeScreen == screen) {
            this.controller.validate();
        }
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void beforeRefit(Screen screen, int gunSlot, AttachmentCategory category) {
        if (this.controller != null && this.activeScreen == screen) {
            this.controller.invalidateIfModule(gunSlot, category);
        }
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void onRefitClose(Screen screen, ItemStack gunItem) {
        if (this.controller != null && this.activeScreen == screen) {
            this.controller.close();
            this.controller = null;
            this.activeScreen = null;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean mouseReleased(Screen screen, double x, double y, int button) {
        for (PaintRefitEditor editor : EDITORS) {
            if (button == 0 && editor.activeScreen == screen && editor.controller != null
                    && editor.controller.hasPointerCapture()) {
                return editor.controller.mouseReleased(x, y, button);
            }
        }
        return false;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void invalidate(Screen screen) {
        for (PaintRefitEditor editor : EDITORS) {
            if (editor.activeScreen == screen && editor.controller != null) {
                editor.controller.invalidate();
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void onScreenRemoved(Screen screen) {
        for (PaintRefitEditor editor : EDITORS) {
            if (editor.activeScreen == screen && editor.controller != null) {
                editor.controller.closeOnScreenRemoved();
                editor.controller = null;
                editor.activeScreen = null;
            }
        }
    }
}
