package dev.xcolorful.cgcmixin.overrider.client.render.surface;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;

/**
 * F21 可选渲染后端接入点；所有调用必须在渲染线程上执行。
 * <p>
 * 1.20.1 默认使用原版离屏透视与 blit 合成；Iris/Oculus 光影包启用时通过
 * {@link #unavailable(String)} 或 {@link #shaderPackActive()} 降级为纯色/HUD 回退，
 * 真正的 PBR/后处理管线留待 F32。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F21 屏幕画面系统：可选渲染后端接口与光影降级能力"})
public interface SurfaceBackend {

    SurfaceBackend VANILLA = new SurfaceBackend() {
    };

    @NeedHumanReview
    @PureAiGenerated
    static SurfaceBackend unavailable(String reason) {
        return new SurfaceBackend() {
            @Override
            public String cameraUnavailableReason() {
                return reason;
            }
        };
    }

    @NeedHumanReview
    @PureAiGenerated
    static boolean shaderPackActive() {
        return SurfaceIrisPbr.isShaderPackInUse();
    }

    @NeedHumanReview
    @PureAiGenerated
    default boolean usesShaders(SurfaceDefinition.Camera camera) {
        return false;
    }

    @NeedHumanReview
    @PureAiGenerated
    default String cameraUnavailableReason() {
        return null;
    }

    @NeedHumanReview
    @PureAiGenerated
    default void configureCameraViews(boolean enabled) {
    }

    @NeedHumanReview
    @PureAiGenerated
    default void beginView() {
    }

    @NeedHumanReview
    @PureAiGenerated
    default void endView() {
    }

    @NeedHumanReview
    @PureAiGenerated
    default void restoreMain() {
    }

    @NeedHumanReview
    @PureAiGenerated
    default void release() {
    }
}
