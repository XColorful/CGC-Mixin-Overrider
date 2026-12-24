package dev.xcolorful.cgcmixin.overrider.client.network.message.shake;

import dev.xcolorful.cgcmixin.overrider.client.shake.ShakeManager;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;

@NeedHumanReview
@PureAiGenerated
public final class _S2CMessageStopShake {

    private _S2CMessageStopShake() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void apply() {
        ShakeManager.stopTriggeredShakes();
    }
}
