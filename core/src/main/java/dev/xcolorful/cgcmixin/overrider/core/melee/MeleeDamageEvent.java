package dev.xcolorful.cgcmixin.overrider.core.melee;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.world.entity.LivingEntity;

/**
 * 近战伤害事件（对应上游 TaCZ Arcana {@code MeleeDamageEvent} 的技能上下文）。
 * <p>
 * 在每次近战命中结算前、{@link MeleeHitEvent} 之后发布；监听者可修改伤害或取消事件以跳过本次伤害结算
 * （同时跳过击退、目标效果与击杀判定）。上游该事件继承 TaCZ {@code EntityHurtByGunEvent.Pre}，
 * CGC 无对应基类，这里改为 Overrider 事件总线上的独立可取消事件。
 */
@NeedHumanReview
@PureAiGenerated
public final class MeleeDamageEvent {

    private final LivingEntity user;
    private final LivingEntity target;
    private float damage;
    private boolean canceled;

    public MeleeDamageEvent(LivingEntity user, LivingEntity target, float damage) {
        this.user = user;
        this.target = target;
        this.damage = damage;
    }

    @NeedHumanReview
    @PureAiGenerated
    public LivingEntity getUser() {
        return this.user;
    }

    @NeedHumanReview
    @PureAiGenerated
    public LivingEntity getTarget() {
        return this.target;
    }

    @NeedHumanReview
    @PureAiGenerated
    public float getDamage() {
        return this.damage;
    }

    @NeedHumanReview
    @PureAiGenerated
    public void setDamage(float damage) {
        this.damage = damage;
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean isCanceled() {
        return this.canceled;
    }

    @NeedHumanReview
    @PureAiGenerated
    public void setCanceled(boolean canceled) {
        this.canceled = canceled;
    }
}
