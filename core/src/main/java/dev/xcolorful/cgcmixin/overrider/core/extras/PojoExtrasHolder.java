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

    @Nullable GunExtraHolder getOverriderGunExtras();

    void setOverriderGunExtras(@Nullable GunExtraHolder extras);

    @Nullable AttachmentExtraHolder getOverriderAttachmentExtras();

    void setOverriderAttachmentExtras(@Nullable AttachmentExtraHolder extras);

    @Nullable BulletExtraHolder getOverriderBulletExtras();

    void setOverriderBulletExtras(@Nullable BulletExtraHolder extras);

    @Nullable IndexExtraHolder getOverriderIndexExtras();

    void setOverriderIndexExtras(@Nullable IndexExtraHolder extras);
}
