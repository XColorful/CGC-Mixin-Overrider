package dev.xcolorful.cgcmixin.overrider.client.network.message.rotation;

import dev.xcolorful.cgcmixin.overrider.client.rotation.RotationController;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.network.message.rotation.S2CMessageForceRotation;

@NeedHumanReview
@PureAiGenerated
public final class _S2CMessageForceRotation {

    private _S2CMessageForceRotation() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void apply(S2CMessageForceRotation message) {
        RotationController.acceptForceRotation(message);
    }
}
