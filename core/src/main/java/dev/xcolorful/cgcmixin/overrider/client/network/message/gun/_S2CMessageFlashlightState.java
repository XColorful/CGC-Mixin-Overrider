package dev.xcolorful.cgcmixin.overrider.client.network.message.gun;

import dev.xcolorful.cgcmixin.overrider.client.render.flashlight.FlashlightClientState;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.network.message.gun.S2CMessageFlashlightState;

@NeedHumanReview
@PureAiGenerated
public final class _S2CMessageFlashlightState {

    private _S2CMessageFlashlightState() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void apply(S2CMessageFlashlightState message) {
        FlashlightClientState.apply(message);
    }
}
