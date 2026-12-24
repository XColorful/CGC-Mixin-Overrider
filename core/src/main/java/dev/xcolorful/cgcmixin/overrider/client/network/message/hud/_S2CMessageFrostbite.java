package dev.xcolorful.cgcmixin.overrider.client.network.message.hud;

import dev.xcolorful.cgcmixin.overrider.client.gui.FrostbiteOverlay;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.network.message.hud.S2CMessageFrostbite;

@NeedHumanReview
@PureAiGenerated
public final class _S2CMessageFrostbite {

    private _S2CMessageFrostbite() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void apply(S2CMessageFrostbite message) {
        FrostbiteOverlay.setTime(message.ticks());
    }
}
