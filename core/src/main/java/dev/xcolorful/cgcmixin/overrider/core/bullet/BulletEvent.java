package dev.xcolorful.cgcmixin.overrider.core.bullet;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.event.OverriderEventBus;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/**
 * 子弹扩展弹道事件（通过 {@link OverriderEventBus} 分发）。
 * <p>
 * 不同 {@link BulletTriggerType} 使用的载荷字段不同：
 * <ul>
 *     <li>{@code ON_BULLET_SPAWN} / {@code ON_BULLET_DISCARD}：{@link #getBullet()}，另附 {@link #getCausingEntity()} 为射手（可能为 null）；</li>
 *     <li>{@code ON_BULLET_PENETRATE} / {@code ON_BULLET_DEFLECT}：{@link #getBullet()} 与 {@link #getBlockHitResult()}；</li>
 *     <li>{@code ON_BULLET_EXPLOSION_HURT}：{@link #getBullet()}、{@link #getVictimEntity()}、{@link #getDamageSource()}、
 *     {@link #getDamageAmount()}，监听者可取消事件或修改伤害；</li>
 *     <li>{@code ON_BULLET_EXPLOSION_KILL}：{@link #getBullet()}、{@link #getVictimEntity()}、{@link #getDamageSource()}。</li>
 * </ul>
 */
@NeedHumanReview
@PureAiGenerated
public final class BulletEvent {

    private final BulletTriggerType triggerType;
    private final Entity bullet;
    private final @Nullable BlockHitResult blockHitResult;
    private final @Nullable Entity victimEntity;
    private final @Nullable Entity causingEntity;
    private final @Nullable DamageSource damageSource;
    private float damageAmount;
    private boolean canceled;

    public BulletEvent(BulletTriggerType triggerType, Entity bullet,
                       @Nullable BlockHitResult blockHitResult,
                       @Nullable Entity victimEntity,
                       @Nullable Entity causingEntity,
                       @Nullable DamageSource damageSource,
                       float damageAmount) {
        this.triggerType = triggerType;
        this.bullet = bullet;
        this.blockHitResult = blockHitResult;
        this.victimEntity = victimEntity;
        this.causingEntity = causingEntity;
        this.damageSource = damageSource;
        this.damageAmount = damageAmount;
    }

    @NeedHumanReview
    @PureAiGenerated
    public BulletTriggerType getTriggerType() {
        return this.triggerType;
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean matches(BulletTriggerType listened) {
        return listened == this.triggerType;
    }

    @NeedHumanReview
    @PureAiGenerated
    public Entity getBullet() {
        return this.bullet;
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable BlockHitResult getBlockHitResult() {
        return this.blockHitResult;
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable Entity getVictimEntity() {
        return this.victimEntity;
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable Entity getCausingEntity() {
        return this.causingEntity;
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable DamageSource getDamageSource() {
        return this.damageSource;
    }

    @NeedHumanReview
    @PureAiGenerated
    public float getDamageAmount() {
        return this.damageAmount;
    }

    @NeedHumanReview
    @PureAiGenerated
    public void setDamageAmount(float damageAmount) {
        this.damageAmount = damageAmount;
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean isCanceled() {
        return this.canceled;
    }

    @NeedHumanReview
    @PureAiGenerated
    public void setCanceled(boolean canceled) {
        if (this.triggerType.isCancelable()) {
            this.canceled = canceled;
        }
    }
}
