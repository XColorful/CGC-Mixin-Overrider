package dev.xcolorful.cgcmixin.overrider.client.render.flashlight;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.extras.Flashlight;

/**
 * F22 客户端手电筒参数快照（对应上游 {@code FlashlightData} 的可渲染部分）。
 * <p>
 * 无后处理 shader 时仅保留手电筒锥体渲染所需参数；深度 FBO、世界后处理相机等信息
 * 在降级实现中不建立。
 */
@NeedHumanReview
@PureAiGenerated
public record FlashlightData(boolean firstPerson, float range, float angle, float luminance) {

    @NeedHumanReview
    @PureAiGenerated
    public static FlashlightData from(Flashlight flashlight, boolean firstPerson) {
        return new FlashlightData(firstPerson, flashlight.range(), flashlight.angle(), flashlight.luminance());
    }
}
