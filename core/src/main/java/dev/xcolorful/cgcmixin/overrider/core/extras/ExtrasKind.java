package dev.xcolorful.cgcmixin.overrider.core.extras;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;

/**
 * 当前正在反序列化的 CGC 数据/索引类型，用于把自定义字段暂存到对应解析帧。
 */
@NeedHumanReview
@PureAiGenerated
public enum ExtrasKind {
    GUN,
    ATTACHMENT,
    BULLET,
    GUN_INDEX,
    ATTACHMENT_INDEX,
    AMMO_INDEX
}
