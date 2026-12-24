package dev.xcolorful.cgcmixin.overrider.core.melee;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.world.entity.LivingEntity;

/**
 * 近战命中事件（对应上游 TaCZ Arcana {@code MeleeHitEvent}），在 CGC 近战对单个目标结算前发布。
 * <p>
 * 监听者可修改 {@link #getDamage()} 调整本次近战伤害。
 */
@NeedHumanReview
@PureAiGenerated
public final class MeleeHitEvent {

    private final LivingEntity user;
    private final LivingEntity target;
    private float damage;

    public MeleeHitEvent(LivingEntity user, LivingEntity target, float damage) {
        this.user = user;
        this.target = target;
        this.damage = damage;
    }

    public LivingEntity getUser() {
        return this.user;
    }

    public LivingEntity getTarget() {
        return this.target;
    }

    public float getDamage() {
        return this.damage;
    }

    public void setDamage(float damage) {
        this.damage = damage;
    }
}
