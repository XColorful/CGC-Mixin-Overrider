package dev.xcolorful.cgcmixin.overrider.forge.mixin;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtrasNbt;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.attachment.AttachmentCategory;
import dev.xcolorful.customgun.core.api.entity.shooter.modifier.ShooterGunModifierCache;
import dev.xcolorful.customgun.core.api.resource.ResourceTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 在 CGC 枪械属性缓存初始化读取内置配件修饰处应用 F11
 * {@code extras.apply_builtin_attachments_modifiers} 开关。
 * <p>
 * 未显式配置该字段时保持 CGC 既有默认（允许内置配件修饰），显式配置为 false 时跳过内置配件。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = ShooterGunModifierCache.class, remap = false)
public abstract class ShooterGunModifierCacheMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Redirect(method = "initAttachmentModifiers",
            at = @At(value = "INVOKE",
                    target = "Ldev/xcolorful/customgun/core/api/item/IGun;getBuiltinAttachmentLocation(Lnet/minecraft/world/item/ItemStack;Ldev/xcolorful/customgun/core/api/item/attachment/AttachmentCategory;)Lnet/minecraft/resources/ResourceLocation;"),
            remap = false)
    private ResourceLocation cgcmoverrider$gateBuiltinAttachment(IGun iGun, ItemStack gunItem, AttachmentCategory category) {
        if (!GunExtrasNbt.shouldApplyBuiltinAttachmentsModifiers(gunItem)) {
            return ResourceTag.NULL_LOCATION;
        }
        return iGun.getBuiltinAttachmentLocation(gunItem, category);
    }
}
