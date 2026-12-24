package dev.xcolorful.cgcmixin.overrider.client.underbarrel;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.api.resource.ClientResourceApi;
import net.minecraft.resources.ResourceLocation;

/**
 * F04 客户端资源桥：检查下挂枪候选显示资源是否存在，避免在专用服务端加载客户端资源类。
 */
@NeedHumanReview
@PureAiGenerated
public final class GunUnderBarrelClientBridge {

    private GunUnderBarrelClientBridge() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean exists(ResourceLocation displayLocation) {
        return ClientResourceApi.getGunDisplayInstance(displayLocation) != null;
    }
}
