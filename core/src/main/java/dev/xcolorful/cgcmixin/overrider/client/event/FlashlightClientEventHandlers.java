package dev.xcolorful.cgcmixin.overrider.client.event;

import dev.xcolorful.cgcmixin.overrider.client.render.flashlight.FlashlightGlareOverlay;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.api.event.IRenderGuiEvent;
import dev.xcolorful.customgun.client.api.event.IRenderLevelStageEvent;
import dev.xcolorful.customgun.client.api.event.RenderLevelStage;
import dev.xcolorful.customgun.core.api.event.EventPriority;
import dev.xcolorful.customgun.core.api.event.EventType;
import dev.xcolorful.customgun.core.api.event.IEvent;
import dev.xcolorful.customgun.core.api.event.IEventHandler;
import dev.xcolorful.customgun.core.api.event.IEventRegister;
import net.minecraft.client.Minecraft;

/**
 * F22 客户端手电筒渲染事件接入：每帧 {@code AFTER_SKY} 清空眩光队列，
 * 在 {@code RENDER_GUI_EVENT} 绘制由第三人称手电筒提交的屏幕眩光。
 */
@NeedHumanReview
@PureAiGenerated
public final class FlashlightClientEventHandlers implements IEventHandler {

    private static final FlashlightClientEventHandlers INSTANCE = new FlashlightClientEventHandlers();

    private FlashlightClientEventHandlers() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void registerAll(IEventRegister register) {
        register.register(INSTANCE, EventType.RENDER_LEVEL_STAGE_EVENT, EventPriority.NORMAL, false);
        register.register(INSTANCE, EventType.RENDER_GUI_EVENT, EventPriority.NORMAL, false);
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public String getEventHandlerName() {
        return "cgcmoverrider-client-flashlight";
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void handleEvent(EventType eventType, IEvent event) {
        switch (eventType) {
            case RENDER_LEVEL_STAGE_EVENT -> {
                if (event instanceof IRenderLevelStageEvent renderEvent
                        && renderEvent.getStage() == RenderLevelStage.AFTER_SKY) {
                    FlashlightGlareOverlay.beginFrame();
                }
            }
            case RENDER_GUI_EVENT -> {
                if (event instanceof IRenderGuiEvent renderEvent) {
                    renderGui(renderEvent);
                }
            }
            default -> {
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void renderGui(IRenderGuiEvent event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null || minecraft.options.hideGui) {
            return;
        }
        int screenWidth = minecraft.getWindow().getGuiScaledWidth();
        int screenHeight = minecraft.getWindow().getGuiScaledHeight();
        FlashlightGlareOverlay.render(event.getGuiGraphics(), screenWidth, screenHeight);
    }
}
