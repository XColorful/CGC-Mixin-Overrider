package dev.xcolorful.cgcmixin.overrider.client.render.surface;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;

/**
 * F21 画布适配：将 HUD 逻辑画布按 fit 模式映射到输出 feed 尺寸。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F21 屏幕画面系统：HUD 画布缩放/偏移适配"})
public record CanvasFit(float sx, float sy, float x, float y) {

    @NeedHumanReview
    @PureAiGenerated
    public static CanvasFit of(String mode, int cw, int ch, int tw, int th) {
        float sx = (float) tw / cw;
        float sy = (float) th / ch;
        switch (mode) {
            case "stretch" -> {
            }
            case "contain" -> sx = sy = Math.min(sx, sy);
            case "cover" -> sx = sy = Math.max(sx, sy);
            case "center_crop" -> sx = sy = 1;
            default -> throw new IllegalArgumentException("Unknown fit: " + mode);
        }
        return new CanvasFit(sx, sy, (tw - cw * sx) / 2, (th - ch * sy) / 2);
    }
}
