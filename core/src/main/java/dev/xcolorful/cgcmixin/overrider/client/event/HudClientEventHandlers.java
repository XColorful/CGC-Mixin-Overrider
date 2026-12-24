package dev.xcolorful.cgcmixin.overrider.client.event;

import dev.xcolorful.cgcmixin.overrider.client.gui.CustomGunHudOverlay;
import dev.xcolorful.cgcmixin.overrider.client.gui.CustomHUDOverlay;
import dev.xcolorful.cgcmixin.overrider.client.gui.FlashOverlay;
import dev.xcolorful.cgcmixin.overrider.client.gui.FrostbiteOverlay;
import dev.xcolorful.cgcmixin.overrider.client.gui.TVOverlay;
import dev.xcolorful.cgcmixin.overrider.client.gui.VariableManager;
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
 * F24 客户端 HUD 覆盖层事件接入：推进变量请求与冻伤计时、捕获世界投影矩阵、
 * 按 TV → 自定义 HUD → 枪械 HUD 扩展 → 闪光 → 冻伤顺序渲染。
 */
@NeedHumanReview
@PureAiGenerated
public final class HudClientEventHandlers implements IEventHandler {

    private static final HudClientEventHandlers INSTANCE = new HudClientEventHandlers();

    private HudClientEventHandlers() {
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
        return "cgcmoverrider-client-hud";
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void handleEvent(EventType eventType, IEvent event) {
        switch (eventType) {
            case CLIENT_TICK_EVENT -> {
                if (event instanceof IClientTickEvent) {
                    VariableManager.onClientTick();
                    FrostbiteOverlay.onClientTick();
                }
            }
            case RENDER_LEVEL_STAGE_EVENT -> {
                if (event instanceof IRenderLevelStageEvent renderEvent) {
                    CustomHUDOverlay.captureMatrices(renderEvent);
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
        TVOverlay.render(event.getGuiGraphics(), minecraft.font, screenWidth, screenHeight);
        CustomHUDOverlay.render(event.getGuiGraphics(), screenWidth, screenHeight);
        CustomGunHudOverlay.render(event, screenWidth, screenHeight);
        FlashOverlay.render(event.getGuiGraphics(), screenWidth, screenHeight);
        FrostbiteOverlay.render(event.getGuiGraphics(), screenWidth, screenHeight);
    }
}
