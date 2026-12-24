package dev.xcolorful.cgcmixin.overrider.core.hud;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.network.FriendlyByteBuf;
import org.jetbrains.annotations.Nullable;

/**
 * 服务端下发的自定义 HUD 元素（对应上游 {@code S2CAddHUD}）。
 * <p>
 * 渲染参数与字段含义沿用上游：屏幕空间按锚点偏移，世界空间在每帧投影到屏幕；
 * {@code imagePath}/{@code text} 为空时不绘制对应内容。{@code feed} 预留给 F09/表面渲染，
 * 当前客户端只保存该字段，不参与纹理替换。
 */
@NeedHumanReview
@PureAiGenerated
public record HudElement(
        String identifier,
        RenderSpace renderSpace,
        Alignment alignment,
        Anchor anchor,
        double x,
        double y,
        double z,
        float scale,
        @Nullable String text,
        @Nullable String imagePath,
        int imageWidth,
        int imageHeight,
        @Nullable Anchor pivot,
        @Nullable String feed
) {

    @NeedHumanReview
    @PureAiGenerated
    public enum RenderSpace {
        WORLD,
        SCREEN
    }

    @NeedHumanReview
    @PureAiGenerated
    public enum Alignment {
        LEFT,
        CENTER,
        RIGHT
    }

    /**
     * 九宫格锚点，与上游 {@code S2CAddHUD.Anchor} 一致。
     */
    @NeedHumanReview
    @PureAiGenerated
    public enum Anchor {
        TOP_LEFT,
        TOP_CENTER,
        TOP_RIGHT,
        CENTER_LEFT,
        CENTER,
        CENTER_RIGHT,
        BOTTOM_LEFT,
        BOTTOM_CENTER,
        BOTTOM_RIGHT
    }

    public HudElement {
        if (identifier == null || identifier.isEmpty()) {
            throw new IllegalArgumentException("identifier must not be empty");
        }
        if (renderSpace == null) {
            renderSpace = RenderSpace.SCREEN;
        }
        if (alignment == null) {
            alignment = Alignment.CENTER;
        }
        if (anchor == null) {
            anchor = Anchor.CENTER;
        }
        if (!Float.isFinite(scale) || scale <= 0.0f) {
            scale = 1.0f;
        }
        if (imageWidth <= 0) {
            imageWidth = 256;
        }
        if (imageHeight <= 0) {
            imageHeight = 256;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public void encode(FriendlyByteBuf buffer) {
        buffer.writeUtf(this.identifier);
        buffer.writeVarInt(this.renderSpace.ordinal());
        buffer.writeVarInt(this.alignment.ordinal());
        buffer.writeVarInt(this.anchor.ordinal());
        buffer.writeDouble(this.x);
        buffer.writeDouble(this.y);
        buffer.writeDouble(this.z);
        buffer.writeFloat(this.scale);
        writeNullableString(buffer, this.text);
        writeNullableString(buffer, this.imagePath);
        buffer.writeVarInt(this.imageWidth);
        buffer.writeVarInt(this.imageHeight);
        buffer.writeBoolean(this.pivot != null);
        if (this.pivot != null) {
            buffer.writeVarInt(this.pivot.ordinal());
        }
        writeNullableString(buffer, this.feed);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static HudElement decode(FriendlyByteBuf buffer) {
        String identifier = buffer.readUtf();
        RenderSpace renderSpace = enumOrDefault(RenderSpace.values(), buffer.readVarInt(), RenderSpace.SCREEN);
        Alignment alignment = enumOrDefault(Alignment.values(), buffer.readVarInt(), Alignment.CENTER);
        Anchor anchor = enumOrDefault(Anchor.values(), buffer.readVarInt(), Anchor.CENTER);
        double x = buffer.readDouble();
        double y = buffer.readDouble();
        double z = buffer.readDouble();
        float scale = buffer.readFloat();
        String text = readNullableString(buffer);
        String imagePath = readNullableString(buffer);
        int imageWidth = Math.max(1, buffer.readVarInt());
        int imageHeight = Math.max(1, buffer.readVarInt());
        Anchor pivot = buffer.readBoolean()
                ? enumOrDefault(Anchor.values(), buffer.readVarInt(), Anchor.CENTER) : null;
        String feed = readNullableString(buffer);
        return new HudElement(identifier, renderSpace, alignment, anchor, x, y, z, scale,
                text, imagePath, imageWidth, imageHeight, pivot, feed);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void writeNullableString(FriendlyByteBuf buffer, @Nullable String value) {
        buffer.writeBoolean(value != null);
        if (value != null) {
            buffer.writeUtf(value);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static @Nullable String readNullableString(FriendlyByteBuf buffer) {
        return buffer.readBoolean() ? buffer.readUtf() : null;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static <E> E enumOrDefault(E[] values, int ordinal, E fallback) {
        return ordinal >= 0 && ordinal < values.length ? values[ordinal] : fallback;
    }
}
