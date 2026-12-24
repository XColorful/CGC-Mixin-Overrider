package dev.xcolorful.cgcmixin.overrider.client.network.message.gun;

import dev.xcolorful.cgcmixin.overrider.client.input.ClientGunSwitchState;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.network.message.gun.S2CMessageGunSwitchState;

@NeedHumanReview
@PureAiGenerated
public final class _S2CMessageGunSwitchState {

    private _S2CMessageGunSwitchState() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void apply(S2CMessageGunSwitchState message) {
        ClientGunSwitchState.apply(message);
    }
}
