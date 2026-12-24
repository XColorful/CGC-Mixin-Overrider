package dev.xcolorful.cgcmixin.overrider.core.shake;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import org.jetbrains.annotations.Nullable;

/**
 * 服务端下发的一次性镜头抖动参数（对应上游 {@code S2CShake}）。
 */
@NeedHumanReview
@PureAiGenerated
public record ShakeSpec(
        float amplitudeYRot,
        float amplitudeXRot,
        long durationMillis,
        float frequencyHz,
        float randomness,
        boolean dynamicPhaseOffset,
        @Nullable Float phaseOffsetYRot,
        @Nullable Float phaseOffsetXRot
) {
}
