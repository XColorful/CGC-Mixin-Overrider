package dev.xcolorful.cgcmixin.overrider.core.bullet;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.event.CustomEventType;
import dev.xcolorful.customgun.core.api.event.ICustomEvent;
import dev.xcolorful.customgun.core.api.event.ICustomEventHandler;
import dev.xcolorful.customgun.core.api.event.projectile.ProjectileHitBlockEvent;
import dev.xcolorful.customgun.core.api.event.projectile.ProjectileHitEntityEvent;

/**
 * CGC 枪射物事件处理器：将实体命中/命中结算/方块命中事件转发到 {@link BulletBallisticsHandler}
 * （记录 {@code start_explosion_delay_on_impact} 的命中标记，并在伤害结算前应用穿透/偏转伤害系数）。
 * <p>
 * 以 {@code receiveCanceled = true} 注册，确保护盾等取消命中事件时仍记录已命中。
 */
@NeedHumanReview
@PureAiGenerated
public final class BulletProjectileEventHandler implements ICustomEventHandler {

    private static final BulletProjectileEventHandler INSTANCE = new BulletProjectileEventHandler();

    private BulletProjectileEventHandler() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static BulletProjectileEventHandler get() {
        return INSTANCE;
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public String getEventHandlerName() {
        return "cgcmoverrider-bullet-projectile";
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void handleEvent(CustomEventType eventType, ICustomEvent event) {
        switch (eventType) {
            case PROJECTILE_HIT_ENTITY_EVENT -> {
                if (event instanceof ProjectileHitEntityEvent hit) {
                    BulletBallisticsHandler.onEntityHitEvent(hit);
                }
            }
            case PROJECTILE_HIT_ENTITY_FINISH_EVENT -> {
                if (event instanceof ProjectileHitEntityEvent hit) {
                    BulletBallisticsHandler.onEntityHitFinishEvent(hit);
                }
            }
            case PROJECTILE_HIT_BLOCK_EVENT -> {
                if (event instanceof ProjectileHitBlockEvent hit) {
                    BulletBallisticsHandler.onBlockHitEvent(hit);
                }
            }
            default -> onReceiveWrongEvent(eventType);
        }
    }
}
