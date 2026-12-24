package dev.xcolorful.cgcmixin.overrider.core.melee;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.event.OverriderEventBus;
import net.minecraft.world.entity.LivingEntity;

/**
 * 近战事件分发入口，供近战 Mixin 与后续 F12 技能订阅统一使用。
 * <p>
 * 一次近战命中的事件顺序：{@link MeleeHitEvent} → {@link MeleeDamageEvent} → 执行 CGC 原始伤害结算；
 * 若目标在结算前存活且结算后死亡，再发布 {@link MeleeKillEvent}。
 */
@NeedHumanReview
@PureAiGenerated
public final class MeleeEventManager {

    private MeleeEventManager() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static MeleeDamageEvent dispatchMeleeHit(LivingEntity user, LivingEntity target, float damage) {
        MeleeHitEvent hitEvent = OverriderEventBus.post(new MeleeHitEvent(user, target, damage));
        return OverriderEventBus.post(new MeleeDamageEvent(user, target, hitEvent.getDamage()));
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void dispatchMeleeKill(LivingEntity user, LivingEntity target, float damage) {
        OverriderEventBus.post(new MeleeKillEvent(user, target, damage));
    }
}
