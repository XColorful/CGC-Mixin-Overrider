package dev.xcolorful.cgcmixin.overrider.core.melee;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.world.entity.LivingEntity;

/**
 * 近战击杀事件（对应上游 TaCZ Arcana {@code MeleeKillEvent}），在近战伤害导致目标死亡后发布。
 */
@NeedHumanReview
@PureAiGenerated
public final class MeleeKillEvent {

    private final LivingEntity user;
    private final LivingEntity target;
    private final float damage;

    public MeleeKillEvent(LivingEntity user, LivingEntity target, float damage) {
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
}
