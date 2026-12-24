package dev.xcolorful.cgcmixin.overrider.client.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;

/**
 * F24 导弹 TV 视角覆盖层（对应上游 {@code TVOverlay}）。
 * <p>
 * 当前实现由服务端消息驱动（调试指令与后续 F09 导弹逻辑调用），绘制速度计、高度计、
 * 罗盘刻度与可选背景贴图；未接入导弹实体相机时以消息中的 yaw/speed/relativeHeight 为准。
 */
@NeedHumanReview
@PureAiGenerated
public final class TVOverlay {

    private static final int WHITE = 0xFFFFFFFF;

    private static boolean active;
    private static float yaw;
    private static float speed;
    private static float maxSpeed;
    private static float relativeHeight;
    private static @Nullable ResourceLocation texture;

    private TVOverlay() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setState(boolean active, float yaw, float speed, float maxSpeed,
                                float relativeHeight, @Nullable String textureId) {
        TVOverlay.active = active;
        TVOverlay.yaw = yaw;
        TVOverlay.speed = speed;
        TVOverlay.maxSpeed = maxSpeed;
        TVOverlay.relativeHeight = relativeHeight;
        TVOverlay.texture = textureId == null || textureId.isEmpty() ? null : ResourceLocation.tryParse(textureId);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void stop() {
        active = false;
        texture = null;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void reset() {
        active = false;
        yaw = 0.0f;
        speed = 0.0f;
        maxSpeed = 0.0f;
        relativeHeight = 0.0f;
        texture = null;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isActive() {
        return active;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void render(GuiGraphics graphics, Font font, int screenWidth, int screenHeight) {
        if (!active) {
            return;
        }
        if (texture != null) {
            RenderSystem.disableDepthTest();
            RenderSystem.depthMask(false);
            graphics.setColor(1.0f, 1.0f, 1.0f, 1.0f);
            graphics.blit(texture, 0, 0, -90, 0.0f, 0.0f, screenWidth, screenHeight, screenWidth, screenHeight);
            RenderSystem.depthMask(true);
            RenderSystem.enableDepthTest();
            graphics.setColor(1.0f, 1.0f, 1.0f, 1.0f);
        }

        float normalizedYaw = ((yaw % 360.0f) + 360.0f) % 360.0f;
        float centerX = screenWidth / 2.0f;
        float centerY = screenHeight / 2.0f;
        float barLength = screenHeight / 2.0f;

        // 速度条（左侧）
        float speedBarX = screenWidth / 4.0f;
        fillRect(graphics, speedBarX, centerY - barLength / 2.0f, speedBarX + 2.0f, centerY + barLength / 2.0f, WHITE);
        fillRect(graphics, speedBarX, centerY - barLength / 2.0f - 1.0f, speedBarX + 6.0f,
                centerY - barLength / 2.0f + 1.0f, WHITE);
        fillRect(graphics, speedBarX, centerY + barLength / 2.0f - 1.0f, speedBarX + 6.0f,
                centerY + barLength / 2.0f + 1.0f, WHITE);
        for (int i = 1; i <= 7; i++) {
            float tickY = centerY - barLength / 2.0f + i * barLength / 8.0f;
            fillRect(graphics, speedBarX + 2.0f, tickY - 1.0f, speedBarX + 6.0f, tickY + 1.0f, WHITE);
        }
        float speedRatio = maxSpeed > 0.0f ? Mth.clamp(speed / maxSpeed, 0.0f, 1.0f) : 0.0f;
        float speedMarkerY = centerY - barLength / 2.0f + barLength * (1.0f - speedRatio);
        fillRect(graphics, speedBarX + 2.0f, speedMarkerY - 1.0f, speedBarX + 10.0f, speedMarkerY + 1.0f, WHITE);
        String speedText = String.format(Locale.ROOT, "%.2f", speed);
        graphics.drawString(font, speedText, (int) (speedBarX + 12.0f), (int) (speedMarkerY - 4.0f), 0xFFFFFF, true);

        // 高度条（右侧）
        float heightBarX = screenWidth * 3.0f / 4.0f;
        fillRect(graphics, heightBarX - 2.0f, centerY - barLength / 2.0f, heightBarX, centerY + barLength / 2.0f, WHITE);
        fillRect(graphics, heightBarX - 6.0f, centerY - barLength / 2.0f - 1.0f, heightBarX,
                centerY - barLength / 2.0f + 1.0f, WHITE);
        fillRect(graphics, heightBarX - 6.0f, centerY + barLength / 2.0f - 1.0f, heightBarX,
                centerY + barLength / 2.0f + 1.0f, WHITE);
        for (int i = 1; i <= 7; i++) {
            float tickY = centerY - barLength / 2.0f + i * barLength / 8.0f;
            fillRect(graphics, heightBarX - 6.0f, tickY - 1.0f, heightBarX - 2.0f, tickY + 1.0f, WHITE);
        }
        float heightRatio = Mth.clamp(relativeHeight / 100.0f, 0.0f, 1.0f);
        float heightMarkerY = centerY - barLength / 2.0f + barLength * (1.0f - heightRatio);
        fillRect(graphics, heightBarX - 10.0f, heightMarkerY - 1.0f, heightBarX - 2.0f,
                heightMarkerY + 1.0f, WHITE);
        String heightText = String.format(Locale.ROOT, "%.2f", relativeHeight);
        int heightTextWidth = font.width(heightText);
        graphics.drawString(font, heightText, (int) (heightBarX - 12.0f - heightTextWidth),
                (int) (heightMarkerY - 4.0f), 0xFFFFFF, true);

        // 顶部罗盘条
        float compassY = centerY / 2.0f - 32.0f;
        float compassLength = screenWidth / 2.0f;
        drawFullSizeDirection(graphics, font, normalizedYaw, 0.0f, "S", centerX, compassY, compassLength);
        drawFullSizeDirection(graphics, font, normalizedYaw, 90.0f, "W", centerX, compassY, compassLength);
        drawFullSizeDirection(graphics, font, normalizedYaw, 180.0f, "N", centerX, compassY, compassLength);
        drawFullSizeDirection(graphics, font, normalizedYaw, 270.0f, "E", centerX, compassY, compassLength);
        for (int angle = 0; angle < 360; angle += 5) {
            if (angle % 90 == 0) {
                continue;
            }
            float distance = angleDistance(normalizedYaw, angle);
            if (Math.abs(distance) > 90.0f) {
                continue;
            }
            float x = centerX + distance * (compassLength / 180.0f);
            float half = angle % 10 == 0 ? 4.0f : 2.0f;
            fillRect(graphics, x - 0.5f, compassY + 8.0f / 4.0f - half / 2.0f + 2.0f,
                    x + 0.5f, compassY + 8.0f / 4.0f + half / 2.0f + 2.0f, WHITE);
        }
        fillRect(graphics, centerX - 0.5f, compassY - 4.0f, centerX + 0.5f, compassY + 12.0f, WHITE);
        fillRect(graphics, centerX - compassLength / 2.0f - 0.5f, compassY,
                centerX - compassLength / 2.0f + 0.5f, compassY + 8.0f, WHITE);
        fillRect(graphics, centerX + compassLength / 2.0f - 0.5f, compassY,
                centerX + compassLength / 2.0f + 0.5f, compassY + 8.0f, WHITE);
        String yawText = String.valueOf((int) normalizedYaw);
        int yawWidth = font.width(yawText);
        graphics.drawString(font, yawText, (int) (centerX - yawWidth / 2.0f), (int) (compassY + 14.0f),
                0xFFFFFF, true);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void drawFullSizeDirection(GuiGraphics graphics, Font font, float yaw, float angle,
                                              String text, float centerX, float compassY, float compassLength) {
        float distance = angleDistance(yaw, angle);
        if (Math.abs(distance) > 90.0f) {
            return;
        }
        float x = centerX + distance * (compassLength / 180.0f);
        fillRect(graphics, x - 0.5f, compassY, x + 0.5f, compassY + 8.0f, WHITE);
        int width = font.width(text);
        graphics.drawString(font, text, (int) (x - width / 2.0f), (int) (compassY - 9.0f), 0xFFFFFF, true);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static float angleDistance(float yaw, float other) {
        float distance = other - yaw;
        if (distance > 180.0f) {
            distance -= 360.0f;
        } else if (distance < -180.0f) {
            distance += 360.0f;
        }
        return distance;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void fillRect(GuiGraphics graphics, float x0, float y0, float x1, float y1, int color) {
        int left = Math.round(Math.min(x0, x1));
        int top = Math.round(Math.min(y0, y1));
        int right = Math.round(Math.max(x0, x1));
        int bottom = Math.round(Math.max(y0, y1));
        if (right > left && bottom > top) {
            graphics.fill(left, top, right, bottom, color);
        }
    }
}
