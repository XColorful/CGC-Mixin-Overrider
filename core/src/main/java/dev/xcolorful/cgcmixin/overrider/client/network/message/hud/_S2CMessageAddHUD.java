package dev.xcolorful.cgcmixin.overrider.client.network.message.hud;

import dev.xcolorful.cgcmixin.overrider.client.gui.CustomHUDOverlay;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.network.message.hud.S2CMessageAddHUD;

@NeedHumanReview
@PureAiGenerated
public final class _S2CMessageAddHUD {

    private _S2CMessageAddHUD() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void apply(S2CMessageAddHUD message) {
        CustomHUDOverlay.put(message.element());
    }
}
