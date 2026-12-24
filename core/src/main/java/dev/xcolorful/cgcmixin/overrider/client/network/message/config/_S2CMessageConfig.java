package dev.xcolorful.cgcmixin.overrider.client.network.message.config;

import dev.xcolorful.cgcmixin.overrider.client.config.RuntimeConfig;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.network.message.config.S2CMessageConfig;

@NeedHumanReview
@PureAiGenerated
public final class _S2CMessageConfig {

    private _S2CMessageConfig() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void apply(S2CMessageConfig message) {
        RuntimeConfig.setDefaultBlockAimWhileReloading(message.defaultBlockAimWhileReloading());
        RuntimeConfig.setEnablePaintSystem(message.enablePaintSystem());
        RuntimeConfig.setEnableSurfaceSystem(message.enableSurfaceSystem());
    }
}
