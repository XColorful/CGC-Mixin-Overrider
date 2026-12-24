package dev.xcolorful.cgcmixin.overrider.client.network.message.camera;

import dev.xcolorful.cgcmixin.overrider.client.camera.RemoteCameraSession;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.network.message.camera.S2CMessageRemoteCamera;

@NeedHumanReview
@PureAiGenerated
public final class _S2CMessageRemoteCamera {

    private _S2CMessageRemoteCamera() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void apply(S2CMessageRemoteCamera message) {
        if (!message.active()) {
            RemoteCameraSession.close(false);
            return;
        }
        RemoteCameraSession.apply(message);
    }
}
