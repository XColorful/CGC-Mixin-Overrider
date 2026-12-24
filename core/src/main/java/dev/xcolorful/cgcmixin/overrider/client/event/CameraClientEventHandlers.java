package dev.xcolorful.cgcmixin.overrider.client.event;

import dev.xcolorful.cgcmixin.overrider.client.camera.CameraManager;
import dev.xcolorful.cgcmixin.overrider.client.camera.MissileCameraController;
import dev.xcolorful.cgcmixin.overrider.client.camera.RemoteCameraSession;
import dev.xcolorful.cgcmixin.overrider.client.camera.ViewStateManager;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.api.event.IClientTickEvent;
import dev.xcolorful.customgun.client.api.event.IComputeCameraAnglesEvent;
import dev.xcolorful.customgun.client.api.event.IRenderLevelStageEvent;
import dev.xcolorful.customgun.core.api.event.EventPriority;
import dev.xcolorful.customgun.core.api.event.EventType;
import dev.xcolorful.customgun.core.api.event.IEvent;
import dev.xcolorful.customgun.core.api.event.IEventHandler;
import dev.xcolorful.customgun.core.api.event.IEventRegister;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;

/**
 * F17 客户端事件接入：
 * <ul>
 *     <li>{@code CLIENT_TICK_EVENT}：清理镜头路径与远程相机失效会话；</li>
 *     <li>{@code COMPUTE_CAMERA_ANGLES_EVENT}（LOWEST）：镜头路径覆盖相机位置/角度，远程相机按目标实体运动方向覆盖角度；</li>
 *     <li>{@code RENDER_LEVEL_STAGE_EVENT}：AFTER_ENTITIES 阶段采样视角并通过 {@code C2SViewState} 上报。</li>
 * </ul>
 */
@NeedHumanReview
@PureAiGenerated
public final class CameraClientEventHandlers implements IEventHandler {

    private static final CameraClientEventHandlers INSTANCE = new CameraClientEventHandlers();

    private CameraClientEventHandlers() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void registerAll(IEventRegister register) {
        register.register(INSTANCE, EventType.CLIENT_TICK_EVENT, EventPriority.NORMAL, false);
        register.register(INSTANCE, EventType.COMPUTE_CAMERA_ANGLES_EVENT, EventPriority.LOWEST, false);
        register.register(INSTANCE, EventType.RENDER_LEVEL_STAGE_EVENT, EventPriority.NORMAL, false);
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public String getEventHandlerName() {
        return "cgcmoverrider-client-camera";
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void handleEvent(EventType eventType, IEvent event) {
        switch (eventType) {
            case CLIENT_TICK_EVENT -> {
                if (event instanceof IClientTickEvent) {
                    CameraManager.onClientTick();
                    MissileCameraController.onClientTick();
                    RemoteCameraSession.onClientTick();
                }
            }
            case COMPUTE_CAMERA_ANGLES_EVENT -> {
                if (event instanceof IComputeCameraAnglesEvent cameraEvent) {
                    onComputeCameraAngles(cameraEvent);
                }
            }
            case RENDER_LEVEL_STAGE_EVENT -> {
                if (event instanceof IRenderLevelStageEvent renderEvent) {
                    ViewStateManager.onRenderLevelStage(renderEvent);
                }
            }
            default -> {
            }
        }
    }

    private static void onComputeCameraAngles(IComputeCameraAnglesEvent event) {
        CameraManager.applyToCamera(event);
        if (MissileCameraController.applyToCamera(event)) {
            return;
        }
        if (CameraManager.isModified() || !RemoteCameraSession.isActive()) {
            return;
        }
        Entity cameraEntity = Minecraft.getInstance().getCameraEntity();
        if (cameraEntity == null) {
            return;
        }
        float[] angles = RemoteCameraSession.resolveCameraAngles(cameraEntity, (float) event.getPartialTick());
        event.setYaw(angles[0]);
        event.setPitch(angles[1]);
        event.setRoll(0.0f);
    }
}
