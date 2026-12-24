package dev.xcolorful.cgcmixin.overrider.client.scope;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.scope.ScopeExtrasResolver;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * F23 瞄具镜片合成状态（对应上游 {@code ScopeLensComposition} 的状态跟踪部分）。
 * <p>
 * 本分支不新增后处理 shader，因此没有上游的合成 RenderType 包装与后处理链；
 * 这里保留镜片合成中/准心绘制中的状态跟踪，以及面向 F24/F32 的
 * {@code preserveThermalMask} / {@code usesArcanaVision} 查询接口。
 */
@NeedHumanReview
@PureAiGenerated
public final class ScopeLensComposition {

    private static int compositionDepth;
    private static int divisionDepth;
    private static @Nullable RenderType divisionType;

    private ScopeLensComposition() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isComposing() {
        return compositionDepth > 0;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void beginComposition() {
        compositionDepth++;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void endComposition() {
        if (compositionDepth > 0) {
            compositionDepth--;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isTrackingDraw() {
        return divisionDepth > 0;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void beginDivisionDraw() {
        divisionDepth++;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void endDivisionDraw() {
        if (divisionDepth > 0) {
            divisionDepth--;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable RenderType divisionType(@Nullable RenderType type) {
        RenderType previous = divisionType;
        divisionType = type;
        return previous;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean preserveThermalMask() {
        return scopeAdvancedActive();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean usesArcanaVision() {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return false;
        }
        ItemStack stack = player.getMainHandItem();
        return ScopeVisibility.gate(ScopeExtrasResolver.isAdvancedRendering(stack))
                && (ScopeExtrasResolver.shouldUseThermalImaging(stack)
                || ScopeExtrasResolver.shouldUseNightVision(stack));
    }

    /**
     * 上游在全部手部图层之后运行后处理合成；无 shader 降级实现无需合成，保留空实现供接口兼容。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void finish() {
        // degraded: no post-process shader compositor is available without shader assets
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void reset() {
        compositionDepth = 0;
        divisionDepth = 0;
        divisionType = null;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean scopeAdvancedActive() {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return false;
        }
        return ScopeVisibility.gate(ScopeExtrasResolver.isAdvancedRendering(player.getMainHandItem()));
    }
}
