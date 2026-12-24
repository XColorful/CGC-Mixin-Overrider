package dev.xcolorful.cgcmixin.overrider.forgeclient.mixin;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtrasNbt;
import dev.xcolorful.customgun.client.gui.tooltip.gun.ClientGunTooltip;
import dev.xcolorful.customgun.client.gui.tooltip.gun.GunStateInfoPart;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * F27 枪械 Tooltip 弹药数量隐藏/覆盖（扩展 NBT 键 {@code Extras.HideAmmoCount} 与
 * {@code Extras.OverrideAmmoCount}）：在 CGC 的 {@code GunStateInfoPart#build} 之后
 * 清空或替换 {@code view.ammoCount}。{@code OverrideAmmoCount} 为 NORMAL 格式时保留
 * {@code /上限} 后缀，非 NORMAL 格式时直接作为显示文本。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = GunStateInfoPart.class, remap = false)
public abstract class GunStateInfoPartMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "build(Ldev/xcolorful/customgun/client/gui/tooltip/gun/ClientGunTooltip$Context;Lnet/minecraft/client/gui/Font;)V",
            at = @At("TAIL"), remap = false)
    private void cgcmoverrider$applyAmmoCountOverride(ClientGunTooltip.Context context, Font font,
                                                      CallbackInfo ci) {
        ItemStack gunItem = context.gunTooltip.gunItem();
        if (GunExtrasNbt.shouldHideAmmoCount(gunItem)) {
            context.view.ammoCount = null;
            return;
        }
        int override = GunExtrasNbt.getOverrideAmmoCount(gunItem);
        if (override < 0) {
            return;
        }
        String display = String.valueOf(override);
        Component current = context.view.ammoCount;
        if (current != null) {
            String text = current.getString();
            int slash = text.indexOf('/');
            if (slash >= 0) {
                display = override + text.substring(slash);
            }
        }
        context.view.ammoCount = Component.literal(display);
        context.widenMaxWidth(24 + font.width(display));
    }
}
