package dev.xcolorful.cgcmixin.overrider.core.shield;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.event.OverriderEventBus;
import dev.xcolorful.cgcmixin.overrider.core.extras.Extras;
import dev.xcolorful.cgcmixin.overrider.core.extras.ExtrasLookup;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtraHolder;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtrasNbt;
import dev.xcolorful.cgcmixin.overrider.core.extras.Shield;
import dev.xcolorful.cgcmixin.overrider.core.extras.ShieldBlockCondition;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.core.api.entity.IGunProjectile;
import dev.xcolorful.customgun.core.api.entity.ILivingShooter;
import dev.xcolorful.customgun.core.api.entity.shooter.ILivingShooterGetter;
import dev.xcolorful.customgun.core.api.event.projectile.ProjectileHitEntityEvent;
import dev.xcolorful.customgun.core.api.resource.ResourceApi;
import dev.xcolorful.customgun.core.resource.data.data.gun._BulletData;
import dev.xcolorful.customgun.core.resource.instance.data.GunIndexInstance;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * 枪械护盾核心逻辑（对应上游 {@code GunShieldManager} 并按 CGC API 适配）。
 */
@NeedHumanReview
@PureAiGenerated
public final class ShieldManager {

    private ShieldManager() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable Shield getShield(LivingEntity entity) {
        return ExtrasLookup.getGunExtras(entity.getMainHandItem()).shield();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean matchesCondition(LivingEntity entity, ShieldBlockCondition condition) {
        ILivingShooter shooter = ILivingShooterGetter.cgc$fromLivingEntity(entity);
        return switch (condition) {
            case WHEN_NOT_AIMING -> !shooter.cgc$getSynIsAiming() && shooter.cgc$getSynAimingProgress() <= 0.0f;
            case WHEN_AIMING -> shooter.cgc$getSynIsAiming() && shooter.cgc$getSynAimingProgress() >= 1.0f;
            case ALWAYS -> true;
        };
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isUsingGunShield(LivingEntity entity) {
        Shield shield = getShield(entity);
        return shield != null && matchesCondition(entity, shield.blockingCondition());
    }

    /**
     * 枪械未损坏判定（上游 {@code GunDurabilityManager.isNotBroken}）：未配置耐久上限或未达上限时可用。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static boolean isNotBroken(ItemStack gunItem) {
        GunExtraHolder extras = ExtrasLookup.getGunExtras(gunItem);
        if (extras.durability() <= 0) {
            return true;
        }
        return GunExtrasNbt.getDurabilityDamage(gunItem) < extras.durability();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static float getEffectiveBlockingPower(ItemStack gunItem, Shield shield) {
        Float override = GunExtrasNbt.getOverrideBlockingPower(gunItem);
        return override != null ? override : shield.blockingPower();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean shouldBlock(LivingEntity entity, @Nullable Vec3 damagePos, @Nullable Integer penetration) {
        if (damagePos == null) {
            return false;
        }
        Shield shield = getShield(entity);
        if (shield == null) {
            return false;
        }
        if (!isUsingGunShield(entity)) {
            return false;
        }
        ItemStack gunItem = entity.getMainHandItem();
        if (!isNotBroken(gunItem)) {
            return false;
        }
        if (entity instanceof ServerPlayer player && player.getCooldowns().isOnCooldown(gunItem.getItem())) {
            return false;
        }

        Vec3 lookVec = entity.getViewVector(1.0f);
        Vec3 attackDir = damagePos.vectorTo(entity.getBoundingBox().getCenter()).normalize();
        double dotProduct = attackDir.dot(lookVec);
        double targetLimitRad = Math.toRadians(180.0f - shield.blockingAngle());
        float cosThreshold = (float) -Math.cos(targetLimitRad);
        if (!(dotProduct < cosThreshold)) {
            return false;
        }

        if (penetration == null) {
            return true;
        }
        return penetration < getEffectiveBlockingPower(gunItem, shield);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static float getBlockingFactor(LivingEntity entity, @Nullable Integer penetration) {
        if (penetration == null) {
            return 1.0f;
        }
        Shield shield = getShield(entity);
        if (shield == null) {
            return 1.0f;
        }
        float blockingPower = getEffectiveBlockingPower(entity.getMainHandItem(), shield);
        if (blockingPower <= 0.0f) {
            return 1.0f;
        }
        if (penetration >= blockingPower) {
            return 0.0f;
        }
        if (penetration < blockingPower * 0.5f) {
            return 1.0f;
        }
        return Mth.clamp((penetration - blockingPower) / (blockingPower * 0.5f), 0.0f, 1.0f);
    }

    /**
     * 扣除护盾格挡产生的枪械耐久。
     *
     * @return 本次扣除是否使枪械从可用变为损坏（用于触发 {@link ShieldTriggerType#ON_SHIELD_BREAK}）
     */
    @NeedHumanReview
    @PureAiGenerated
    public static boolean dispatchBlock(LivingEntity entity, float damage, float blockingFactor) {
        Shield shield = getShield(entity);
        if (shield == null) {
            return false;
        }
        ItemStack gunItem = entity.getMainHandItem();
        GunExtraHolder extras = ExtrasLookup.getGunExtras(gunItem);
        int durabilityDamage = shield.baseDurabilityDamage()
                + (blockingFactor > 0.0f ? shield.extraDurabilityDamageOnBlocked() : 0);
        if (extras.durability() <= 0 || durabilityDamage <= 0) {
            return false;
        }
        boolean wasBroken = !isNotBroken(gunItem);
        GunExtrasNbt.setDurabilityDamage(gunItem, GunExtrasNbt.getDurabilityDamage(gunItem) + durabilityDamage);
        return !wasBroken && !isNotBroken(gunItem);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void attackedByAxe(LivingEntity entity) {
        if (!(entity instanceof ServerPlayer player)) {
            return;
        }
        Shield shield = getShield(player);
        if (shield == null || !shield.canBeDisabledByAxes()) {
            return;
        }
        ItemStack gunItem = player.getMainHandItem();
        player.getCooldowns().addCooldown(gunItem.getItem(), shield.cooldown());
        OverriderEventBus.post(new ShieldEvent(ShieldTriggerType.ON_SHIELD_DISABLED,
                player, shield, gunItem, null, 0.0f, null, false, 0.0f));
    }

    @NeedHumanReview
    @PureAiGenerated
    public static ShieldEvent fireBlockEvent(ShieldTriggerType triggerType, LivingEntity entity, Shield shield,
                                             ItemStack gunItem, @Nullable DamageSource source, float damageAmount,
                                             @Nullable Integer penetration, boolean blocked, float blockingFactor) {
        ShieldEvent event = new ShieldEvent(triggerType, entity, shield, gunItem, source, damageAmount,
                penetration, blocked, blockingFactor);
        OverriderEventBus.post(event);
        return event;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void fireBreakEvent(LivingEntity entity, Shield shield, ItemStack gunItem,
                                      @Nullable DamageSource source, float damageAmount,
                                      @Nullable Integer penetration) {
        OverriderEventBus.post(new ShieldEvent(ShieldTriggerType.ON_SHIELD_BREAK,
                entity, shield, gunItem, source, damageAmount, penetration, false, 0.0f));
    }

    /**
     * 从枪射物命中事件读取子弹穿透值；F01 已解析的子弹 {@code extras.penetration}。
     * <p>
     * CGC 的穿透衰减尚未随 F08 接入，这里使用静态配置值，F08 接入后应改为读取子弹运行时剩余穿透。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static int getBulletPenetration(ProjectileHitEntityEvent event) {
        IGunProjectile projectile = event.getIGunProjectile();
        GunIndexInstance gunIndexInstance = projectile != null ? projectile.getGunIndexInstanceCache() : null;
        if (gunIndexInstance == null) {
            gunIndexInstance = ResourceApi.getGunIndexInstance(event.context.getGunLocation());
        }
        if (gunIndexInstance == null) {
            return 0;
        }
        _BulletData bulletData = gunIndexInstance.getGunData().getBulletData();
        if (bulletData == null) {
            return 0;
        }
        return Extras.getBulletExtras(bulletData).penetration();
    }

    /**
     * CGC 枪械伤害（子弹/爆炸等）由 {@code ProjectileHitEntityEvent} 处理，通用伤害事件忽略这些来源，
     * 对应上游忽略 TaCZ 命名空间伤害源的逻辑。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static boolean isCgcDamageSource(DamageSource source) {
        String namespace = source.typeHolder().unwrapKey()
                .map(key -> key.location().getNamespace())
                .orElse("");
        return CustomGun.MOD_ID.equals(namespace) || CustomGun.MOD_ID_OLD1.equals(namespace);
    }
}
