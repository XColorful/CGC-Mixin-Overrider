package dev.xcolorful.cgcmixin.overrider.core.state;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.world.entity.LivingEntity;

/**
 * 实体瞄准倍率切换事件（对应上游 TaCZ Arcana {@code LivingEntityZoomSetEvent}）。
 * <p>
 * 在 CGC 服务端写入瞄具倍率索引前发布；监听者可取消事件以阻止本次倍率切换。
 */
@NeedHumanReview
@PureAiGenerated
public final class LivingEntityZoomSetEvent {

    private final LivingEntity entity;
    private final int zoomNumber;
    private boolean canceled;

    public LivingEntityZoomSetEvent(LivingEntity entity, int zoomNumber) {
        this.entity = entity;
        this.zoomNumber = zoomNumber;
    }

    @NeedHumanReview
    @PureAiGenerated
    public LivingEntity getEntity() {
        return this.entity;
    }

    @NeedHumanReview
    @PureAiGenerated
    public int getZoomNumber() {
        return this.zoomNumber;
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean isCanceled() {
        return this.canceled;
    }

    @NeedHumanReview
    @PureAiGenerated
    public void setCanceled(boolean canceled) {
        this.canceled = canceled;
    }
}
