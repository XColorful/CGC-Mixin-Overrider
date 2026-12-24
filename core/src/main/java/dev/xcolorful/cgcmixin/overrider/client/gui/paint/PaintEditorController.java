package dev.xcolorful.cgcmixin.overrider.client.gui.paint;

import dev.xcolorful.customgun.core.util.InventoryUtils;
import dev.xcolorful.cgcmixin.overrider.client.config.PaintUiConfig;
import dev.xcolorful.cgcmixin.overrider.client.config.RuntimeConfig;
import dev.xcolorful.cgcmixin.overrider.client.gui.refit.PaintRefitScreenHost;
import dev.xcolorful.cgcmixin.overrider.client.paint.PaintConfig;
import dev.xcolorful.cgcmixin.overrider.client.render.paint.PaintPreviewCache;
import dev.xcolorful.cgcmixin.overrider.client.render.paint.PaintQueries;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtrasNbt;
import dev.xcolorful.cgcmixin.overrider.core.metadata.IndexMetadata;
import dev.xcolorful.cgcmixin.overrider.core.network.message.paint.C2SMessagePaintUpdate;
import dev.xcolorful.cgcmixin.overrider.core.paint.PaintState;
import dev.xcolorful.cgcmixin.overrider.core.paint.PaintUpdate;
import dev.xcolorful.customgun.client.animation.screen.RefitScreenTransformState;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.attachment.AttachmentCategory;
import dev.xcolorful.customgun.core.api.item.gun.IGunGetter;
import dev.xcolorful.cgcmixin.overrider.core.util.SendUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.IdentityHashMap;
import java.util.Map;

/**
 * F20 涂装编辑器控制器（对应上游 {@code PaintEditorController}）。
 * <p>
 * 负责改装界面的涂装入口、编辑目标校验、私有草稿与有序网络提交。
 * 与上游差异：CGC 没有 TaCZ 的属性示意图列，面板按 {@link PaintUiConfig.Layout}
 * 固定在左侧或右侧；提交走 {@link C2SMessagePaintUpdate}（ID 1030），
 * MODULE 分类来自 {@link IndexMetadata#getModuleCategory()}，转换状态来自
 * {@link RefitScreenTransformState}。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F20 涂装系统：改装界面涂装编辑器控制器（CGC API 适配）"})
public final class PaintEditorController {

    private final Screen screen;
    private final PaintRefitScreenHost host;
    private int slot;
    private String uuid;
    private ResourceLocation moduleLocation;
    private PaintState draft = PaintState.DEFAULT;
    private PaintState submitted = PaintState.DEFAULT;
    private PaintConfig.Recipe recipe;
    private boolean invalid = true;
    private boolean previewDirty;
    private long changedAt;
    private ItemStack preview = ItemStack.EMPTY;

    private static final int PAINT_Y = 11;
    private static final int PAINT_W = 210;
    private boolean paintMode;
    private int paintX;
    private PaintEditorPanel panel;
    private Button toggle;
    private int coveredHeight = -1;
    private final Map<AbstractWidget, boolean[]> covered = new IdentityHashMap<>();

    public PaintEditorController(Screen screen, PaintRefitScreenHost host) {
        this.screen = screen;
        this.host = host;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean supports(ItemStack gun) {
        if (IGunGetter.fromItemStack(gun) == null) {
            return false;
        }
        String uuid = GunExtrasNbt.getGunUuid(gun);
        return uuid != null && !uuid.isEmpty() && hasRegions(PaintQueries.editableRegions(gun));
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean hasRegions(boolean[] regions) {
        return regions[0] || regions[1] || regions[2];
    }

    @NeedHumanReview
    @PureAiGenerated
    public void invalidateIfModule(int gunSlot, AttachmentCategory category) {
        Minecraft mc = Minecraft.getInstance();
        if (IndexMetadata.isModuleCategory(category)
                && mc.player != null
                && InventoryUtils.getSelectedSlot(mc.player.getInventory()) == gunSlot
                && mc.screen == this.screen) {
            this.host.cgcmoverrider$invalidatePaint();
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private @Nullable PaintEditorPanel open(int x, int y, int width) {
        var player = Minecraft.getInstance().player;
        if (player == null) {
            return null;
        }
        ItemStack gun = player.getMainHandItem();
        @Nullable IGun accessor = IGunGetter.fromItemStack(gun);
        if (accessor == null) {
            return null;
        }
        AttachmentCategory module = IndexMetadata.getModuleCategory();
        if (module == null || accessor.getAttachment(gun, module).isEmpty()) {
            return null;
        }
        String targetUuid = GunExtrasNbt.getGunUuid(gun);
        PaintConfig.Recipe current = PaintQueries.recipe(gun);
        boolean[] regions = PaintQueries.editableRegions(gun);
        if (targetUuid == null || targetUuid.isEmpty() || current == null || !hasRegions(regions)) {
            return null;
        }
        this.slot = InventoryUtils.getSelectedSlot(player.getInventory());
        this.uuid = targetUuid;
        this.moduleLocation = accessor.getAttachmentLocation(gun, module);
        CompoundTag tag = accessor.getAttachmentCustomDataTag(gun, module);
        this.draft = this.submitted = PaintState.read(tag);
        this.recipe = current;
        this.invalid = false;
        this.changedAt = 0;
        this.previewDirty = true;
        PaintEditorPanel next = new PaintEditorPanel(x, y, width, this);
        next.refresh(this.recipe, regions, labels(gun));
        return next;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static String[] labels(ItemStack gun) {
        return new String[] {
                PaintQueries.regionLabel(gun, 0),
                PaintQueries.regionLabel(gun, 1),
                PaintQueries.regionLabel(gun, 2)
        };
    }

    @NeedHumanReview
    @PureAiGenerated
    boolean targetValid() {
        if (this.invalid) {
            return false;
        }
        var player = Minecraft.getInstance().player;
        if (player == null || InventoryUtils.getSelectedSlot(player.getInventory()) != this.slot) {
            return false;
        }
        AttachmentCategory module = IndexMetadata.getModuleCategory();
        if (module == null) {
            return false;
        }
        ItemStack gun = player.getMainHandItem();
        @Nullable IGun accessor = IGunGetter.fromItemStack(gun);
        return accessor != null
                && this.uuid.equals(GunExtrasNbt.getGunUuid(gun))
                && this.moduleLocation != null
                && this.moduleLocation.equals(accessor.getAttachmentLocation(gun, module))
                && !accessor.getAttachment(gun, module).isEmpty();
    }

    @NeedHumanReview
    @PureAiGenerated
    private void invalidateSession() {
        this.invalid = true;
        this.preview = ItemStack.EMPTY;
        PaintPreviewCache.clear();
        if (this.panel != null) {
            this.panel.dispose();
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private void closeSession() {
        submit();
        invalidateSession();
    }

    @NeedHumanReview
    @PureAiGenerated
    PaintState draft() {
        return this.draft;
    }

    @NeedHumanReview
    @PureAiGenerated
    boolean pending() {
        return !this.draft.equals(this.submitted);
    }

    @NeedHumanReview
    @PureAiGenerated
    ItemStack preview() {
        return this.preview;
    }

    @NeedHumanReview
    @PureAiGenerated
    void setAxis(int index, int q) {
        setDraft(this.draft.with(index, q));
    }

    @NeedHumanReview
    @PureAiGenerated
    private void setDraft(PaintState next) {
        if (next.equals(this.draft)) {
            return;
        }
        this.draft = next;
        this.previewDirty = true;
        this.changedAt = System.nanoTime();
    }

    @NeedHumanReview
    @PureAiGenerated
    void reset() {
        setDraft(PaintState.DEFAULT);
    }

    @NeedHumanReview
    @PureAiGenerated
    void submit() {
        if (!RuntimeConfig.getEnablePaintSystem() || !targetValid() || !pending()) {
            return;
        }
        byte[] payload = new PaintUpdate(this.slot, this.uuid, this.moduleLocation, this.draft).encode();
        SendUtils.sendMessageToServer(new C2SMessagePaintUpdate(payload));
        this.submitted = this.draft;
    }

    @NeedHumanReview
    @PureAiGenerated
    boolean prepareFrame(boolean dragging) {
        if (!targetValid()) {
            return false;
        }
        ItemStack gun = Minecraft.getInstance().player.getMainHandItem();
        PaintConfig.Recipe current = PaintQueries.recipe(gun);
        if (current != this.recipe) {
            boolean[] regions = PaintQueries.editableRegions(gun);
            if (current == null || !hasRegions(regions)) {
                this.invalid = true;
                return false;
            }
            this.recipe = current;
            if (this.panel != null) {
                this.panel.refresh(this.recipe, regions, labels(gun));
            }
            this.previewDirty = true;
        }
        if (!dragging && this.changedAt != 0 && System.nanoTime() - this.changedAt >= 200_000_000L) {
            submit();
        }
        if (this.previewDirty) {
            AttachmentCategory module = IndexMetadata.getModuleCategory();
            if (module == null) {
                return false;
            }
            this.preview = gun.copy();
            @Nullable IGun accessor = IGunGetter.fromItemStack(this.preview);
            if (accessor == null) {
                return false;
            }
            CompoundTag tag = accessor.getAttachmentCustomDataTag(this.preview, module);
            if (tag == null) {
                return false;
            }
            this.draft.write(tag);
            accessor.setAttachmentCustomDataTag(this.preview, module, tag);
            PaintPreviewCache.begin(this.preview);
            this.previewDirty = false;
        }
        return true;
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean hasPointerCapture() {
        return this.panel != null && this.panel.hasPointerCapture();
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean mouseReleased(double x, double y, int button) {
        return this.panel != null && this.panel.mouseReleased(x, y, button);
    }

    @NeedHumanReview
    @PureAiGenerated
    public void initialize() {
        restoreCovered();
        this.paintMode = canPaint();
        if (!this.paintMode) {
            this.toggle = null;
            close();
            return;
        }
        if (this.panel != null && !targetValid()) {
            invalidate();
        }
        PaintUiConfig.Layout layout = PaintUiConfig.layout();
        if (layout == PaintUiConfig.Layout.LEFT) {
            this.paintX = 11;
        } else {
            // 右侧布局：贴近 CGC 右侧配件槽/背包列左缘。
            this.paintX = Math.max(5, this.screen.width - 120 - 2 * (78 + 4) - 4 - PAINT_W);
        }
        if (this.panel != null) {
            mount();
        }
        this.toggle = new PaintButton(
                this.paintX,
                PAINT_Y,
                PAINT_W,
                16,
                toggleText(),
                PaintButton.Style.TOGGLE,
                "✎",
                ignored -> {
                    if (this.panel != null) {
                        close();
                        if (this.toggle != null) {
                            this.toggle.setMessage(toggleText());
                        }
                    } else {
                        this.panel = open(this.paintX, PAINT_Y + 18, PAINT_W);
                        if (this.panel != null) {
                            mount();
                        }
                        if (this.toggle != null) {
                            this.toggle.setMessage(toggleText());
                        }
                    }
                }).lit(() -> this.panel != null);
        this.host.cgcmoverrider$addPaintWidget(this.toggle);
    }

    @NeedHumanReview
    @PureAiGenerated
    public void validate() {
        boolean available = canPaint();
        if (available != this.paintMode) {
            this.host.cgcmoverrider$rebuildPaintWidgets();
            return;
        }
        if (this.toggle != null) {
            this.toggle.visible = available;
            this.toggle.active = available;
        }
        if (this.panel != null) {
            if (!available || !targetValid()) {
                invalidate();
            } else if (this.coveredHeight != this.panel.getHeight()) {
                restoreCovered();
                cover();
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private boolean canPaint() {
        var player = Minecraft.getInstance().player;
        return RuntimeConfig.getEnablePaintSystem()
                && IndexMetadata.isModuleCategory(RefitScreenTransformState.get().getCurrentTransformType())
                && player != null
                && supports(player.getMainHandItem());
    }

    @NeedHumanReview
    @PureAiGenerated
    private Component toggleText() {
        return Component.translatable(
                this.panel == null
                        ? "gui.cgcmoverrider.paint.open"
                        : "gui.cgcmoverrider.paint.close");
    }

    @NeedHumanReview
    @PureAiGenerated
    private void mount() {
        PaintEditorPanel panel = this.panel;
        panel.relocate(this.paintX, PAINT_Y + 18);
        cover();
        this.host.cgcmoverrider$addPaintWidget(panel);
    }

    @NeedHumanReview
    @PureAiGenerated
    private void cover() {
        PaintEditorPanel panel = this.panel;
        this.coveredHeight = panel.getHeight();
        for (var child : this.screen.children()) {
            if (child instanceof AbstractWidget widget
                    && widget != panel
                    && widget != this.toggle
                    && widget.getX() < panel.getX() + panel.getWidth()
                    && widget.getX() + widget.getWidth() > panel.getX()
                    && widget.getY() < panel.getY() + panel.getHeight()
                    && widget.getY() + widget.getHeight() > panel.getY()) {
                this.covered.put(widget, new boolean[] {widget.visible, widget.active});
                widget.visible = false;
                widget.active = false;
                widget.setFocused(false);
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private void restoreCovered() {
        this.covered.forEach((widget, state) -> {
            widget.visible = state[0];
            widget.active = state[1];
        });
        this.covered.clear();
        this.coveredHeight = -1;
    }

    @NeedHumanReview
    @PureAiGenerated
    public void close() {
        if (this.panel != null) {
            closeSession();
            this.host.cgcmoverrider$removePaintWidget(this.panel);
            this.panel = null;
        }
        restoreCovered();
    }

    @NeedHumanReview
    @PureAiGenerated
    public void invalidate() {
        if (this.panel != null) {
            invalidateSession();
            this.host.cgcmoverrider$removePaintWidget(this.panel);
            this.panel = null;
        }
        restoreCovered();
        if (this.toggle != null) {
            this.toggle.setMessage(toggleText());
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public void closeOnScreenRemoved() {
        close();
        if (this.toggle != null) {
            this.host.cgcmoverrider$removePaintWidget(this.toggle);
            this.toggle = null;
        }
        restoreCovered();
    }
}
