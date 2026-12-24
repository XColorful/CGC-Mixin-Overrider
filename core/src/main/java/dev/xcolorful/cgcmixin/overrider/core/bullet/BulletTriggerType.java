package dev.xcolorful.cgcmixin.overrider.core.bullet;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;

/**
 * 子弹扩展弹道事件触发器类型（通过 Overrider 事件总线分发，供后续技能系统订阅）。
 * <p>
 * 对应上游 TaCZ Arcana 的 {@code BulletSpawnEvent} / {@code BulletDiscardEvent} /
 * {@code BulletPenetrateEvent} / {@code BulletDeflectEvent} / {@code BulletExplosionHurtEvent} /
 * {@code BulletExplosionKillEvent}。
 */
@NeedHumanReview
@PureAiGenerated
public enum BulletTriggerType {
    /** 枪射物已加入世界并开始首个 tick。 */
    ON_BULLET_SPAWN(false),
    /** 枪射物以 {@code DISCARDED} 原因移除。 */
    ON_BULLET_DISCARD(false),
    /** 子弹即将穿透方块；可取消（取消后子弹停在方块处）。 */
    ON_BULLET_PENETRATE(true),
    /** 子弹即将从方块偏转；可取消（取消后按普通命中处理）。 */
    ON_BULLET_DEFLECT(true),
    /** 子弹爆炸即将伤害实体；可取消或修改伤害数值。 */
    ON_BULLET_EXPLOSION_HURT(true),
    /** 子弹爆炸伤害导致实体死亡。 */
    ON_BULLET_EXPLOSION_KILL(false);

    private final boolean cancelable;

    BulletTriggerType(boolean cancelable) {
        this.cancelable = cancelable;
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean isCancelable() {
        return this.cancelable;
    }
}
