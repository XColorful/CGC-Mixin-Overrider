package dev.xcolorful.cgcmixin.overrider.core.paint;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;

import java.util.Arrays;

/**
 * F20 涂装量化状态（对应上游 {@code PaintState}）。
 * <p>
 * 15 个整数 {@code q} 依次表示 R/G/B 区域的 H/S/V/纹样混合，以及 R/G/B 纹样缩放；
 * 取值 {@code -1} 表示使用配方预设值，其余为 {@code 0..65535} 的量化值。
 * NBT 布局沿用上游：配件自定义数据标签下的 {@code Extras.Paint{Version:2,Q:int[]}}，
 * 并兼容读取 v1 的 12 项数组（缺失的 3 项纹样缩放补 {@code -1}）。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F20 涂装系统：15 维量化状态与 NBT v1/v2 读写"})
public final class PaintState {

    public static final int VERSION = 2;
    public static final int SIZE = 15;
    public static final int MAX_Q = 65535;
    public static final PaintState DEFAULT;

    static {
        int[] q = new int[SIZE];
        Arrays.fill(q, -1);
        DEFAULT = new PaintState(q);
    }

    private final int[] q;

    @NeedHumanReview
    @PureAiGenerated
    public static int index(int region, int axis) {
        if (region < 0 || region > 2) {
            throw new IndexOutOfBoundsException(region);
        }
        if (axis < 0 || axis > 4) {
            throw new IndexOutOfBoundsException(axis);
        }
        return axis == 4 ? 12 + region : region * 4 + axis;
    }

    public PaintState(int[] values) {
        if (values == null || values.length != SIZE) {
            throw new IllegalArgumentException("Paint Q length");
        }
        this.q = values.clone();
        for (int value : this.q) {
            if (!isValidQ(value)) {
                throw new IllegalArgumentException("Paint Q range");
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isValidQ(int value) {
        return value >= -1 && value <= MAX_Q;
    }

    @NeedHumanReview
    @PureAiGenerated
    public int q(int index) {
        return this.q[index];
    }

    @NeedHumanReview
    @PureAiGenerated
    public int[] values() {
        return this.q.clone();
    }

    @NeedHumanReview
    @PureAiGenerated
    public PaintState with(int index, int value) {
        int[] next = values();
        next[index] = value;
        return new PaintState(next);
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean isDefault() {
        return equals(DEFAULT);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static PaintState read(CompoundTag attachmentTag) {
        if (attachmentTag == null || !attachmentTag.contains("Extras", Tag.TAG_COMPOUND)) {
            return DEFAULT;
        }
        CompoundTag extras = attachmentTag.getCompound("Extras");
        if (!extras.contains("Paint", Tag.TAG_COMPOUND)) {
            return DEFAULT;
        }
        CompoundTag paint = extras.getCompound("Paint");
        if (!paint.contains("Version", Tag.TAG_INT) || !paint.contains("Q", Tag.TAG_INT_ARRAY)) {
            return DEFAULT;
        }
        int version = paint.getInt("Version");
        int[] values = paint.getIntArray("Q");
        if (version == 1 && values.length == 12) {
            values = Arrays.copyOf(values, SIZE);
            Arrays.fill(values, 12, SIZE, -1);
        } else if (version != VERSION || values.length != SIZE) {
            return DEFAULT;
        }
        try {
            return new PaintState(values);
        } catch (IllegalArgumentException invalid) {
            return DEFAULT;
        }
    }

    /**
     * 写入或移除 {@code Extras.Paint}，保留同级其他标签（如生成/原厂标记）。
     */
    @NeedHumanReview
    @PureAiGenerated
    public void write(CompoundTag attachmentTag) {
        if (attachmentTag == null) {
            throw new IllegalArgumentException("Missing installed attachment tag");
        }
        if (isDefault()) {
            if (attachmentTag.contains("Extras", Tag.TAG_COMPOUND)) {
                attachmentTag.getCompound("Extras").remove("Paint");
            }
            return;
        }
        CompoundTag extras = attachmentTag.contains("Extras", Tag.TAG_COMPOUND)
                ? attachmentTag.getCompound("Extras") : new CompoundTag();
        CompoundTag paint = new CompoundTag();
        paint.putInt("Version", VERSION);
        paint.putIntArray("Q", values());
        extras.put("Paint", paint);
        attachmentTag.put("Extras", extras);
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public boolean equals(Object other) {
        return other instanceof PaintState state && Arrays.equals(this.q, state.q);
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public int hashCode() {
        return Arrays.hashCode(this.q);
    }
}
