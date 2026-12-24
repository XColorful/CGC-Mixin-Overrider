package dev.xcolorful.cgcmixin.overrider.client.network.message;

import dev.xcolorful.cgcmixin.overrider.client.rotation.RotationController;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.network.message.S2CMessageRotationState;

@NeedHumanReview
@PureAiGenerated
public final class _S2CMessageRotationState {

    private _S2CMessageRotationState() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void apply(S2CMessageRotationState message) {
        RotationController.acceptState(message);
    }
}
