package dev.xcolorful.cgcmixin.overrider.client.network.message.hud;

import dev.xcolorful.cgcmixin.overrider.client.gui.TVOverlay;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.network.message.hud.S2CMessageTVOverlay;

@NeedHumanReview
@PureAiGenerated
public final class _S2CMessageTVOverlay {

    private _S2CMessageTVOverlay() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void apply(S2CMessageTVOverlay message) {
        TVOverlay.setState(message.active(), message.yaw(), message.speed(), message.maxSpeed(),
                message.relativeHeight(), message.texture());
    }
}
