package dev.xcolorful.cgcmixin.overrider.client.gui;

import dev.xcolorful.cgcmixin.overrider.client.config.ClientConfig;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * F24 客户端枪械上下文（对应上游 {@code GunContextManager}）。
 * <p>
 * 实现 F24 所需部分：弹药 HUD 淡出状态、下挂锁定时间、倍镜元素/动画重定向状态表，
 * 以及接收 {@code S2CSendVariable} 的 {@code UTIL_API}/{@code VOLATILE} 状态。
 * 模型部件按弹药切换的完整逻辑属于 F23/F27，当前仅保留状态接口与最小实现。
 */
@NeedHumanReview
@PureAiGenerated
public final class GunContextManager {

    private static final Map<String, Boolean> SCOPE_ELEMENT_RENDER_MAP = new HashMap<>();
    private static final Map<String, String> ANIMATION_REDIRECT_MAP = new HashMap<>();

    public static volatile boolean scopeElementVolatile;
    public static volatile boolean animationRedirectVolatile;

    private static long underBarrelLockReleaseTime;
    private static @Nullable String lastGunId;
    private static @Nullable String lastAmmoId;
    private static long lastChangeAmmoMillis;

    private GunContextManager() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean shouldRenderScopeElement(String name) {
        return Boolean.TRUE.equals(SCOPE_ELEMENT_RENDER_MAP.get(name));
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setScopeElementRenderState(String name, boolean state) {
        if (name != null) {
            SCOPE_ELEMENT_RENDER_MAP.put(name, state);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void resetScopeElementRender() {
        SCOPE_ELEMENT_RENDER_MAP.clear();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void resetAnimationRedirect() {
        ANIMATION_REDIRECT_MAP.clear();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void resetUnderBarrelLockReleaseTime() {
        underBarrelLockReleaseTime = 0L;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void lockUnderBarrel(float timeSecond) {
        underBarrelLockReleaseTime = System.currentTimeMillis() + (long) (Math.max(0.0f, timeSecond) * 1000.0f);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isUnderBarrelLocked() {
        return System.currentTimeMillis() < underBarrelLockReleaseTime;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable String getRedirect(String name) {
        return ANIMATION_REDIRECT_MAP.get(name);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void addRedirect(String name, String to) {
        if (name != null && to != null) {
            ANIMATION_REDIRECT_MAP.put(name, to);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void removeRedirect(String name) {
        ANIMATION_REDIRECT_MAP.remove(name);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void onChangeGun() {
        if (scopeElementVolatile) {
            resetScopeElementRender();
        }
        if (animationRedirectVolatile) {
            resetAnimationRedirect();
        }
        resetAmmoElementRender();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void resetAmmoElementRender() {
        lastGunId = null;
        lastAmmoId = null;
        lastChangeAmmoMillis = 0L;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void reset() {
        resetScopeElementRender();
        resetAnimationRedirect();
        resetUnderBarrelLockReleaseTime();
        resetAmmoElementRender();
        scopeElementVolatile = false;
        animationRedirectVolatile = false;
    }

    /**
     * 弹药 HUD 图标透明度（对应上游 MixinGunHudOverlay 的淡出计算）。
     * 切换弹种时记录时间；配置 {@code hudAmmoFadeOut <= 0} 时始终不透明。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static float getAmmoDisplayAlpha(@Nullable String gunId, @Nullable String ammoId) {
        long now = System.currentTimeMillis();
        if (!Objects.equals(lastGunId, gunId)) {
            lastGunId = gunId;
            if (!Objects.equals(lastAmmoId, ammoId)) {
                lastAmmoId = ammoId;
                lastChangeAmmoMillis = now;
            }
            return 1.0f;
        }
        if (!Objects.equals(lastAmmoId, ammoId)) {
            lastAmmoId = ammoId;
            lastChangeAmmoMillis = now;
            return 1.0f;
        }
        int fadeOut = ClientConfig.getHudAmmoFadeOut();
        if (fadeOut <= 0 || lastChangeAmmoMillis <= 0L) {
            return 1.0f;
        }
        long fadeStart = lastChangeAmmoMillis + fadeOut;
        if (now <= fadeStart) {
            return 1.0f;
        }
        float alpha = 1.0f - (now - fadeStart) / 1000.0f;
        return Mth.clamp(alpha, 0.0f, 1.0f);
    }
}
