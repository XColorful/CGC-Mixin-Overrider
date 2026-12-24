package dev.xcolorful.cgcmixin.overrider.client.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;

/**
 * F24 冻伤覆盖层（对应上游 {@code FrostbiteOverlay}）。
 * 显示原版细雪轮廓贴图，玩家本身处于冰冻状态时跳过显示。
 */
@NeedHumanReview
@PureAiGenerated
public final class FrostbiteOverlay {

    private static final ResourceLocation POWDER_SNOW_OUTLINE_LOCATION =
            new ResourceLocation("textures/misc/powder_snow_outline.png");

    private static int time;

    private FrostbiteOverlay() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void onClientTick() {
        if (time > 0) {
            time--;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setTime(int ticks) {
        time = Math.max(0, ticks);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void render(GuiGraphics graphics, int screenWidth, int screenHeight) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        if (player.getTicksFrozen() > 0) {
            return;
        }
        if (time <= 0) {
            return;
        }
        renderTextureOverlay(graphics, POWDER_SNOW_OUTLINE_LOCATION, 1.0f, screenWidth, screenHeight);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void renderTextureOverlay(GuiGraphics graphics, ResourceLocation location,
                                             float alpha, int screenWidth, int screenHeight) {
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        graphics.setColor(1.0f, 1.0f, 1.0f, alpha);
        graphics.blit(location, 0, 0, -90, 0.0f, 0.0f, screenWidth, screenHeight, screenWidth, screenHeight);
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        graphics.setColor(1.0f, 1.0f, 1.0f, 1.0f);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void reset() {
        time = 0;
    }
}
