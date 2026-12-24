package dev.xcolorful.cgcmixin.overrider.core.extras;

import com.google.gson.JsonObject;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.resource.ResourcePojo;
import dev.xcolorful.customgun.core.resource.data.index._DataIndex;
import org.jetbrains.annotations.Nullable;

/**
 * 扩展数据查询入口：为未声明 {@code extras} 的 CGC 数据返回默认值对象，避免消费者空指针。
 * <p>
 * 索引的 {@code hidden} 字段由 CGC 既有 {@code hide_in_game}（旧键 {@code hidden}）解析，
 * 通过 {@link #isHidden(ResourcePojo)} 统一读取。
 */
@NeedHumanReview
@PureAiGenerated
public final class Extras {

    private static final GunExtraHolder DEFAULT_GUN_EXTRAS = GunExtraHolder.parse(new JsonObject(), "default");
    private static final AttachmentExtraHolder DEFAULT_ATTACHMENT_EXTRAS = AttachmentExtraHolder.parse(new JsonObject(), "default");
    private static final BulletExtraHolder DEFAULT_BULLET_EXTRAS = BulletExtraHolder.parse(new JsonObject(), "default");
    private static final IndexExtraHolder DEFAULT_INDEX_EXTRAS = IndexExtraHolder.parse(new JsonObject(), 40.0f, "default");

    private Extras() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static GunExtraHolder getGunExtras(@Nullable ResourcePojo<?> pojo) {
        if (pojo instanceof PojoExtrasHolder holder) {
            GunExtraHolder extras = holder.getOverriderGunExtras();
            if (extras != null) {
                return extras;
            }
        }
        return DEFAULT_GUN_EXTRAS;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static AttachmentExtraHolder getAttachmentExtras(@Nullable ResourcePojo<?> pojo) {
        if (pojo instanceof PojoExtrasHolder holder) {
            AttachmentExtraHolder extras = holder.getOverriderAttachmentExtras();
            if (extras != null) {
                return extras;
            }
        }
        return DEFAULT_ATTACHMENT_EXTRAS;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static BulletExtraHolder getBulletExtras(@Nullable ResourcePojo<?> pojo) {
        if (pojo instanceof PojoExtrasHolder holder) {
            BulletExtraHolder extras = holder.getOverriderBulletExtras();
            if (extras != null) {
                return extras;
            }
        }
        return DEFAULT_BULLET_EXTRAS;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static IndexExtraHolder getIndexExtras(@Nullable ResourcePojo<?> pojo) {
        if (pojo instanceof PojoExtrasHolder holder) {
            IndexExtraHolder extras = holder.getOverriderIndexExtras();
            if (extras != null) {
                return extras;
            }
        }
        return DEFAULT_INDEX_EXTRAS;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isHidden(@Nullable ResourcePojo<?> pojo) {
        if (pojo instanceof _DataIndex<?> index) {
            return index.getHideInGame();
        }
        return false;
    }
}
