package dev.xcolorful.cgcmixin.overrider.client.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.xcolorful.cgcmixin.overrider.client.render.surface.HudRouting;
import dev.xcolorful.cgcmixin.overrider.client.render.surface.SurfaceEngine;
import dev.xcolorful.cgcmixin.overrider.client.render.surface.SurfaceRenderer;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.hud.HudElement;
import dev.xcolorful.customgun.client.api.event.IRenderLevelStageEvent;
import dev.xcolorful.customgun.client.api.event.RenderLevelStage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector4f;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * F24/F21 自定义 HUD 覆盖层（对应上游 {@code CustomHUDOverlay}）。
 * <p>
 * 渲染服务端下发的 {@link HudElement}：屏幕空间按锚点偏移，世界空间使用
 * {@code RENDER_LEVEL_STAGE_EVENT(AFTER_ENTITIES)} 捕获的视图/投影矩阵投影到屏幕。
 * 文本依次经过 PlaceholderAPI（{@link PapiManager}）与变量替换（{@link VariableManager}）。
 * F21 新增 {@code surface:} 前缀元素按 {@link HudRouting} 路由到对应 Feed 离屏画布，
 * 元素 {@code feed} 字段直接显示 Feed 帧缓冲纹理并做 V 翻转。
 */
@NeedHumanReview
@PureAiGenerated
public final class CustomHUDOverlay {

    private static final Map<String, HudElement> COMPONENTS = new LinkedHashMap<>();
    private static final Map<String, Map<String, HudElement>> BY_FEED = new LinkedHashMap<>();

    private static @Nullable Matrix4f lastViewMatrix;
    private static @Nullable Matrix4f lastProjectionMatrix;
    private static @Nullable Vec3 lastCameraPosition;

    private CustomHUDOverlay() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void put(HudElement element) {
        if (element == null) {
            return;
        }
        synchronized (COMPONENTS) {
            COMPONENTS.remove(element.identifier());
            COMPONENTS.put(element.identifier(), element);
            indexFeed(element);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void indexFeed(HudElement element) {
        String owner = HudRouting.owner(element.identifier(), SurfaceEngine.feedIds());
        if (owner == null) {
            return;
        }
        BY_FEED.computeIfAbsent(owner, ignored -> new LinkedHashMap<>())
                .put(element.identifier(), element);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void remove(@Nullable String identifier) {
        if (identifier == null) {
            reset();
            return;
        }
        synchronized (COMPONENTS) {
            COMPONENTS.remove(identifier);
            String owner = HudRouting.owner(identifier, SurfaceEngine.feedIds());
            if (owner != null) {
                Map<String, HudElement> feedElements = BY_FEED.get(owner);
                if (feedElements != null) {
                    feedElements.remove(identifier);
                    if (feedElements.isEmpty()) {
                        BY_FEED.remove(owner);
                    }
                }
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void reindexFeeds() {
        synchronized (COMPONENTS) {
            BY_FEED.clear();
            for (HudElement element : COMPONENTS.values()) {
                indexFeed(element);
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Collection<HudElement> forFeed(String identifier) {
        synchronized (COMPONENTS) {
            Map<String, HudElement> elements = BY_FEED.get(identifier);
            return elements == null ? Collections.emptyList()
                    : Collections.unmodifiableList(new ArrayList<>(elements.values()));
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Collection<HudElement> getComponents() {
        synchronized (COMPONENTS) {
            return Collections.unmodifiableList(new ArrayList<>(COMPONENTS.values()));
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void reset() {
        synchronized (COMPONENTS) {
            COMPONENTS.clear();
            BY_FEED.clear();
        }
    }

    /**
     * 在关卡渲染阶段捕获世界坐标投影所需矩阵（仅 AFTER_ENTITIES，离屏相机画面渲染除外）。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void captureMatrices(IRenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStage.AFTER_ENTITIES || SurfaceRenderer.isWorldPass()) {
            return;
        }
        lastViewMatrix = new Matrix4f(event.getModelViewMatrix());
        lastProjectionMatrix = new Matrix4f(RenderSystem.getProjectionMatrix());
        lastCameraPosition = event.getCamera_getPosition();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void render(GuiGraphics graphics, int screenWidth, int screenHeight) {
        Collection<HudElement> elements = getComponents();
        if (elements.isEmpty()) {
            return;
        }
        boolean hasSurface = false;
        for (HudElement element : elements) {
            if (element.identifier().startsWith("surface:")) {
                hasSurface = true;
                break;
            }
        }
        if (hasSurface) {
            ArrayList<HudElement> filtered = new ArrayList<>(elements.size());
            for (HudElement element : elements) {
                if (!element.identifier().startsWith("surface:")) {
                    filtered.add(element);
                }
            }
            elements = filtered;
        }
        renderElements(elements, graphics, screenWidth, screenHeight);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void renderElements(Collection<HudElement> elements,
                                      GuiGraphics graphics, int screenWidth, int screenHeight) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || minecraft.level == null) {
            return;
        }
        Font font = minecraft.font;
        for (HudElement element : elements) {
            if (element.feed() != null && SurfaceRenderer.activeFeed() != null
                    && element.feed().equals(SurfaceRenderer.activeFeed().id())) {
                continue;
            }
            renderElement(minecraft, player, font, graphics, element, screenWidth, screenHeight);
        }
        RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void renderElement(Minecraft minecraft, LocalPlayer player, Font font,
                                      GuiGraphics graphics, HudElement element,
                                      int screenWidth, int screenHeight) {
        float targetX;
        float targetY;
        if (element.renderSpace() == HudElement.RenderSpace.WORLD) {
            Matrix4f viewMatrix = lastViewMatrix;
            Matrix4f projectionMatrix = lastProjectionMatrix;
            Vec3 cameraPosition = lastCameraPosition;
            if (viewMatrix == null || projectionMatrix == null || cameraPosition == null) {
                return;
            }
            double rx = element.x() - cameraPosition.x;
            double ry = element.y() - cameraPosition.y;
            double rz = element.z() - cameraPosition.z;
            if (rx * rx + ry * ry + rz * rz > 16384.0) {
                return;
            }
            Vector4f screenPos = new Vector4f((float) rx, (float) ry, (float) rz, 1.0f)
                    .mul(viewMatrix)
                    .mul(projectionMatrix);
            if (screenPos.w <= 0.0f) {
                return;
            }
            targetX = (screenPos.x / screenPos.w + 1.0f) * 0.5f * screenWidth;
            targetY = (1.0f - screenPos.y / screenPos.w) * 0.5f * screenHeight;
        } else {
            targetX = (float) element.x() + getAnchorX(element.anchor(), screenWidth);
            targetY = (float) element.y() + getAnchorY(element.anchor(), screenHeight);
        }

        HudElement.Anchor pivot = element.pivot() != null ? element.pivot() : switch (element.alignment()) {
            case LEFT -> HudElement.Anchor.CENTER_LEFT;
            case CENTER -> HudElement.Anchor.CENTER;
            case RIGHT -> HudElement.Anchor.CENTER_RIGHT;
        };

        graphics.pose().pushPose();
        try {
            graphics.pose().translate(targetX, targetY, 0.0f);
            graphics.pose().scale(element.scale(), element.scale(), 1.0f);

            ResourceLocation textureLocation;
            if (element.feed() != null) {
                textureLocation = SurfaceEngine.hudTexture(element.feed());
            } else {
                textureLocation = element.imagePath() == null || element.imagePath().isEmpty()
                        ? null : ResourceLocation.tryParse(element.imagePath());
            }
            if (textureLocation != null) {
                int imageWidth = element.imageWidth();
                int imageHeight = element.imageHeight();
                graphics.pose().pushPose();
                try {
                    graphics.pose().translate(-getAnchorX(pivot, imageWidth), -getAnchorY(pivot, imageHeight), 0.0f);
                    RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
                    if (element.feed() != null) {
                        // 帧缓冲纹理第一行在底部，与普通贴图 V 方向相反。
                        graphics.blit(textureLocation, 0, 0, imageWidth, imageHeight,
                                0.0f, (float) imageHeight, imageWidth, -imageHeight, imageWidth, imageHeight);
                    } else {
                        graphics.blit(textureLocation, 0, 0, 0.0f, 0.0f, imageWidth, imageHeight,
                                imageWidth, imageHeight);
                    }
                } finally {
                    graphics.pose().popPose();
                }
            }
            String rawText = element.text();
            if (rawText != null && !rawText.isEmpty()) {
                String resolvedText = PapiManager.apply(rawText);
                resolvedText = VariableManager.processString(resolvedText);
                if (resolvedText != null && !resolvedText.isEmpty()) {
                    int textWidth = font.width(resolvedText);
                    int textHeight = font.lineHeight;
                    graphics.pose().pushPose();
                    try {
                        graphics.pose().translate(-getAnchorX(pivot, textWidth), -getAnchorY(pivot, textHeight), 0.0f);
                        graphics.drawString(font, resolvedText, 0, 0, 0xFFFFFF, true);
                    } finally {
                        graphics.pose().popPose();
                    }
                }
            }
        } finally {
            graphics.pose().popPose();
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static float getAnchorX(HudElement.Anchor anchor, float width) {
        return switch (anchor) {
            case TOP_LEFT, CENTER_LEFT, BOTTOM_LEFT -> 0.0f;
            case TOP_CENTER, CENTER, BOTTOM_CENTER -> width / 2.0f;
            case TOP_RIGHT, CENTER_RIGHT, BOTTOM_RIGHT -> width;
        };
    }

    @NeedHumanReview
    @PureAiGenerated
    private static float getAnchorY(HudElement.Anchor anchor, float height) {
        return switch (anchor) {
            case TOP_LEFT, TOP_CENTER, TOP_RIGHT -> 0.0f;
            case CENTER_LEFT, CENTER, CENTER_RIGHT -> height / 2.0f;
            case BOTTOM_LEFT, BOTTOM_CENTER, BOTTOM_RIGHT -> height;
        };
    }
}
