package dev.xcolorful.cgcmixin.overrider.client.gui.refit;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.client.gui.components.AbstractWidget;

/**
 * F20 改装界面宿主操作接口：由 {@code GunRefitScreenPaintMixin} 注入实现，
 * 供涂装控制器在 {@code GunRefitScreen} 上增删组件、重建界面与刷新涂装会话。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F20 涂装系统：改装界面宿主操作抽象，避免核心逻辑直接访问 protected Screen 方法"})
public interface PaintRefitScreenHost {

    @NeedHumanReview
    @PureAiGenerated
    void cgcmoverrider$invalidatePaint();

    @NeedHumanReview
    @PureAiGenerated
    void cgcmoverrider$addPaintWidget(AbstractWidget widget);

    @NeedHumanReview
    @PureAiGenerated
    void cgcmoverrider$removePaintWidget(AbstractWidget widget);

    @NeedHumanReview
    @PureAiGenerated
    void cgcmoverrider$rebuildPaintWidgets();
}
