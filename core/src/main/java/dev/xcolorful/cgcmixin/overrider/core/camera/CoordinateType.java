package dev.xcolorful.cgcmixin.overrider.core.camera;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;

/**
 * 镜头路径坐标类型（对应上游 {@code CoordinateType}）。
 */
@NeedHumanReview
@PureAiGenerated
public enum CoordinateType {
    WORLD_SPACE,
    MODEL_SPACE_NO_ROTATION,
    MODEL_SPACE_Y_ROTATION_ONLY,
    MODEL_SPACE_WITH_ROTATION
}
