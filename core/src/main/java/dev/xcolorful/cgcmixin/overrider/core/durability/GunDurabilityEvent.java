package dev.xcolorful.cgcmixin.overrider.core.durability;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * 枪械耐久触发器事件（通过 {@link dev.xcolorful.cgcmixin.overrider.core.event.OverriderEventBus} 分发）。
 * <p>
 * {@link DurabilityTriggerType#ON_GUN_DAMAGED} 与 {@link DurabilityTriggerType#ON_GUN_BROKEN}
 * 记录扣减前后的耐久伤害值；{@link DurabilityTriggerType#ON_GUN_REMOVED} 表示延迟移除已执行，
 * {@code previousDamage} 与 {@code newDamage} 相同。
 */
@NeedHumanReview
@PureAiGenerated
public final class GunDurabilityEvent {

    private final DurabilityTriggerType triggerType;
    private final ItemStack gunItem;
    private final @Nullable LivingEntity entity;
    private final int previousDamage;
    private final int newDamage;
    private final int maxDurability;

    public GunDurabilityEvent(DurabilityTriggerType triggerType, ItemStack gunItem,
                              @Nullable LivingEntity entity, int previousDamage,
                              int newDamage, int maxDurability) {
        this.triggerType = triggerType;
        this.gunItem = gunItem;
        this.entity = entity;
        this.previousDamage = previousDamage;
        this.newDamage = newDamage;
        this.maxDurability = maxDurability;
    }

    @NeedHumanReview
    @PureAiGenerated
    public DurabilityTriggerType getTriggerType() {
        return this.triggerType;
    }

    @NeedHumanReview
    @PureAiGenerated
    public ItemStack getGunItem() {
        return this.gunItem;
    }

    /**
     * 事件关联实体：开火扣减时为射手，护盾格挡扣减时为受击者，延迟移除时为目标玩家；可能为 null。
     */
    @NeedHumanReview
    @PureAiGenerated
    public @Nullable LivingEntity getEntity() {
        return this.entity;
    }

    @NeedHumanReview
    @PureAiGenerated
    public int getPreviousDamage() {
        return this.previousDamage;
    }

    @NeedHumanReview
    @PureAiGenerated
    public int getNewDamage() {
        return this.newDamage;
    }

    @NeedHumanReview
    @PureAiGenerated
    public int getMaxDurability() {
        return this.maxDurability;
    }

    @NeedHumanReview
    @PureAiGenerated
    public int getRemainingDurability() {
        return Math.max(0, this.maxDurability - this.newDamage);
    }
}
