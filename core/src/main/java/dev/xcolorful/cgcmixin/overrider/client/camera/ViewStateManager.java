package dev.xcolorful.cgcmixin.overrider.client.camera;

import dev.xcolorful.cgcmixin.overrider.client.render.surface.SurfaceRenderer;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.network.message.camera.C2SMessageViewState;
import dev.xcolorful.customgun.client.api.event.IRenderLevelStageEvent;
import dev.xcolorful.customgun.client.api.event.RenderLevelStage;
import dev.xcolorful.cgcmixin.overrider.core.util.SendUtils;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;

/**
 * F17 客户端视角状态采样（对应上游 {@code ViewStateManager}）。
 * <p>
 * 在 CGC {@code RENDER_LEVEL_STAGE_EVENT} 的 {@code AFTER_ENTITIES} 阶段每个客户端 tick 采样一次
 * 当前相机角度，当镜头路径或远程相机激活时通过 {@code C2SViewState} 上报服务端。
 */
@NeedHumanReview
@PureAiGenerated
public final class ViewStateManager {

    private static int lastSampleTick = Integer.MIN_VALUE;
    private static long sequence;

    private ViewStateManager() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void onRenderLevelStage(IRenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStage.AFTER_ENTITIES || SurfaceRenderer.isWorldPass()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || player.tickCount == lastSampleTick) {
            return;
        }
        Entity cameraEntity = mc.getCameraEntity();
        C2SMessageViewState.Source source;
        if (RemoteCameraSession.isActive() && cameraEntity != null
                && cameraEntity.getId() == RemoteCameraSession.getBoundEntityId()) {
            source = C2SMessageViewState.Source.REMOTE_PROJECTILE;
        } else if (CameraManager.isModified()) {
            source = C2SMessageViewState.Source.CAMERA_PATH;
        } else {
            return;
        }
        lastSampleTick = player.tickCount;
        sequence++;
        Camera camera = mc.gameRenderer.getMainCamera();
        SendUtils.sendMessageToServer(new C2SMessageViewState(
                source,
                0.0,
                0.0,
                0.0,
                camera.getYRot(),
                camera.getXRot(),
                source == C2SMessageViewState.Source.REMOTE_PROJECTILE
                        ? RemoteCameraSession.getBoundEntityId() : null,
                source == C2SMessageViewState.Source.CAMERA_PATH
                        ? CameraManager.getSessionId() : null,
                sequence));
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void reset() {
        lastSampleTick = Integer.MIN_VALUE;
        sequence = 0L;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void invalidateSample() {
        lastSampleTick = Integer.MIN_VALUE;
    }
}
