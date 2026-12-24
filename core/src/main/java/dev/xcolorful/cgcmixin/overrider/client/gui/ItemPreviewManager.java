package dev.xcolorful.cgcmixin.overrider.client.gui;

import com.google.gson.JsonParseException;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.metadata.IndexMetadata;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * F27 物品预览：鼠标悬停容器槽位时，按索引元数据 {@code preview} 在界面左侧渲染
 * 枪械 / 配件 / 弹药模型与 {@code preview_title} / {@code preview_detail} 文本。
 * <p>
 * 本模组不内置上游的美术贴图，面板使用纯色填充与边框绘制；模型窗口尺寸、旋转与偏移
 * 沿用上游 {@code ItemPreviewManager} 的布局参数。具体交互与模型方向需实机确认。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F27 物品预览：复用 F01/F02 解析的 preview 元数据，不新增美术资产"})
public final class ItemPreviewManager {

    private static final int PANEL_WIDTH = 134;
    private static final int PANEL_HEIGHT = 210;
    private static final int MODEL_WINDOW_WIDTH = 128;
    private static final int MODEL_WINDOW_HEIGHT = 63;
    private static final int MAX_PHYSICAL_TEXT_WIDTH = 122;
    private static final float TITLE_SCALE = 0.75f;
    private static final float DETAIL_SCALE = 0.5f;
    private static final float LINE_SPACING = 2.0f;
    private static final float ROTATION_PERIOD_SECONDS = 8.0f;
    private static final float ROTATION_PITCH = 15.0f;

    private static final int PANEL_BACKGROUND = 0xD0101820;
    private static final int PANEL_BORDER = 0xFF4D6A7A;
    private static final int PANEL_DIVIDER = 0xFF34495E;
    private static final int HEADER_COLOR = 0xFF9FB3C8;

    private ItemPreviewManager() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void onScreenRenderPost(@Nullable Screen screen, GuiGraphics graphics) {
        if (!(screen instanceof AbstractContainerScreen<?> container)) {
            return;
        }
        Slot slot = container.getSlotUnderMouse();
        if (slot == null || !slot.hasItem()) {
            return;
        }
        ItemStack stack = slot.getItem();
        IndexMetadata.PreviewMetadata metadata = IndexMetadata.getPreviewMetadata(stack);
        if (metadata == null || !metadata.enabled()) {
            return;
        }
        renderPreview(container, graphics, stack, metadata);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void renderPreview(AbstractContainerScreen<?> screen, GuiGraphics graphics,
                                     ItemStack itemStack, IndexMetadata.PreviewMetadata metadata) {
        int x = screen.getGuiLeft() - PANEL_WIDTH - 2;
        int y = screen.getGuiTop() - 50;
        Minecraft mc = Minecraft.getInstance();
        Font font = mc.font;
        PoseStack poseStack = graphics.pose();

        poseStack.pushPose();
        poseStack.translate(0.0f, 0.0f, 1000.0f);

        graphics.fill(x, y, x + PANEL_WIDTH, y + PANEL_HEIGHT, PANEL_BACKGROUND);

        renderLeftModel(poseStack, itemStack, x, y, metadata);

        poseStack.pushPose();
        poseStack.translate(0.0f, 0.0f, 1000.0f);

        graphics.fill(x, y, x + PANEL_WIDTH, y + 1, PANEL_BORDER);
        graphics.fill(x, y + PANEL_HEIGHT - 1, x + PANEL_WIDTH, y + PANEL_HEIGHT, PANEL_BORDER);
        graphics.fill(x, y, x + 1, y + PANEL_HEIGHT, PANEL_BORDER);
        graphics.fill(x + PANEL_WIDTH - 1, y, x + PANEL_WIDTH, y + PANEL_HEIGHT, PANEL_BORDER);
        graphics.fill(x + 4, y + 70, x + PANEL_WIDTH - 4, y + 71, PANEL_DIVIDER);

        List<FormattedCharSequence> previewTitle = getHardLines(
                metadata.title(), TITLE_SCALE, MAX_PHYSICAL_TEXT_WIDTH, font);
        List<FormattedCharSequence> previewDetail = getHardLines(
                metadata.detail(), DETAIL_SCALE, MAX_PHYSICAL_TEXT_WIDTH, font);

        MultiBufferSource.BufferSource bufferSource = mc.renderBuffers().bufferSource();

        Component header = Component.translatable("gui.cgcmoverrider.preview");
        float headerX = x + (PANEL_WIDTH - font.width(header)) / 2.0f;
        font.drawInBatch(header, headerX, y + 5.0f, HEADER_COLOR, false,
                poseStack.last().pose(), bufferSource,
                Font.DisplayMode.NORMAL, 0, 0xF000F0);

        float startX = x + 6.0f;
        float startY = y + 72.0f;

        poseStack.pushPose();
        poseStack.translate(startX, startY, 0.0);
        poseStack.scale(TITLE_SCALE, TITLE_SCALE, 1.0f);
        float titleTotalHeight = 0.0f;
        for (FormattedCharSequence line : previewTitle) {
            font.drawInBatch(line, 0.0f, titleTotalHeight, 0xFFFFFFFF, false,
                    poseStack.last().pose(), bufferSource,
                    Font.DisplayMode.NORMAL, 0, 0xF000F0);
            titleTotalHeight += font.lineHeight;
        }
        poseStack.popPose();

        float detailPhysicalY = startY + (titleTotalHeight * TITLE_SCALE) + LINE_SPACING;
        poseStack.pushPose();
        poseStack.translate(startX, detailPhysicalY, 0.0);
        poseStack.scale(DETAIL_SCALE, DETAIL_SCALE, 1.0f);
        float detailTotalHeight = 0.0f;
        for (FormattedCharSequence line : previewDetail) {
            font.drawInBatch(line, 0.0f, detailTotalHeight, 0xFFFFFFFF, false,
                    poseStack.last().pose(), bufferSource,
                    Font.DisplayMode.NORMAL, 0, 0xF000F0);
            detailTotalHeight += font.lineHeight;
        }
        poseStack.popPose();

        bufferSource.endBatch();
        poseStack.popPose();
        poseStack.popPose();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static List<FormattedCharSequence> getHardLines(@Nullable String rawText, float scale,
                                                           int maxWidth, Font font) {
        int adjustedWidth = Math.max(1, (int) (maxWidth / scale));
        if (rawText == null) {
            return font.split(Component.translatable("gui.cgcmoverrider.preview.error"), adjustedWidth);
        }
        Component component = null;
        try {
            component = Component.Serializer.fromJson(rawText);
        } catch (JsonParseException ignored) {
            // 非 JSON 文本按翻译键回退
        }
        if (component != null) {
            return font.split(component, adjustedWidth);
        }
        return font.split(Component.translatable(rawText), adjustedWidth);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void renderLeftModel(PoseStack poseStack, ItemStack stack,
                                        int leftPos, int topPos,
                                        IndexMetadata.PreviewMetadata metadata) {
        float rotationPeriodMs = ROTATION_PERIOD_SECONDS * 1000.0f;
        int xPos = leftPos + 60;
        int yPos = topPos + 27;
        int startX = leftPos + 3;
        int startY = topPos + 3;

        Minecraft mc = Minecraft.getInstance();
        double guiScale = mc.getWindow().getGuiScale();
        int scissorX = (int) (startX * guiScale);
        int scissorY = (int) (mc.getWindow().getHeight() - ((startY + MODEL_WINDOW_HEIGHT) * guiScale));
        int scissorWidth = (int) (MODEL_WINDOW_WIDTH * guiScale);
        int scissorHeight = (int) (MODEL_WINDOW_HEIGHT * guiScale);
        RenderSystem.enableScissor(scissorX, scissorY, scissorWidth, scissorHeight);

        mc.textureManager.getTexture(TextureAtlas.LOCATION_BLOCKS).setFilter(false, false);
        RenderSystem.setShaderTexture(0, TextureAtlas.LOCATION_BLOCKS);
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA,
                GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);

        poseStack.pushPose();
        poseStack.translate(xPos, yPos, 100.0f);
        poseStack.translate(8.0, 8.0, 0.0);
        poseStack.translate(metadata.offsetX(), metadata.offsetY(), metadata.offsetZ());
        poseStack.scale(1.0f, -1.0f, 1.0f);
        poseStack.scale(metadata.scale(), metadata.scale(), metadata.scale());
        float rotation = (System.currentTimeMillis() % (long) rotationPeriodMs)
                * (360.0f / rotationPeriodMs);
        poseStack.mulPose(Axis.XP.rotationDegrees(ROTATION_PITCH));
        poseStack.mulPose(Axis.YP.rotationDegrees(rotation));
        RenderSystem.applyModelViewMatrix();

        MultiBufferSource.BufferSource bufferSource = mc.renderBuffers().bufferSource();
        Lighting.setupForFlatItems();
        mc.getItemRenderer().renderStatic(stack, ItemDisplayContext.FIXED,
                0xF000F0, OverlayTexture.NO_OVERLAY, poseStack, bufferSource, null, 0);
        bufferSource.endBatch();
        RenderSystem.enableDepthTest();
        Lighting.setupFor3DItems();
        poseStack.popPose();
        RenderSystem.applyModelViewMatrix();

        RenderSystem.disableScissor();
    }
}
