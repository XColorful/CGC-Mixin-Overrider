package dev.xcolorful.cgcmixin.overrider.core.state;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.world.entity.LivingEntity;

/**
 * 实体趴下/爬行状态变化事件（对应上游 TaCZ Arcana {@code LivingEntityCrawlSetEvent}）。
 * <p>
 * CGC 使用趴下（prone）表达爬行状态；仅在实际状态发生变化时由 {@code LivingShooterProneMixin} 发布。
 */
@NeedHumanReview
@PureAiGenerated
public final class LivingEntityCrawlSetEvent {

    private final LivingEntity entity;
    private final boolean crawling;

    public LivingEntityCrawlSetEvent(LivingEntity entity, boolean crawling) {
        this.entity = entity;
        this.crawling = crawling;
    }

    @NeedHumanReview
    @PureAiGenerated
    public LivingEntity getEntity() {
        return this.entity;
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean isCrawling() {
        return this.crawling;
    }
}
