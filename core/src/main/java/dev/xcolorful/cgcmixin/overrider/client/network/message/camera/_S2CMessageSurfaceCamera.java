package dev.xcolorful.cgcmixin.overrider.client.network.message.camera;

import dev.xcolorful.cgcmixin.overrider.client.render.surface.SurfaceEngine;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.network.message.camera.S2CMessageSurfaceCamera;

/**
 * F21 屏幕相机覆盖消息的客户端处理：交给渲染线程的 {@link SurfaceEngine}。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F21 屏幕画面系统：客户端应用屏幕相机覆盖/移除"})
public final class _S2CMessageSurfaceCamera {

    private _S2CMessageSurfaceCamera() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void apply(S2CMessageSurfaceCamera message) {
        if (message.remove()) {
            SurfaceEngine.removeCamera(message.identifier());
            return;
        }
        if (message.identifier() != null && message.update() != null) {
            SurfaceEngine.setCameraUpdate(message.identifier(), message.update());
        }
    }
}
