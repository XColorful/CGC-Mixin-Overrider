package dev.xcolorful.cgcmixin.overrider.client.render.surface;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.client.Minecraft;

/**
 * F21 屏幕画面客户端生命周期入口：初始化、退出世界清理与登录后刷新。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F21 屏幕画面系统：客户端生命周期清理/刷新"})
public final class SurfaceClient {

    private static boolean initialized;

    private SurfaceClient() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void init() {
        if (initialized) {
            return;
        }
        initialized = true;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void onLogout() {
        if (!RenderSystem.isOnRenderThreadOrInit()) {
            Minecraft.getInstance().execute(SurfaceEngine::leaveWorld);
            return;
        }
        SurfaceEngine.leaveWorld();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void onLogin() {
        SurfaceResources.reload();
    }
}
