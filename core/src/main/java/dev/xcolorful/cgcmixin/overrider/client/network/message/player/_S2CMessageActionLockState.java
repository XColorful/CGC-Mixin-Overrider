package dev.xcolorful.cgcmixin.overrider.client.network.message.player;

import dev.xcolorful.cgcmixin.overrider.client.input.ClientActionLockState;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.network.message.player.S2CMessageActionLockState;

@NeedHumanReview
@PureAiGenerated
public final class _S2CMessageActionLockState {

    private _S2CMessageActionLockState() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void apply(S2CMessageActionLockState message) {
        ClientActionLockState.apply(message.actions(), message.revision());
    }
}
