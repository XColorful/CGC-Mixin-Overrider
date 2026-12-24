package dev.xcolorful.cgcmixin.overrider.client.gui;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;

/**
 * F24 闪光/眩目覆盖层（对应上游 {@code FlashOverlay}）。
 * 全屏白色遮罩，按 fadeIn/持续时间/fadeOut 淡入淡出，{@code strength} 1-100 控制最大透明度。
 */
@NeedHumanReview
@PureAiGenerated
public final class FlashOverlay {

    private static boolean active;
    private static long startTime;
    private static long durationMillis;
    private static long fadeInMillis;
    private static long fadeOutMillis;
    private static int strength = 100;

    private FlashOverlay() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static synchronized void startEffect(long durationMillis, long fadeInMillis,
                                                long fadeOutMillis, int strength) {
        long currentTime = System.currentTimeMillis();
        long clampedFadeIn = Math.max(0L, fadeInMillis);
        long clampedFadeOut = Math.max(0L, fadeOutMillis);
        long clampedDuration = Math.max(0L, durationMillis);
        if (active) {
            long elapsedTime = currentTime - startTime;
            if (clampedFadeIn > 0L && elapsedTime < flashFadeIn()) {
                float progress = (float) elapsedTime / flashFadeIn();
                startTime = currentTime - (long) (clampedFadeIn * progress);
            } else {
                startTime = currentTime - clampedFadeIn;
            }
        } else {
            startTime = currentTime;
            active = true;
        }
        FlashOverlay.durationMillis = clampedDuration + clampedFadeIn + clampedFadeOut;
        FlashOverlay.fadeInMillis = clampedFadeIn;
        FlashOverlay.fadeOutMillis = clampedFadeOut;
        FlashOverlay.strength = Mth.clamp(strength, 1, 100);
    }

    private static long flashFadeIn() {
        return fadeInMillis;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static synchronized void render(GuiGraphics graphics, int screenWidth, int screenHeight) {
        if (!active) {
            return;
        }
        long currentTime = System.currentTimeMillis();
        long elapsedTime = currentTime - startTime;
        if (elapsedTime > durationMillis) {
            active = false;
            return;
        }
        float alpha;
        if (fadeInMillis > 0L && elapsedTime < fadeInMillis) {
            alpha = (float) elapsedTime / fadeInMillis;
        } else if (fadeOutMillis > 0L && elapsedTime > durationMillis - fadeOutMillis) {
            long remainingTime = durationMillis - elapsedTime;
            alpha = (float) remainingTime / fadeOutMillis;
        } else {
            alpha = 1.0f;
        }
        alpha *= strength / 100.0f;
        float clampedAlpha = Mth.clamp(alpha, 0.0f, 1.0f);
        int alphaInt = Mth.clamp((int) (clampedAlpha * 255.0f), 0, 255);
        if (alphaInt <= 0) {
            return;
        }
        int color = (alphaInt << 24) | 0xFFFFFF;
        graphics.fill(0, 0, screenWidth, screenHeight, color);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static synchronized void reset() {
        active = false;
    }
}
