package dev.xcolorful.cgcmixin.overrider.client.network.message.hud;

import dev.xcolorful.cgcmixin.overrider.client.gui.CustomHUDOverlay;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.network.message.hud.S2CMessageRemoveHUD;

@NeedHumanReview
@PureAiGenerated
public final class _S2CMessageRemoveHUD {

    private _S2CMessageRemoveHUD() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void apply(S2CMessageRemoveHUD message) {
        CustomHUDOverlay.remove(message.identifier());
    }
}
