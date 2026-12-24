package dev.xcolorful.cgcmixin.overrider.client.config;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;

/**
 * 客户端运行时配置：由服务端通过 S2CConfig 下发，不落盘；退出世界/断开连接时重置。
 */
@NeedHumanReview
@PureAiGenerated
public final class RuntimeConfig {

    private static boolean defaultBlockAimWhileReloading = false;
    private static boolean enablePaintSystem = true;
    private static boolean enableSurfaceSystem = true;

    private RuntimeConfig() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean getDefaultBlockAimWhileReloading() {
        return defaultBlockAimWhileReloading;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setDefaultBlockAimWhileReloading(boolean value) {
        RuntimeConfig.defaultBlockAimWhileReloading = value;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean getEnablePaintSystem() {
        return enablePaintSystem;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setEnablePaintSystem(boolean value) {
        RuntimeConfig.enablePaintSystem = value;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean getEnableSurfaceSystem() {
        return enableSurfaceSystem;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setEnableSurfaceSystem(boolean value) {
        RuntimeConfig.enableSurfaceSystem = value;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void reset() {
        defaultBlockAimWhileReloading = false;
        enablePaintSystem = true;
        enableSurfaceSystem = true;
    }
}
