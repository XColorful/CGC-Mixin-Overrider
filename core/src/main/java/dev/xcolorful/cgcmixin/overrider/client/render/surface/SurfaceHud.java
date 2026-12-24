package dev.xcolorful.cgcmixin.overrider.client.render.surface;

import dev.xcolorful.cgcmixin.overrider.client.gui.CustomHUDOverlay;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.hud.HudElement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * F21 屏幕 HUD 合成：将 Feed 的静态 HUD 元素与按 {@code surface:} 路由来的动态元素
 * 按 CanvasFit 映射到离屏画布。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F21 屏幕画面系统：Feed 画布 HUD 编译、画布适配与绘制"})
public final class SurfaceHud {

    private static boolean drawing;

    private SurfaceHud() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isDrawing() {
        return drawing;
    }

    @NeedHumanReview
    @PureAiGenerated
    static List<HudElement> compile(SurfaceDefinition.Hud definition) {
        List<HudElement> elements = new ArrayList<>();
        int index = 0;
        for (SurfaceDefinition.Element element : definition.elements()) {
            elements.add(new HudElement(
                    "surface_static_" + index++,
                    HudElement.RenderSpace.SCREEN,
                    HudElement.Alignment.LEFT,
                    HudElement.Anchor.valueOf(SurfaceConfig.anchor(element.anchor())),
                    element.x(),
                    element.y(),
                    0.0,
                    element.scale(),
                    element.text(),
                    element.image(),
                    element.width(),
                    element.height(),
                    HudElement.Anchor.valueOf(SurfaceConfig.anchor(element.pivot())),
                    null));
        }
        return List.copyOf(elements);
    }

    @NeedHumanReview
    @PureAiGenerated
    static void render(SurfaceFeed feed, Set<String> feedIds) {
        Minecraft minecraft = Minecraft.getInstance();
        SurfaceDefinition.Hud canvas = feed.definition().hud();
        List<HudElement> elements = new ArrayList<>(feed.staticHud());
        elements.addAll(CustomHUDOverlay.forFeed(feed.id()));
        GuiGraphics graphics = new GuiGraphics(minecraft, minecraft.renderBuffers().bufferSource());
        if ("night".equals(SurfaceRenderer.activeVision())) {
            graphics.fill(0, 0, feed.definition().width(), feed.definition().height(), 0x3022AA33);
        } else if ("thermal".equals(SurfaceRenderer.activeVision())) {
            graphics.fill(0, 0, feed.definition().width(), feed.definition().height(), 0x38FF6600);
        }
        CanvasFit fit = CanvasFit.of(canvas.fit(), canvas.width(), canvas.height(),
                feed.definition().width(), feed.definition().height());
        graphics.pose().translate(fit.x(), fit.y(), 0.0f);
        graphics.pose().scale(fit.sx(), fit.sy(), 1.0f);
        drawing = true;
        try {
            CustomHUDOverlay.renderElements(elements, graphics, canvas.width(), canvas.height());
            graphics.flush();
        } finally {
            drawing = false;
        }
    }
}
