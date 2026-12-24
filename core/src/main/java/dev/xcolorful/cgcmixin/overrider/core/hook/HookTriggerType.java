package dev.xcolorful.cgcmixin.overrider.core.hook;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;

/**
 * 钩爪事件触发器类型（通过 Overrider 事件总线分发，供后续技能系统订阅）。
 * <p>
 * 对应上游 TaCZ Arcana {@code TriggerType} 的 {@code ON_HOOK_ATTACH_ENTITY} /
 * {@code ON_HOOK_ATTACH_BLOCK} / {@code ON_HOOK_DETACH_ENTITY} / {@code ON_HOOK_DETACH_BLOCK}。
 */
@NeedHumanReview
@PureAiGenerated
public enum HookTriggerType {
    /** 钩爪命中并连接到生物实体。 */
    ON_HOOK_ATTACH_ENTITY,
    /** 钩爪命中并连接到方块（{@code type} 不为 {@code PULLING}）。 */
    ON_HOOK_ATTACH_BLOCK,
    /** 钩爪与实体连接断开（发出 或 距离/视线/死亡/主动释放导致）。 */
    ON_HOOK_DETACH_ENTITY,
    /** 钩爪与方块连接断开（发出 或 方块消失/距离/视线/主动释放导致）。 */
    ON_HOOK_DETACH_BLOCK
}
