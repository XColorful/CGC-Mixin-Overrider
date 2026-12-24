package dev.xcolorful.cgcmixin.overrider.client.animation;

import dev.xcolorful.cgcmixin.overrider.client.gui.GunContextManager;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtrasNbt;
import dev.xcolorful.cgcmixin.overrider.core.underbarrel.GunUnderBarrelResolver;
import dev.xcolorful.customgun.client.animation.ObjectAnimationRunner;
import dev.xcolorful.customgun.client.animation.statemachine.GunAnimStateContext;
import dev.xcolorful.customgun.client.api.animation.statemachine.AnimStateContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.Set;

/**
 * F25 动画扩展工具（对应上游 {@code MixinObjectAnimationRunner} / {@code MixinAnimationStateContext}）。
 * <p>
 * 提供动画运行器速度设置、动画名重定向与下挂枪 {@code sub_} 前缀替换，
 * 以及按动画名匹配换弹/瞄准/拉栓/切枪时间修饰的速度倍率。
 */
@NeedHumanReview
@PureAiGenerated
public final class AnimationHooks {

    private static final Set<String> UNDER_BARREL_BYPASS = Set.of(
            "idle", "run_start", "run", "run_hold", "run_end",
            "walk_aiming", "walk_aiming_2", "walk_forward", "walk_sideway", "walk_backward",
            "ADS_up", "ADS_down",
            "melee_bayonet_1", "melee_bayonet_2", "melee_bayonet_3",
            "slide", "slide_back", "slide_idle", "melee_push", "melee_stock"
    );

    private AnimationHooks() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setAnimationSpeed(@Nullable ObjectAnimationRunner runner, float speed) {
        if (runner instanceof AnimationSpeedAccess accessor) {
            accessor.cgcmoverrider$setAnimationSpeed(sanitizeSpeed(speed));
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static float getAnimationSpeed(@Nullable ObjectAnimationRunner runner) {
        return runner instanceof AnimationSpeedAccess accessor ? accessor.cgcmoverrider$getAnimationSpeed() : 1.0f;
    }

    /**
     * 设置运行器及其过渡目标的速度倍率；{@code modifier <= 0} 或非有限值时保持速度 1。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void applyTimeModifier(@Nullable ObjectAnimationRunner runner, float modifier) {
        if (runner == null) {
            return;
        }
        float speed = Float.isFinite(modifier) && modifier > 0.0f ? 1.0f / modifier : 1.0f;
        setAnimationSpeed(runner, speed);
        ObjectAnimationRunner transitionTo = runner.getTransitionTo();
        if (transitionTo != null) {
            setAnimationSpeed(transitionTo, speed);
        }
    }

    /**
     * 解析动画名：先应用 {@link GunContextManager} 的动画重定向，再在使用下挂枪时为非旁路动画加 {@code sub_} 前缀。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static String resolveAnimationName(String animationName, @Nullable AnimStateContext context) {
        String resolved = animationName;
        String redirect = GunContextManager.getRedirect(resolved);
        if (redirect != null) {
            resolved = redirect;
        }
        if (UNDER_BARREL_BYPASS.contains(resolved)) {
            return resolved;
        }
        if (!(context instanceof GunAnimStateContext gunContext)) {
            return resolved;
        }
        ItemStack item = gunContext.getGunItem();
        if (item == null || item.isEmpty()) {
            return resolved;
        }
        if (!GunExtrasNbt.getUsingUnderBarrel(item)) {
            return resolved;
        }
        if (resolved.startsWith("sub_")) {
            return resolved;
        }
        return "sub_" + resolved;
    }

    /**
     * 动画名是否属于受换弹/瞄准/拉栓/切枪时间修饰影响的类别。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static boolean isTimeModifiedAnimation(String animationName) {
        return animationName != null && (animationName.contains("reload")
                || animationName.contains("aim") || animationName.contains("ads")
                || animationName.contains("bolt") || animationName.contains("draw"));
    }

    /**
     * 返回动画名对应的时间修饰倍率（换弹/瞄准/拉栓/切枪），无匹配或无效值返回 1。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static float getTimeModifier(@Nullable GunAnimStateContext gunContext, String animationName) {
        if (gunContext == null) {
            return 1.0f;
        }
        ItemStack item = gunContext.getGunItem();
        if (item == null || item.isEmpty()) {
            return 1.0f;
        }
        var player = net.minecraft.client.Minecraft.getInstance().player;
        float modifier;
        if (animationName.contains("reload")) {
            modifier = GunExtrasNbt.getReloadTimeModifier(player, item);
        } else if (animationName.contains("aim") || animationName.contains("ads")) {
            modifier = GunExtrasNbt.getAimTimeModifier(player, item);
        } else if (animationName.contains("bolt")) {
            modifier = GunExtrasNbt.getBoltTimeModifier(player, item);
        } else if (animationName.contains("draw")) {
            modifier = GunExtrasNbt.getDrawTimeModifier(player, item);
        } else {
            return 1.0f;
        }
        return Float.isFinite(modifier) && modifier > 0.0f ? modifier : 1.0f;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static float sanitizeSpeed(float speed) {
        return Float.isFinite(speed) && speed >= 0.0f ? speed : 1.0f;
    }
}
