package dev.xcolorful.cgcmixin.overrider.client.shake;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import org.jetbrains.annotations.Nullable;

import java.util.Random;

/**
 * 单条客户端镜头抖动，对应上游 {@code group.taczexpands.client.util.Shake}。
 * <p>
 * 与上游在渲染帧直接改写玩家朝向不同，这里只按当前时间采样俯仰/偏航偏移量，
 * 由 {@link ShakeManager} 在 CGC 相机角度事件中叠加，避免与 CGC 相机计算和光影环境冲突。
 */
@NeedHumanReview
@PureAiGenerated
public final class Shake {

    private static final double TWO_PI = Math.PI * 2.0;

    private final Random random = new Random();
    private float amplitudeYRot;
    private float amplitudeXRot;
    private float frequencyHz;
    private final float randomness;
    private final boolean dynamicPhaseOffset;
    private float phaseOffsetYRot;
    private float phaseOffsetXRot;
    private final long startTime;
    private final long endTime;
    private int periodCount;
    private long lastFrameTime;
    private double phase;

    public Shake(float amplitudeYRot, float amplitudeXRot, long durationMillis,
                 float frequencyHz, float randomness, boolean dynamicPhaseOffset,
                 @Nullable Float phaseOffsetYRot, @Nullable Float phaseOffsetXRot,
                 long delayMillis) {
        this.amplitudeYRot = amplitudeYRot;
        this.amplitudeXRot = amplitudeXRot;
        this.frequencyHz = frequencyHz;
        this.randomness = randomness;
        this.dynamicPhaseOffset = dynamicPhaseOffset;
        this.phaseOffsetYRot = phaseOffsetYRot != null ? phaseOffsetYRot : (float) (this.random.nextDouble() * TWO_PI);
        this.phaseOffsetXRot = phaseOffsetXRot != null ? phaseOffsetXRot : (float) (this.random.nextDouble() * TWO_PI);
        this.startTime = System.currentTimeMillis() + delayMillis;
        this.endTime = this.startTime + durationMillis;
        this.lastFrameTime = this.startTime;
    }

    @NeedHumanReview
    @PureAiGenerated
    public void setAmplitudeYRot(float amplitudeYRot) {
        this.amplitudeYRot = amplitudeYRot;
    }

    @NeedHumanReview
    @PureAiGenerated
    public void setAmplitudeXRot(float amplitudeXRot) {
        this.amplitudeXRot = amplitudeXRot;
    }

    @NeedHumanReview
    @PureAiGenerated
    public void setFrequencyHz(float frequencyHz) {
        this.frequencyHz = frequencyHz;
    }

    /**
     * 按帧时间采样偏移量。
     *
     * @return {@code [pitchOffset, yawOffset]}；抖动已结束时返回 {@code null}；等待延迟期间返回零偏移
     */
    @NeedHumanReview
    @PureAiGenerated
    public float @Nullable [] sample(long frameCurrentTimeMillis) {
        if (frameCurrentTimeMillis > this.endTime) {
            return null;
        }
        if (frameCurrentTimeMillis < this.startTime) {
            return new float[]{0.0f, 0.0f};
        }

        this.phase += TWO_PI * this.frequencyHz * (frameCurrentTimeMillis - this.lastFrameTime) / 1000.0;
        this.lastFrameTime = frameCurrentTimeMillis;
        int currentPeriodCount = (int) (this.phase / TWO_PI);
        if (currentPeriodCount > this.periodCount) {
            if (this.dynamicPhaseOffset) {
                this.phaseOffsetXRot = (float) (this.random.nextDouble() * TWO_PI);
                this.phaseOffsetYRot = (float) (this.random.nextDouble() * TWO_PI);
            }
            this.periodCount = currentPeriodCount;
        }

        float sineX = (float) Math.sin(this.phase + this.phaseOffsetXRot) * this.amplitudeXRot;
        float sineY = (float) Math.cos(this.phase + this.phaseOffsetYRot) * this.amplitudeYRot;
        float randomX = (this.random.nextFloat() - 0.5f) * 2f * this.amplitudeXRot * this.randomness;
        float randomY = (this.random.nextFloat() - 0.5f) * 2f * this.amplitudeYRot * this.randomness;
        return new float[]{sineX + randomX, sineY + randomY};
    }
}
