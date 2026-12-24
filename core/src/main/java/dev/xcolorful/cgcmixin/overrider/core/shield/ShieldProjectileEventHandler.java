package dev.xcolorful.cgcmixin.overrider.core.shield;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.extras.Shield;
import dev.xcolorful.customgun.core.api.event.CustomEventType;
import dev.xcolorful.customgun.core.api.event.ICustomEvent;
import dev.xcolorful.customgun.core.api.event.ICustomEventHandler;
import dev.xcolorful.customgun.core.api.event.projectile.ProjectileHitEntityEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/**
 * 枪射物命中实体的护盾拦截（对应上游 {@code PlayerListener.onBulletHitEntity}）。
 * <p>
 * 全格挡时取消 {@link ProjectileHitEntityEvent}；部分格挡时按 {@code 1 - blockingFactor} 缩放基础伤害，
 * 与上游 {@code event.baseAmount *= (1.0f - blockingFactor)} 一致。
 */
@NeedHumanReview
@PureAiGenerated
public final class ShieldProjectileEventHandler implements ICustomEventHandler {

    private static final ShieldProjectileEventHandler INSTANCE = new ShieldProjectileEventHandler();

    private ShieldProjectileEventHandler() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static ShieldProjectileEventHandler get() {
        return INSTANCE;
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public String getEventHandlerName() {
        return "cgcmoverrider-shield-projectile";
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void handleEvent(CustomEventType eventType, ICustomEvent event) {
        if (eventType != CustomEventType.PROJECTILE_HIT_ENTITY_EVENT || !(event instanceof ProjectileHitEntityEvent hit)) {
            onReceiveWrongEvent(eventType);
            return;
        }
        if (hit.getLogicalSide().isClient()) {
            return;
        }
        Entity victimEntity = hit.context.getVictimEntity();
        if (!(victimEntity instanceof LivingEntity victim) || victim.level().isClientSide()) {
            return;
        }
        int penetration = ShieldManager.getBulletPenetration(hit);
        Vec3 hitPos = hit.getEntityHitResult().hitPos();
        if (!ShieldManager.shouldBlock(victim, hitPos, penetration)) {
            return;
        }
        Shield shield = ShieldManager.getShield(victim);
        if (shield == null) {
            return;
        }
        ItemStack gunItem = victim.getMainHandItem();
        float initialBlockingFactor = ShieldManager.getBlockingFactor(victim, penetration);
        ShieldEvent shieldEvent = ShieldManager.fireBlockEvent(
                ShieldTriggerType.ON_SHIELD_BLOCK_BULLET,
                victim, shield, gunItem, hit.context.getBulletDamage(), hit.context.getBaseDamage(),
                penetration, true, initialBlockingFactor
        );
        if (shieldEvent.isBlocked()) {
            float blockingFactor = shieldEvent.getBlockingFactor();
            float damageAmount = shieldEvent.getDamageAmount();
            if (blockingFactor >= 1.0f) {
                hit.setCanceled(true);
            } else {
                hit.context.setBaseDamage(damageAmount * (1.0f - blockingFactor));
            }
            boolean broke = ShieldManager.dispatchBlock(victim, damageAmount, blockingFactor);
            if (broke) {
                ShieldManager.fireBreakEvent(victim, shield, gunItem,
                        hit.context.getBulletDamage(), damageAmount, penetration);
            }
        }
    }
}
