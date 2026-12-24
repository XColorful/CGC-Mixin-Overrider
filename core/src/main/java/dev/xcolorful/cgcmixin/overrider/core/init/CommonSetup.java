package dev.xcolorful.cgcmixin.overrider.core.init;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.network.NetworkHandler;

@NeedHumanReview
@PureAiGenerated
public final class CommonSetup {

    private static final CommonSetup INSTANCE = new CommonSetup();

    public static CommonSetup get() {
        return INSTANCE;
    }

    private CommonSetup() {
    }

    public void onCommonSetup() {
        NetworkHandler.get().registerMessages();
    }
}
