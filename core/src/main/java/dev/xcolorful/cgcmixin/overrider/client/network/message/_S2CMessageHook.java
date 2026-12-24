package dev.xcolorful.cgcmixin.overrider.client.network.message;

import dev.xcolorful.cgcmixin.overrider.client.hook.ClientHookManager;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.network.message.S2CMessageHook;

@NeedHumanReview
@PureAiGenerated
public final class _S2CMessageHook {

    private _S2CMessageHook() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void apply(S2CMessageHook message) {
        ClientHookManager.processHook(message.hook());
    }
}
