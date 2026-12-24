package dev.xcolorful.cgcmixin.overrider.core.breakprogress;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;

/**
 * 单个方块的累积破坏进度（对应上游 {@code BlockHolder}）。
 * <p>
 * {@code progress} 范围为 {@code [0, 1)} 时通过原版破坏进度（裂纹）阶段同步给客户端，
 * 每阶段为 10% 进度；{@code 1} 表示方块已破坏，{@code getStage()} 返回 {@code -1} 用于清除裂纹。
 */
@NeedHumanReview
@PureAiGenerated
public final class BlockHolder {

    private float progress = 0.0f;
    private int lastUpdated = 0;

    public BlockHolder() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public float getProgress() {
        return this.progress;
    }

    @NeedHumanReview
    @PureAiGenerated
    public void setProgress(float progress) {
        this.progress = progress;
    }

    @NeedHumanReview
    @PureAiGenerated
    public int getLastUpdated() {
        return this.lastUpdated;
    }

    @NeedHumanReview
    @PureAiGenerated
    public void setLastUpdated(int lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    /**
     * 原版 {@code ClientboundBlockDestructionPacket} 的裂纹阶段：0–9 对应 10%–100% 进度，超出 [0, 1) 返回 -1 清除。
     */
    @NeedHumanReview
    @PureAiGenerated
    public int getStage() {
        if (this.progress < 0.0f || this.progress >= 1.0f) {
            return -1;
        }
        return Math.min(9, Math.max(0, (int) (this.progress * 10.0f)));
    }
}
