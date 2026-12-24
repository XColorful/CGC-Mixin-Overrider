package dev.xcolorful.cgcmixin.overrider.core.durability;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;

/**
 * 枪械耐久事件触发器类型（供 Overrider 自定义事件总线与后续 F12/F14 技能接入）。
 */
@NeedHumanReview
@PureAiGenerated
public enum DurabilityTriggerType {
    /**
     * 枪械耐久伤害增加（每次扣减均触发，即使已经损坏）。
     */
    ON_GUN_DAMAGED,
    /**
     * 枪械从可用变为损坏（耐久伤害达到 {@code extras.durability} 上限）。
     */
    ON_GUN_BROKEN,
    /**
     * {@code remove_on_damaged} 延迟移除任务执行并消耗枪械物品。
     */
    ON_GUN_REMOVED
}
