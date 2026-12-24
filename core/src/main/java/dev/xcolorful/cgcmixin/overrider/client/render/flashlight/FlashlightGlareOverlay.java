package dev.xcolorful.cgcmixin.overrider.client.render.flashlight;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

import java.util.ArrayList;
import java.util.List;

/**
 * F22 手电筒镜头眩光覆盖层（对应上游 {@code FlashlightGlareOverlay} 的 UI 近似）。
 * <p>
 * 无自定义 shader 时以多层同心椭圆/水平拖尾半透明填充模拟灯头眩光；队列在每帧
 * {@code AFTER_SKY} 清空，仅在无界面打开时绘制。
 */
@NeedHumanReview
@PureAiGenerated
public final class FlashlightGlareOverlay {

    @NeedHumanReview
    @PureAiGenerated
    private record Flare(float x, float y, float radius, float alpha) {
    }

    private static final List<Flare> QUEUE = new ArrayList<>(8);

    private FlashlightGlareOverlay() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void submit(Vector3f centerView, Matrix4f projection, float radius, float alpha) {
        if (QUEUE.size() >= 8 || projection == null) {
            return;
        }
        Vector4f projected = projection.transform(new Vector4f(centerView, 1.0f));
        if (!Float.isFinite(projected.w) || projected.w <= 0.0f) {
            return;
        }
        float x = projected.x / projected.w;
        float y = projected.y / projected.w;
        float r = radius * Math.abs(projection.m11()) / projected.w;
        if (!Float.isFinite(x) || !Float.isFinite(y) || !Float.isFinite(r) || r <= 0.0f) {
            return;
        }
        QUEUE.add(new Flare(x, y, r, Math.min(1.0f, Math.max(0.0f, alpha))));
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void beginFrame() {
        QUEUE.clear();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void render(GuiGraphics graphics, int screenWidth, int screenHeight) {
        if (QUEUE.isEmpty()) {
            return;
        }
        try {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.level == null || minecraft.screen != null) {
                return;
            }
            for (Flare flare : QUEUE) {
                float x = (flare.x + 1.0f) * screenWidth * 0.5f;
                float y = (1.0f - flare.y) * screenHeight * 0.5f;
                float r = Math.min(screenHeight * 0.7f, flare.radius * screenHeight * 0.5f);
                if (r <= 0.5f) {
                    continue;
                }
                fillEllipse(graphics, x - r * 0.035f, y + r * 0.025f, r * 1.22f, r * 0.88f, alphaColor(flare.alpha * 0.32f));
                fillEllipse(graphics, x, y, r * 2.1f, r * 0.16f, alphaColor(flare.alpha * 0.70f));
                fillEllipse(graphics, x, y, r * 0.82f, r * 0.69f, alphaColor(flare.alpha));
            }
        } finally {
            QUEUE.clear();
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int alphaColor(float alpha) {
        int alphaInt = Math.max(0, Math.min(255, (int) (alpha * 255.0f)));
        return (alphaInt << 24) | (255 << 16) | (251 << 8) | 244;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void fillEllipse(GuiGraphics graphics, float cx, float cy, float rx, float ry, int argb) {
        if (((argb >>> 24) & 0xFF) <= 0 || rx <= 0.0f || ry <= 0.0f) {
            return;
        }
        int top = (int) Math.floor(cy - ry);
        int bottom = (int) Math.ceil(cy + ry);
        for (int y = top; y < bottom; y += 2) {
            float dy = (y + 1.0f - cy) / ry;
            if (Math.abs(dy) >= 1.0f) {
                continue;
            }
            float half = rx * (float) Math.sqrt(1.0 - (double) dy * dy);
            int x1 = (int) Math.floor(cx - half);
            int x2 = (int) Math.ceil(cx + half);
            if (x2 > x1) {
                graphics.fill(x1, y, x2, Math.min(y + 2, bottom), argb);
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void reset() {
        QUEUE.clear();
    }
}
