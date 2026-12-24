package dev.xcolorful.cgcmixin.overrider.client.network.message.shake;

import dev.xcolorful.cgcmixin.overrider.client.shake.Shake;
import dev.xcolorful.cgcmixin.overrider.client.shake.ShakeManager;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.network.message.shake.S2CMessageShake;

@NeedHumanReview
@PureAiGenerated
public final class _S2CMessageShake {

    private _S2CMessageShake() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void apply(S2CMessageShake message) {
        ShakeManager.add(new Shake(
                message.amplitudeYRot(),
                message.amplitudeXRot(),
                message.durationMillis(),
                message.frequencyHz(),
                message.randomness(),
                message.dynamicPhaseOffset(),
                message.phaseOffsetYRot(),
                message.phaseOffsetXRot(),
                0L
        ));
    }
}
