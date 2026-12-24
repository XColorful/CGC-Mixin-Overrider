package dev.xcolorful.cgcmixin.overrider.client.gui.refit;

import dev.xcolorful.cgcmixin.overrider.CgcmOverrider;
import dev.xcolorful.cgcmixin.overrider.client.config.PaintUiConfig;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.animation.screen.RefitScreenTransformState;
import dev.xcolorful.customgun.client.gui.screen.refit.AttachmentCategorySlot;
import dev.xcolorful.customgun.client.gui.screen.refit.InventoryAttachmentSlot;
import dev.xcolorful.customgun.client.gui.screen.refit.RefitTurnPageButton;
import dev.xcolorful.customgun.client.gui.screen.refit.RefitUnloadButton;
import dev.xcolorful.customgun.core.api.item.attachment.AttachmentCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * F27 改装界面扩展入口：
 * <ul>
 *     <li>槽位偏移：{@link SlotOffsetProvider} 可按配件分类或背包槽位为按钮追加像素偏移；</li>
 *     <li>涂装编辑器预留：{@link PaintEditorEntry} 提供初始化、渲染、改装前与关闭回调，
 *     具体编辑器由 F20 实现，配置通过 {@link #getPaintEditorLayout()} /
 *     {@link #getPaintEditorStyle()} 读取。</li>
 * </ul>
 * 公共 {@link #getPaintEditorLayout()} 与 {@link #getPaintEditorStyle()} 只是
 * {@link PaintUiConfig} 的只读代理，避免其他模块直接依赖配置类。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F27 改装界面扩展：F02 的 MODULE 分类对齐保持不变，本类只处理偏移与 F20 预留入口"})
public final class RefitScreenExtensions {

    @NeedHumanReview
    @PureAiGenerated
    public record SlotOffset(int x, int y) {
        public static final SlotOffset ZERO = new SlotOffset(0, 0);
    }

    /**
     * 改装界面槽位偏移提供者；偏移会在改装界面每次 {@code init} 完成后叠加到按钮位置。
     */
    @NeedHumanReview
    @PureAiGenerated
    public interface SlotOffsetProvider {
        @NeedHumanReview
        @PureAiGenerated
        default SlotOffset categorySlotOffset(AttachmentCategory category) {
            return SlotOffset.ZERO;
        }

        @NeedHumanReview
        @PureAiGenerated
        default SlotOffset inventorySlotOffset(AttachmentCategory category, int slotIndex) {
            return SlotOffset.ZERO;
        }
    }

    /**
     * F20 涂装编辑器入口；默认实现为空操作。
     */
    @NeedHumanReview
    @PureAiGenerated
    public interface PaintEditorEntry {
        @NeedHumanReview
        @PureAiGenerated
        default void onRefitInit(Screen screen, ItemStack gunItem) {
        }

        @NeedHumanReview
        @PureAiGenerated
        default void onRefitRender(Screen screen, GuiGraphics graphics,
                                   int mouseX, int mouseY, float partialTick) {
        }

        @NeedHumanReview
        @PureAiGenerated
        default void beforeRefit(Screen screen, int gunSlot, AttachmentCategory category) {
        }

        @NeedHumanReview
        @PureAiGenerated
        default void onRefitClose(Screen screen, ItemStack gunItem) {
        }
    }

    private static final List<SlotOffsetProvider> SLOT_OFFSET_PROVIDERS = new CopyOnWriteArrayList<>();
    private static final List<PaintEditorEntry> PAINT_EDITORS = new CopyOnWriteArrayList<>();

    private RefitScreenExtensions() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void registerSlotOffsetProvider(SlotOffsetProvider provider) {
        SLOT_OFFSET_PROVIDERS.add(provider);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void unregisterSlotOffsetProvider(SlotOffsetProvider provider) {
        SLOT_OFFSET_PROVIDERS.remove(provider);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void registerPaintEditor(PaintEditorEntry entry) {
        PAINT_EDITORS.add(entry);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void unregisterPaintEditor(PaintEditorEntry entry) {
        PAINT_EDITORS.remove(entry);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean hasPaintEditor() {
        return !PAINT_EDITORS.isEmpty();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static PaintUiConfig.Layout getPaintEditorLayout() {
        return PaintUiConfig.layout();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static PaintUiConfig.Style getPaintEditorStyle() {
        return PaintUiConfig.style();
    }

    /**
     * 改装界面 {@code init} 完成后调用：先应用槽位偏移，再通知涂装编辑器入口。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void onRefitInit(Screen screen) {
        applySlotOffsets(screen);
        ItemStack gunItem = mainHandItem();
        if (gunItem.isEmpty()) {
            return;
        }
        for (PaintEditorEntry entry : PAINT_EDITORS) {
            try {
                entry.onRefitInit(screen, gunItem);
            } catch (RuntimeException error) {
                CgcmOverrider.LOGGER.warn("[cgcmoverrider] Paint editor init hook failed: {}",
                        error.getMessage());
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void onRefitRender(Screen screen, GuiGraphics graphics,
                                     int mouseX, int mouseY, float partialTick) {
        for (PaintEditorEntry entry : PAINT_EDITORS) {
            try {
                entry.onRefitRender(screen, graphics, mouseX, mouseY, partialTick);
            } catch (RuntimeException error) {
                CgcmOverrider.LOGGER.warn("[cgcmoverrider] Paint editor render hook failed: {}",
                        error.getMessage());
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void dispatchBeforeRefit(Screen screen, int gunSlot, AttachmentCategory category) {
        for (PaintEditorEntry entry : PAINT_EDITORS) {
            try {
                entry.beforeRefit(screen, gunSlot, category);
            } catch (RuntimeException error) {
                CgcmOverrider.LOGGER.warn("[cgcmoverrider] Paint editor before-refit hook failed: {}",
                        error.getMessage());
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void onRefitClose(Screen screen) {
        ItemStack gunItem = mainHandItem();
        for (PaintEditorEntry entry : PAINT_EDITORS) {
            try {
                entry.onRefitClose(screen, gunItem);
            } catch (RuntimeException error) {
                CgcmOverrider.LOGGER.warn("[cgcmoverrider] Paint editor close hook failed: {}",
                        error.getMessage());
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void applySlotOffsets(Screen screen) {
        AttachmentCategory currentCategory = RefitScreenTransformState.get().getCurrentTransformType();
        for (GuiEventListener child : screen.children()) {
            SlotOffset offset = null;
            if (child instanceof AttachmentCategorySlot categorySlot) {
                offset = resolveCategoryOffset(categorySlot.getCategory());
            } else if (child instanceof InventoryAttachmentSlot inventorySlot) {
                offset = resolveInventoryOffset(currentCategory, inventorySlot.getSlotIndex());
            } else if (child instanceof RefitUnloadButton || child instanceof RefitTurnPageButton) {
                offset = resolveCategoryOffset(currentCategory);
            }
            if (offset != null && (offset.x() != 0 || offset.y() != 0)
                    && child instanceof AbstractWidget widget) {
                widget.setX(widget.getX() + offset.x());
                widget.setY(widget.getY() + offset.y());
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static SlotOffset resolveCategoryOffset(AttachmentCategory category) {
        int x = 0;
        int y = 0;
        for (SlotOffsetProvider provider : SLOT_OFFSET_PROVIDERS) {
            SlotOffset offset = provider.categorySlotOffset(category);
            if (offset != null) {
                x += offset.x();
                y += offset.y();
            }
        }
        return new SlotOffset(x, y);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static SlotOffset resolveInventoryOffset(AttachmentCategory category, int slotIndex) {
        int x = 0;
        int y = 0;
        for (SlotOffsetProvider provider : SLOT_OFFSET_PROVIDERS) {
            SlotOffset offset = provider.inventorySlotOffset(category, slotIndex);
            if (offset != null) {
                x += offset.x();
                y += offset.y();
            }
        }
        return new SlotOffset(x, y);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static ItemStack mainHandItem() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return ItemStack.EMPTY;
        }
        return mc.player.getMainHandItem();
    }
}
