package dev.xcolorful.cgcmixin.overrider.client.network.message.projectile;

import dev.xcolorful.cgcmixin.overrider.client.camera.MissileCameraController;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.network.message.projectile.S2CMessageMissileSync;

@NeedHumanReview
@PureAiGenerated
public final class _S2CMessageMissileSync {

    private _S2CMessageMissileSync() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void apply(S2CMessageMissileSync message) {
        MissileCameraController.onSync(message);
    }
}
