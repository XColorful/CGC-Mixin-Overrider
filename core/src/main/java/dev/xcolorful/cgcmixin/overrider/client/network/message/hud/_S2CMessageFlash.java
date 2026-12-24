package dev.xcolorful.cgcmixin.overrider.client.network.message.hud;

import dev.xcolorful.cgcmixin.overrider.client.gui.FlashOverlay;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.network.message.hud.S2CMessageFlash;

@NeedHumanReview
@PureAiGenerated
public final class _S2CMessageFlash {

    private _S2CMessageFlash() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void apply(S2CMessageFlash message) {
        FlashOverlay.startEffect(message.durationMillis(), message.fadeInMillis(),
                message.fadeOutMillis(), message.strength());
    }
}
