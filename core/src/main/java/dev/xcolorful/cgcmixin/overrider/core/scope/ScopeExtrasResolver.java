package dev.xcolorful.cgcmixin.overrider.core.scope;

import dev.xcolorful.cgcmixin.overrider.client.config.ClientConfig;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.extras.AttachmentExtraHolder;
import dev.xcolorful.cgcmixin.overrider.core.extras.Extras;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtrasNbt;
import dev.xcolorful.customgun.core.api.resource.ResourceApi;
import dev.xcolorful.customgun.core.api.resource.ResourceTag;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.attachment.AttachmentCategory;
import dev.xcolorful.customgun.core.api.item.gun.IGunGetter;
import dev.xcolorful.customgun.core.resource.instance.data.AttachmentIndexInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * F23 瞄具高级渲染状态解析：读取已安装/内置 SCOPE 配件的
 * {@code advanced_rendering}、{@code night_vision}、{@code thermal_imaging}、{@code monochrome}，
 * 并应用枪械 NBT 覆盖（{@code Extras.Override*}）优先于配件配置的规则，
 * 对应上游 {@code TACZExpandsClient.isAdvancedRendering/shouldUseThermalImaging/shouldUseNightVision/isMonochrome}。
 */
@NeedHumanReview
@PureAiGenerated
public final class ScopeExtrasResolver {

    private ScopeExtrasResolver() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable ResourceLocation getScopeAttachmentLocation(ItemStack gunItem) {
        IGun iGun = IGunGetter.fromItemStack(gunItem);
        if (iGun == null) {
            return null;
        }
        ResourceLocation location = iGun.getAttachmentLocation(gunItem, AttachmentCategory.SCOPE);
        if (location.equals(ResourceTag.NULL_LOCATION)) {
            location = iGun.getBuiltinAttachmentLocation(gunItem, AttachmentCategory.SCOPE);
        }
        return location.equals(ResourceTag.NULL_LOCATION) ? null : location;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable AttachmentExtraHolder getScopeExtras(ItemStack gunItem) {
        ResourceLocation location = getScopeAttachmentLocation(gunItem);
        if (location == null) {
            return null;
        }
        AttachmentIndexInstance instance = ResourceApi.getAttachmentIndexInstance(location);
        if (instance == null) {
            return null;
        }
        return Extras.getAttachmentExtras(instance.getAttachmentData());
    }

    /**
     * 与上游一致：总开关关闭或无 SCOPE 配件时返回 false；
     * 配件 {@code advanced_rendering} 为空时回退客户端配置 {@code enableAdvancedRenderingByDefault}。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static boolean isAdvancedRendering(ItemStack gunItem) {
        if (!ClientConfig.getEnableRenderFunc()) {
            return false;
        }
        AttachmentExtraHolder extras = getScopeExtras(gunItem);
        if (extras == null) {
            return false;
        }
        Boolean advanced = extras.advancedRendering();
        return advanced != null ? advanced : ClientConfig.getEnableAdvancedRenderingByDefault();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean shouldUseThermalImaging(ItemStack gunItem) {
        if (!ClientConfig.getEnableRenderFunc()) {
            return false;
        }
        Boolean override = GunExtrasNbt.getOverrideThermalImaging(gunItem);
        if (override != null) {
            return override;
        }
        AttachmentExtraHolder extras = getScopeExtras(gunItem);
        return extras != null && extras.thermalImaging();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean shouldUseNightVision(ItemStack gunItem) {
        if (!ClientConfig.getEnableRenderFunc()) {
            return false;
        }
        Boolean override = GunExtrasNbt.getOverrideNightVision(gunItem);
        if (override != null) {
            return override;
        }
        AttachmentExtraHolder extras = getScopeExtras(gunItem);
        return extras != null && extras.nightVision();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isMonochrome(ItemStack gunItem) {
        if (!ClientConfig.getEnableRenderFunc()) {
            return false;
        }
        Boolean override = GunExtrasNbt.getOverrideMonochrome(gunItem);
        if (override != null) {
            return override;
        }
        AttachmentExtraHolder extras = getScopeExtras(gunItem);
        return extras != null && extras.monochrome();
    }
}
