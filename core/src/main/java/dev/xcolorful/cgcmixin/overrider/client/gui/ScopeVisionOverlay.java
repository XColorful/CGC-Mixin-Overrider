package dev.xcolorful.cgcmixin.overrider.client.gui;

import dev.xcolorful.cgcmixin.overrider.client.scope.ScopeShaderSupport;
import dev.xcolorful.cgcmixin.overrider.client.scope.ScopeVisibility;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.scope.ScopeExtrasResolver;
import dev.xcolorful.customgun.client.api.entity.shooter.ILocalShooterGetter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

/**
 * F23 瞄具夜视/热成像/单色降级覆盖层。
 * <p>
 * 无后处理 shader 时无法对镜内场景做真实去色/热成像映射，这里仅在满足
 * {@link ScopeVisibility#gate(boolean)} 的瞄准状态下于屏幕中心绘制近似镜片大小的
 * 半透明染色圆面（热成像紫蓝、夜视绿色、单色灰色），并随瞄准进度缩放；
 * 该近似会同时染色镜片区域内的准心与背景，但不改变场景显存内容。
 */
@NeedHumanReview
@PureAiGenerated
public final class ScopeVisionOverlay {

    private static final int THERMAL_RGB = (65 << 16) | (65 << 8) | 130;
    private static final int NIGHT_VISION_RGB = (179 << 16) | (255 << 8) | 179;
    private static final int MONOCHROME_RGB = (160 << 16) | (160 << 8) | 160;

    private ScopeVisionOverlay() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void render(GuiGraphics graphics, int screenWidth, int screenHeight, float partialTick) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || minecraft.level == null || minecraft.options.hideGui) {
            return;
        }
        ItemStack stack = player.getMainHandItem();
        if (!ScopeVisibility.gate(ScopeExtrasResolver.isAdvancedRendering(stack))) {
            return;
        }
        boolean thermal = ScopeExtrasResolver.shouldUseThermalImaging(stack);
        boolean nightVision = ScopeExtrasResolver.shouldUseNightVision(stack);
        boolean monochrome = ScopeExtrasResolver.isMonochrome(stack);
        if (!thermal && !nightVision && !monochrome) {
            return;
        }
        ScopeShaderSupport.ensureReadyForVision();
        float aimProgress = Mth.clamp(
                ILocalShooterGetter.fromLocalPlayer(player).cgc$getRenderAimingProgress(partialTick),
                0.0f, 1.0f);
        if (aimProgress <= 0.0f) {
            return;
        }
        float radius = Math.min(screenWidth, screenHeight) * 0.42f * aimProgress;
        if (radius < 1.0f) {
            return;
        }
        int rgb = thermal ? THERMAL_RGB : (nightVision ? NIGHT_VISION_RGB : MONOCHROME_RGB);
        float alpha = 0.30f * Math.min(1.0f, aimProgress * 1.5f);
        int border = (clampAlpha(alpha * 1.8f) << 24) | rgb;
        int fill = (clampAlpha(alpha) << 24) | rgb;
        float centerX = screenWidth * 0.5f;
        float centerY = screenHeight * 0.5f;
        fillEllipse(graphics, centerX, centerY, radius + 1.5f, radius + 1.5f, border);
        fillEllipse(graphics, centerX, centerY, radius, radius, fill);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int clampAlpha(float alpha) {
        return Math.max(0, Math.min(255, (int) (alpha * 255.0f)));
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
}
