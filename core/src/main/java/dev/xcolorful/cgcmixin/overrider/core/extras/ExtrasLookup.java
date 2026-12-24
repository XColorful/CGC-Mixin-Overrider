package dev.xcolorful.cgcmixin.overrider.core.extras;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.gun.IGunGetter;
import dev.xcolorful.customgun.core.api.resource.ResourceApi;
import dev.xcolorful.customgun.core.resource.instance.data.AttachmentIndexInstance;
import dev.xcolorful.customgun.core.resource.instance.data.GunIndexInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * 从 CGC 物品与服务端/客户端资源索引中读取扩展数据的查询入口。
 */
@NeedHumanReview
@PureAiGenerated
public final class ExtrasLookup {

    private ExtrasLookup() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static GunExtraHolder getGunExtras(ItemStack gunItem) {
        @Nullable IGun iGun = IGunGetter.fromItemStack(gunItem);
        if (iGun == null) {
            return Extras.getGunExtras(null);
        }
        return getGunExtras(iGun.getGunLocation(gunItem));
    }

    @NeedHumanReview
    @PureAiGenerated
    public static GunExtraHolder getGunExtras(ResourceLocation gunLocation) {
        GunIndexInstance gunIndexInstance = ResourceApi.getGunIndexInstance(gunLocation);
        if (gunIndexInstance == null) {
            return Extras.getGunExtras(null);
        }
        return Extras.getGunExtras(gunIndexInstance.getGunData());
    }

    @NeedHumanReview
    @PureAiGenerated
    public static AttachmentExtraHolder getAttachmentExtras(@Nullable ResourceLocation attachmentLocation) {
        AttachmentIndexInstance attachmentIndexInstance = ResourceApi.getAttachmentIndexInstance(attachmentLocation);
        if (attachmentIndexInstance == null) {
            return Extras.getAttachmentExtras(null);
        }
        return Extras.getAttachmentExtras(attachmentIndexInstance.getAttachmentData());
    }
}
