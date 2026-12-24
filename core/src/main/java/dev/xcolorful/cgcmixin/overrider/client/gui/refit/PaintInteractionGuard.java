package dev.xcolorful.cgcmixin.overrider.client.gui.refit;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;

/**
 * F27 库存/切枪交互拦截状态（对应上游 {@code KeyInputs.inventoryCancelTicks}）：
 * 涂装编辑或改装流程需要短暂禁止滚轮切枪与打开背包时，调用 {@link #cancelInventory(int)}。
 * <p>
 * 由客户端 tick 递减，退出世界时重置；具体涂装编辑流程由 F20 接入。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F27 库存拦截：为 F20 涂装编辑器与改装流程提供可计时的交互拦截状态"})
public final class PaintInteractionGuard {

    private static volatile int inventoryCancelTicks = 0;

    private PaintInteractionGuard() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void cancelInventory(int ticks) {
        inventoryCancelTicks = Math.max(0, ticks);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static int getInventoryCancelTicks() {
        return inventoryCancelTicks;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void tick() {
        int current = inventoryCancelTicks;
        if (current > 0) {
            inventoryCancelTicks = current - 1;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean shouldBlockInventoryInteraction() {
        return inventoryCancelTicks > 0;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean shouldBlockInventoryScreen() {
        return inventoryCancelTicks > 0;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void reset() {
        inventoryCancelTicks = 0;
    }
}
