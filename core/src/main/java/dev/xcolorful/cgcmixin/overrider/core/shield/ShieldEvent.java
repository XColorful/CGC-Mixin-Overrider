package dev.xcolorful.cgcmixin.overrider.core.shield;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.extras.Shield;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * 护盾触发事件（通过 {@link dev.xcolorful.cgcmixin.overrider.core.event.OverriderEventBus} 分发）。
 * <p>
 * 格挡类事件（{@link ShieldTriggerType#ON_SHIELD_BLOCK_BULLET} / {@link ShieldTriggerType#ON_SHIELD_BLOCK_VANILLA}）
 * 在判定格挡后、执行取消/减伤/扣耐久前发布，监听者可修改 {@code blocked}、{@code blockingFactor} 与
 * {@code damageAmount}（对应上游技能上下文 {@code context.isBlocked} / {@code context.blockingFactor}）。
 * {@link ShieldTriggerType#ON_SHIELD_DISABLED} 与 {@link ShieldTriggerType#ON_SHIELD_BREAK} 为通知型事件。
 */
@NeedHumanReview
@PureAiGenerated
public final class ShieldEvent {

    private final ShieldTriggerType triggerType;
    private final LivingEntity entity;
    private final Shield shield;
    private final ItemStack gunItem;
    private final @Nullable DamageSource source;
    private float damageAmount;
    private final @Nullable Integer penetration;
    private boolean blocked;
    private float blockingFactor;

    public ShieldEvent(ShieldTriggerType triggerType, LivingEntity entity, Shield shield, ItemStack gunItem,
                       @Nullable DamageSource source, float damageAmount, @Nullable Integer penetration,
                       boolean blocked, float blockingFactor) {
        this.triggerType = triggerType;
        this.entity = entity;
        this.shield = shield;
        this.gunItem = gunItem;
        this.source = source;
        this.damageAmount = damageAmount;
        this.penetration = penetration;
        this.blocked = blocked;
        this.blockingFactor = blockingFactor;
    }

    @NeedHumanReview
    @PureAiGenerated
    public ShieldTriggerType getTriggerType() {
        return this.triggerType;
    }

    /**
     * @param listened 监听方关心的触发器类型（支持 {@link ShieldTriggerType#ON_SHIELD_BLOCK} 上位类型）
     */
    @NeedHumanReview
    @PureAiGenerated
    public boolean matches(ShieldTriggerType listened) {
        return listened.matches(this.triggerType);
    }

    @NeedHumanReview
    @PureAiGenerated
    public LivingEntity getEntity() {
        return this.entity;
    }

    @NeedHumanReview
    @PureAiGenerated
    public Shield getShield() {
        return this.shield;
    }

    @NeedHumanReview
    @PureAiGenerated
    public ItemStack getGunItem() {
        return this.gunItem;
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable DamageSource getSource() {
        return this.source;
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
    public @Nullable Integer getPenetration() {
        return this.penetration;
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean isBlocked() {
        return this.blocked;
    }

    @NeedHumanReview
    @PureAiGenerated
    public void setBlocked(boolean blocked) {
        this.blocked = blocked;
    }

    @NeedHumanReview
    @PureAiGenerated
    public float getBlockingFactor() {
        return this.blockingFactor;
    }

    @NeedHumanReview
    @PureAiGenerated
    public void setBlockingFactor(float blockingFactor) {
        this.blockingFactor = blockingFactor;
    }
}
