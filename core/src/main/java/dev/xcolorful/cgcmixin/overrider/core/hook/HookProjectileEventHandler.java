package dev.xcolorful.cgcmixin.overrider.core.hook;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.bullet.BulletExtrasLookup;
import dev.xcolorful.cgcmixin.overrider.core.extras.HookData;
import dev.xcolorful.cgcmixin.overrider.core.extras.HookType;
import dev.xcolorful.customgun.core.api.event.CustomEventType;
import dev.xcolorful.customgun.core.api.event.ICustomEvent;
import dev.xcolorful.customgun.core.api.event.ICustomEventHandler;
import dev.xcolorful.customgun.core.api.event.projectile.ProjectileHitBlockEvent;
import dev.xcolorful.customgun.core.api.event.projectile.ProjectileHitEntityEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.Nullable;

/**
 * 钩爪弹命中处理（对应上游 {@code MixinEntityKineticBullet#onHitEntity/onHitBlock} 的钩爪分支）：
 * 从子弹 {@code extras.hook} 读取抓钩配置，命中生物或方块后建立 {@link HookManager} 连接、
 * 丢弃子弹并取消本次 CGC 命中事件，避免造成普通伤害或默认方块命中。
 * <p>
 * 以最高优先级注册，确保在 F08 子弹命中处理器与 F07 护盾处理器之前接管钩爪弹命中。
 */
@NeedHumanReview
@PureAiGenerated
public final class HookProjectileEventHandler implements ICustomEventHandler {

    private static final HookProjectileEventHandler INSTANCE = new HookProjectileEventHandler();

    private HookProjectileEventHandler() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static HookProjectileEventHandler get() {
        return INSTANCE;
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public String getEventHandlerName() {
        return "cgcmoverrider-hook-projectile";
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void handleEvent(CustomEventType eventType, ICustomEvent event) {
        switch (eventType) {
            case PROJECTILE_HIT_ENTITY_EVENT -> {
                if (event instanceof ProjectileHitEntityEvent hit) {
                    onEntityHit(hit);
                }
            }
            case PROJECTILE_HIT_BLOCK_EVENT -> {
                if (event instanceof ProjectileHitBlockEvent hit) {
                    onBlockHit(hit);
                }
            }
            default -> onReceiveWrongEvent(eventType);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void onEntityHit(ProjectileHitEntityEvent event) {
        if (event.getLogicalSide().isClient()) {
            return;
        }
        Entity gunProjectile = event.getGunProjectile();
        if (gunProjectile == null || gunProjectile.level().isClientSide() || gunProjectile.isRemoved()) {
            return;
        }
        HookData hookData = BulletExtrasLookup.getBulletExtras(gunProjectile, event.getIGunProjectile()).hookData();
        if (!hookData.isHook()) {
            return;
        }
        LivingEntity from = resolveOwner(gunProjectile, event.context.getCausingEntity());
        if (from == null) {
            return;
        }
        Entity victimEntity = event.context.getVictimEntity();
        if (victimEntity == null) {
            victimEntity = event.getEntityHitResult().entity();
        }
        if (!(victimEntity instanceof LivingEntity to)) {
            return;
        }
        HookManager.addHook(gunProjectile, from, to, hookData);
        gunProjectile.discard();
        event.setCanceled(true);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void onBlockHit(ProjectileHitBlockEvent event) {
        Entity gunProjectile = event.getGunProjectile();
        if (gunProjectile == null || gunProjectile.level().isClientSide() || gunProjectile.isRemoved()) {
            return;
        }
        HookData hookData = BulletExtrasLookup.getBulletExtras(gunProjectile, event.getIGunProjectile()).hookData();
        if (!hookData.isHook()) {
            return;
        }
        BlockHitResult hitResult = event.getBlockHitResult();
        if (hitResult.getType() == HitResult.Type.MISS) {
            return;
        }
        LivingEntity from = resolveOwner(gunProjectile, null);
        if (from != null && hookData.type() != HookType.PULLING) {
            HookManager.addHook(gunProjectile, from, hitResult, hookData);
        }
        gunProjectile.setDeltaMovement(hitResult.getLocation().subtract(gunProjectile.position()));
        gunProjectile.discard();
        event.setCanceled(true);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static @Nullable LivingEntity resolveOwner(Entity gunProjectile, @Nullable Entity causingEntity) {
        if (gunProjectile instanceof Projectile projectile && projectile.getOwner() instanceof LivingEntity owner) {
            return owner;
        }
        return causingEntity instanceof LivingEntity living ? living : null;
    }
}
