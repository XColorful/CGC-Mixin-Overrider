package dev.xcolorful.cgcmixin.overrider.core.bullet;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;

/**
 * 解析后的方块抗性条目（对应上游 {@code BlockResistanceData}）：
 * 由子弹 {@code extras.block_table.table} 内联条目或服务端配置 {@code blockResistanceTable} 解析而来。
 */
@NeedHumanReview
@PureAiGenerated
public record BlockResistanceData(
        int resistance,
        boolean destroyable,
        boolean showParticle,
        boolean accumulateDamage,
        boolean deflectable,
        boolean bypassGlobalDestroyLimit
) {
}
