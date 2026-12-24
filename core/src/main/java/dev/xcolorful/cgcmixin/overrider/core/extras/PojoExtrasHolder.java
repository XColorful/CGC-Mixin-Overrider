package dev.xcolorful.cgcmixin.overrider.core.extras;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import org.jetbrains.annotations.Nullable;

/**
 * 由 Mixin 在 CGC {@code ResourcePojo} 上实现的扩展数据访问接口。
 */
@NeedHumanReview
@PureAiGenerated
public interface PojoExtrasHolder {

    @NeedHumanReview
    @PureAiGenerated
    @Nullable GunExtraHolder getOverriderGunExtras();

    @NeedHumanReview
    @PureAiGenerated
    void setOverriderGunExtras(@Nullable GunExtraHolder extras);

    @NeedHumanReview
    @PureAiGenerated
    @Nullable AttachmentExtraHolder getOverriderAttachmentExtras();

    @NeedHumanReview
    @PureAiGenerated
    void setOverriderAttachmentExtras(@Nullable AttachmentExtraHolder extras);

    @NeedHumanReview
    @PureAiGenerated
    @Nullable BulletExtraHolder getOverriderBulletExtras();

    @NeedHumanReview
    @PureAiGenerated
    void setOverriderBulletExtras(@Nullable BulletExtraHolder extras);

    @NeedHumanReview
    @PureAiGenerated
    @Nullable IndexExtraHolder getOverriderIndexExtras();

    @NeedHumanReview
    @PureAiGenerated
    void setOverriderIndexExtras(@Nullable IndexExtraHolder extras);
}
