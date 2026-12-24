package dev.xcolorful.cgcmixin.overrider.client.event;

import dev.xcolorful.cgcmixin.overrider.client.durability.DurabilityTooltipHandler;
import dev.xcolorful.cgcmixin.overrider.client.gui.refit.PaintInteractionGuard;
import dev.xcolorful.cgcmixin.overrider.client.hook.ClientHookManager;
import dev.xcolorful.cgcmixin.overrider.client.shake.ShakeManager;
import dev.xcolorful.cgcmixin.overrider.client.sound.DynamicSoundManager;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.api.event.IClientTickEvent;
import dev.xcolorful.customgun.client.api.event.IComputeCameraAnglesEvent;
import dev.xcolorful.customgun.client.api.event.IItemTooltipEvent;
import dev.xcolorful.customgun.client.api.event.IRenderLevelStageEvent;
import dev.xcolorful.customgun.core.api.event.EventPriority;
import dev.xcolorful.customgun.core.api.event.EventType;
import dev.xcolorful.customgun.core.api.event.IEvent;
import dev.xcolorful.customgun.core.api.event.IEventHandler;
import dev.xcolorful.customgun.core.api.event.IEventRegister;

/**
 * 客户端 CGC 事件处理器：客户端 tick 更新瞄准抖动状态，相机角度计算阶段（在 CGC 后坐力之后、
 * 归零修正之前，归零修正会保留已叠加的角度）叠加抖动偏移。
 */
@NeedHumanReview
@PureAiGenerated
public final class ClientOverriderEventHandlers implements IEventHandler {

    private static final ClientOverriderEventHandlers INSTANCE = new ClientOverriderEventHandlers();

    private ClientOverriderEventHandlers() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void registerAll(IEventRegister register) {
        register.register(INSTANCE, EventType.CLIENT_TICK_EVENT, EventPriority.NORMAL, false);
        register.register(INSTANCE, EventType.COMPUTE_CAMERA_ANGLES_EVENT, EventPriority.LOW, false);
        register.register(INSTANCE, EventType.ITEM_TOOLTIP_EVENT, EventPriority.NORMAL, false);
        register.register(INSTANCE, EventType.RENDER_LEVEL_STAGE_EVENT, EventPriority.NORMAL, false);
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public String getEventHandlerName() {
        return "cgcmoverrider-client";
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void handleEvent(EventType eventType, IEvent event) {
        switch (eventType) {
            case CLIENT_TICK_EVENT -> {
                if (event instanceof IClientTickEvent) {
                    ShakeManager.onClientTick();
                    DynamicSoundManager.onClientTick();
                    PaintInteractionGuard.tick();
                }
            }
            case COMPUTE_CAMERA_ANGLES_EVENT -> {
                if (event instanceof IComputeCameraAnglesEvent cameraEvent) {
                    ShakeManager.applyToCamera(cameraEvent);
                }
            }
            case ITEM_TOOLTIP_EVENT -> {
                if (event instanceof IItemTooltipEvent tooltipEvent) {
                    DurabilityTooltipHandler.appendTooltip(tooltipEvent);
                }
            }
            case RENDER_LEVEL_STAGE_EVENT -> {
                if (event instanceof IRenderLevelStageEvent renderEvent) {
                    ClientHookManager.render(renderEvent);
                }
            }
            default -> {
            }
        }
    }
}
