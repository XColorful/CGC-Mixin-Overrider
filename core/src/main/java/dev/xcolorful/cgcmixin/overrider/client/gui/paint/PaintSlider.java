package dev.xcolorful.cgcmixin.overrider.client.gui.paint;

import dev.xcolorful.cgcmixin.overrider.client.paint.PaintParameters;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;

import java.util.function.DoubleConsumer;
import java.util.function.DoubleToIntFunction;

/**
 * F20 涂装编辑器滑块（对应上游 {@code PaintSlider}；上游继承 ForgeSlider，
 * 这里改用原版 {@link AbstractWidget} 实现相同外观与输入行为）。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F20 涂装系统：不依赖 Forge 的编辑器滑块，保留预设刻度与轨道着色"})
final class PaintSlider extends AbstractWidget {

    static final int HEIGHT = 20;
    private static final int TRACK_Y = 12;
    private static final int TRACK_H = 4;

    @NeedHumanReview
    @PureAiGenerated
    enum Format {
        HUE(1, "°", 0),
        PERCENT(100, "%", 1),
        SCALE(1, "×", 2);

        final double factor;
        final String suffix;
        final int precision;

        Format(double factor, String suffix, int precision) {
            this.factor = factor;
            this.suffix = suffix;
            this.precision = precision;
        }

        @NeedHumanReview
        @PureAiGenerated
        static Format forAxis(int axis) {
            return switch (axis) {
                case 0 -> HUE;
                case 1, 2, 3 -> PERCENT;
                case 4 -> SCALE;
                default -> throw new IndexOutOfBoundsException(axis);
            };
        }
    }

    private final Component label;
    private final double minValue;
    private final double maxValue;
    private final int precision;
    private final String suffix;
    private final DoubleConsumer changed;
    private final boolean hue;
    private double value;
    private DoubleToIntFunction track;
    private double presetMark = -1;

    PaintSlider(
            int x,
            int y,
            int width,
            Component label,
            double min,
            double max,
            double initial,
            Format format,
            DoubleConsumer changed) {
        super(x, y, width, HEIGHT, label);
        this.label = label;
        this.minValue = min;
        this.maxValue = max;
        this.value = Math.max(min, Math.min(max, initial));
        this.precision = format.precision;
        this.suffix = format.suffix;
        this.changed = changed;
        this.hue = format == Format.HUE;
        if (this.hue) {
            this.track = t -> PaintParameters.fromHsv(this.minValue + (this.maxValue - this.minValue) * t, 0.85, 0.95);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    PaintSlider track(DoubleToIntFunction track) {
        this.track = track;
        return this;
    }

    @NeedHumanReview
    @PureAiGenerated
    PaintSlider presetMark(double fraction) {
        this.presetMark = fraction;
        return this;
    }

    @NeedHumanReview
    @PureAiGenerated
    double getValue() {
        return this.value;
    }

    @NeedHumanReview
    @PureAiGenerated
    private double normalized() {
        return this.maxValue > this.minValue
                ? (this.value - this.minValue) / (this.maxValue - this.minValue) : 0.0;
    }

    @NeedHumanReview
    @PureAiGenerated
    private void setValue(double next) {
        double clamped = Math.max(this.minValue, Math.min(this.maxValue, next));
        if (clamped != this.value) {
            this.value = clamped;
            if (this.changed != null) {
                this.changed.accept(this.value);
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private void setValueFromMouse(double mouseX) {
        double fraction = (mouseX - (this.getX() + 4)) / (this.width - 8);
        this.setValue(this.minValue + (this.maxValue - this.minValue) * Math.max(0, Math.min(1, fraction)));
    }

    @NeedHumanReview
    @PureAiGenerated
    private String valueString() {
        return String.format(java.util.Locale.ROOT, "%." + Math.max(0, Math.min(10, this.precision)) + "f", this.value);
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void onClick(double mouseX, double mouseY) {
        this.setValueFromMouse(mouseX);
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    protected void onDrag(double mouseX, double mouseY, double dragX, double dragY) {
        this.setValueFromMouse(mouseX);
        super.onDrag(mouseX, mouseY, dragX, dragY);
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        var font = Minecraft.getInstance().font;
        var skin = PaintTheme.skin();
        boolean hot = this.active && this.isHoveredOrFocused();
        int x0 = this.getX();
        int y0 = this.getY();
        if (hot) {
            graphics.fill(x0, y0, x0 + this.width, y0 + this.height, (skin.hover() & 0xffffff) | 0x60000000);
        }
        String name = this.label.getString();
        if (name.endsWith(": ")) {
            name = name.substring(0, name.length() - 2);
        }
        String shown = this.valueString() + this.suffix;
        graphics.drawString(font, shown, x0 + this.width - 4 - font.width(shown), y0 + 2, skin.text(), false);
        graphics.drawString(font, PaintTheme.fit(font, name, this.width - 12 - font.width(shown)),
                x0 + 4, y0 + 2, this.isFocused() ? skin.accent() : skin.muted(), false);
        int th = skin.trackHeight();
        int left = x0 + 4;
        int right = x0 + this.width - 4;
        int top = y0 + TRACK_Y + (TRACK_H - th) / 2;
        int knob = left + (int) Math.round(this.normalized() * (right - left - 1));
        graphics.fill(left - 1, top - 1, right + 1, top + th + 1, 0xff000000);
        if (this.track != null) {
            PaintTheme.hGradient(graphics, left, top, right, top + th, this.track);
        } else {
            graphics.fill(left, top, right, top + th, skin.track());
            graphics.fill(left, top, knob, top + th, hot ? skin.accent() : (skin.accent() & 0xffffff) | 0xc0000000);
        }
        if (this.presetMark >= 0) {
            int mark = left + (int) Math.round(this.presetMark * (right - left - 1));
            graphics.fill(mark, top + th + 1, mark + 1, top + th + 3, skin.muted());
        }
        graphics.fill(knob - 2, top - 3, knob + 3, top + th + 3, 0xff000000);
        graphics.fill(knob - 1, top - 2, knob + 2, top + th + 2, hot ? 0xffffffff : 0xffd9dee5);
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (!this.active || !this.visible) {
            return false;
        }
        if (keyCode == 263 || keyCode == 262) {
            double step = (this.maxValue - this.minValue) / Math.max(1, this.width - 8);
            this.setValue(this.value + (keyCode == 263 ? -step : step));
            return true;
        }
        return false;
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    protected void updateWidgetNarration(NarrationElementOutput output) {
        this.defaultButtonNarrationText(output);
    }
}
