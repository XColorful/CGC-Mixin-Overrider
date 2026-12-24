package dev.xcolorful.cgcmixin.overrider.core.shield;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.extras.Shield;
import dev.xcolorful.customgun.core.api.event.EventType;
import dev.xcolorful.customgun.core.api.event.ILivingAttackEvent;
import dev.xcolorful.customgun.core.api.event.IEvent;
import dev.xcolorful.customgun.core.api.event.IEventHandler;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;

/**
 * 近战/原版/自定义来源伤害的护盾拦截（对应上游 {@code PlayerListener.onPlayerHurt}）。
 * CGC 自身伤害类型（{@code customgun:*}）跳过，交由 {@link ShieldProjectileEventHandler} 处理。
 */
@NeedHumanReview
@PureAiGenerated
public final class ShieldAttackEventHandler implements IEventHandler {

    private static final ShieldAttackEventHandler INSTANCE = new ShieldAttackEventHandler();

    private ShieldAttackEventHandler() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static ShieldAttackEventHandler get() {
        return INSTANCE;
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public String getEventHandlerName() {
        return "cgcmoverrider-shield-attack";
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void handleEvent(EventType eventType, IEvent event) {
        if (eventType != EventType.LIVING_ATTACK_EVENT || !(event instanceof ILivingAttackEvent attack)) {
            onReceiveWrongEvent(eventType);
            return;
        }
        LivingEntity entity = attack.getEntity();
        if (entity.level().isClientSide()) {
            return;
        }
        DamageSource source = attack.getSource();
        if (ShieldManager.isCgcDamageSource(source)) {
            return;
        }
        if (!ShieldManager.shouldBlock(entity, source.getSourcePosition(), null)) {
            return;
        }
        Shield shield = ShieldManager.getShield(entity);
        if (shield == null) {
            return;
        }
        ItemStack gunItem = entity.getMainHandItem();
        ShieldEvent shieldEvent = ShieldManager.fireBlockEvent(
                ShieldTriggerType.ON_SHIELD_BLOCK_VANILLA,
                entity, shield, gunItem, source, attack.getDamageAmount(), null, true, 1.0f
        );
        if (shieldEvent.isBlocked()) {
            float blockingFactor = shieldEvent.getBlockingFactor();
            if (blockingFactor >= 1.0f) {
                attack.setCanceled(true);
            }
            boolean broke = ShieldManager.dispatchBlock(entity, shieldEvent.getDamageAmount(), blockingFactor);
            if (broke) {
                ShieldManager.fireBreakEvent(entity, shield, gunItem, source, shieldEvent.getDamageAmount(), null);
            }
        }

        if (!source.is(DamageTypeTags.IS_PROJECTILE)) {
            Entity attacker = source.getDirectEntity();
            if (attacker instanceof LivingEntity livingAttacker
                    && livingAttacker.getMainHandItem().getItem() instanceof AxeItem) {
                ShieldManager.attackedByAxe(entity);
            }
        }
    }
}
