package dev.xcolorful.cgcmixin.overrider.client.network.message.hook;

import dev.xcolorful.cgcmixin.overrider.client.hook.ClientHookManager;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.network.message.hook.S2CMessageHook;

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
