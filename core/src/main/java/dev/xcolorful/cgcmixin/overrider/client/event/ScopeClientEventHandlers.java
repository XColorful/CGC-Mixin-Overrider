package dev.xcolorful.cgcmixin.overrider.client.event;

import dev.xcolorful.cgcmixin.overrider.client.gui.ScopeVisionOverlay;
import dev.xcolorful.cgcmixin.overrider.client.scope.ScopeManager;
import dev.xcolorful.cgcmixin.overrider.client.scope.ScopeShaderSupport;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.api.event.IClientTickEvent;
import dev.xcolorful.customgun.client.api.event.IRenderGuiEvent;
import dev.xcolorful.customgun.client.api.event.IRenderLevelStageEvent;
import dev.xcolorful.customgun.core.api.event.EventPriority;
import dev.xcolorful.customgun.core.api.event.EventType;
import dev.xcolorful.customgun.core.api.event.IEvent;
import dev.xcolorful.customgun.core.api.event.IEventHandler;
import dev.xcolorful.customgun.core.api.event.IEventRegister;
import net.minecraft.client.Minecraft;

/**
 * F23 客户端瞄具事件接入：tick 推进 {@link ScopeManager} 并在进入世界时消费
 * {@code preloadScopeShaderResources} 配置；{@code AFTER_ENTITIES} 捕获投影/视图/相机矩阵；
 * {@code RENDER_GUI_EVENT} 绘制夜视/热成像/单色降级覆盖层。
 */
@NeedHumanReview
@PureAiGenerated
public final class ScopeClientEventHandlers implements IEventHandler {

    private static final ScopeClientEventHandlers INSTANCE = new ScopeClientEventHandlers();

    private ScopeClientEventHandlers() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void registerAll(IEventRegister register) {
        register.register(INSTANCE, EventType.CLIENT_TICK_EVENT, EventPriority.NORMAL, false);
        register.register(INSTANCE, EventType.RENDER_LEVEL_STAGE_EVENT, EventPriority.NORMAL, false);
        register.register(INSTANCE, EventType.RENDER_GUI_EVENT, EventPriority.NORMAL, false);
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public String getEventHandlerName() {
        return "cgcmoverrider-client-scope";
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void handleEvent(EventType eventType, IEvent event) {
        switch (eventType) {
            case CLIENT_TICK_EVENT -> {
                if (event instanceof IClientTickEvent) {
                    ScopeManager.onClientTick();
                    if (Minecraft.getInstance().level != null) {
                        ScopeShaderSupport.onWorldEnter();
                    }
                }
            }
            case RENDER_LEVEL_STAGE_EVENT -> {
                if (event instanceof IRenderLevelStageEvent renderEvent) {
                    ScopeManager.onRenderLevelStage(renderEvent);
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
        ScopeVisionOverlay.render(event.getGuiGraphics(), screenWidth, screenHeight, event.getPartialTick());
    }
}
