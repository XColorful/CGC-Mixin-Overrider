package dev.xcolorful.cgcmixin.overrider.client.paint;

import dev.xcolorful.cgcmixin.overrider.client.gui.paint.PaintRefitEditor;
import dev.xcolorful.cgcmixin.overrider.client.gui.refit.RefitScreenExtensions;
import dev.xcolorful.cgcmixin.overrider.client.render.paint.PaintBudget;
import dev.xcolorful.cgcmixin.overrider.client.render.paint.PaintIrisPbr;
import dev.xcolorful.cgcmixin.overrider.client.render.paint.PaintResources;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.event.EventPriority;
import dev.xcolorful.customgun.core.api.event.EventType;
import dev.xcolorful.customgun.core.api.event.IEvent;
import dev.xcolorful.customgun.core.api.event.IEventHandler;
import dev.xcolorful.customgun.core.api.event.IEventRegister;
import dev.xcolorful.customgun.client.api.event.IRenderFrameEvent;

/**
 * F20 客户端涂装事件接线（对应上游 {@code PaintClient}）：
 * 每渲染帧结束推进纹理预算/安装异步合成结果；登出清空资源，登录（含单人内存连接）重建资源。
 * 此处同时注册 F27 涂装编辑器入口与 F32 Iris PBR 降级占位。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F20 涂装系统：客户帧结束、登出/登录生命周期与编辑器入口注册"})
public final class PaintClient implements IEventHandler {

    private static final PaintClient INSTANCE = new PaintClient();
    private static boolean editorRegistered;

    private PaintClient() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void init() {
        if (!editorRegistered) {
            RefitScreenExtensions.registerPaintEditor(new PaintRefitEditor());
            PaintIrisPbr.register();
            editorRegistered = true;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void registerAll(IEventRegister register) {
        register.register(INSTANCE, EventType.RENDER_FRAME_EVENT, EventPriority.NORMAL, false);
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public String getEventHandlerName() {
        return "cgcmoverrider-client-paint";
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void handleEvent(EventType eventType, IEvent event) {
        if (eventType == EventType.RENDER_FRAME_EVENT && event instanceof IRenderFrameEvent) {
            PaintBudget.endFrame();
        } else {
            onReceiveWrongEvent(eventType);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void onLogout() {
        PaintResources.clear();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void onLogin() {
        PaintResources.reload();
    }
}
