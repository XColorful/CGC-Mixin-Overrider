package dev.xcolorful.cgcmixin.overrider.client.network.message.camera;

import dev.xcolorful.cgcmixin.overrider.client.camera.CameraManager;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.network.message.camera.S2CMessageCameraPath;

@NeedHumanReview
@PureAiGenerated
public final class _S2CMessageCameraPath {

    private _S2CMessageCameraPath() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void apply(S2CMessageCameraPath message) {
        if (message.cameraPathList().size() < 2) {
            CameraManager.reset(false);
            return;
        }
        CameraManager.start(message.cameraPathList(), message.allowMove(), message.allowRotate(), message.sessionId());
    }
}
