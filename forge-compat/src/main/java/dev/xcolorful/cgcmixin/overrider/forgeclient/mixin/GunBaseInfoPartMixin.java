package dev.xcolorful.cgcmixin.overrider.forgeclient.mixin;

import dev.xcolorful.cgcmixin.overrider.client.gui.tooltip.TooltipExtensionHelper;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.api.item.gun.GunTooltipMask;
import dev.xcolorful.customgun.client.gui.tooltip.gun.ClientGunTooltip;
import dev.xcolorful.customgun.client.gui.tooltip.gun.GunBaseInfoPart;
import net.minecraft.client.gui.Font;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * F27 枪械 Tooltip 基础信息扩展：生成自定义子弹数据/弹丸数覆盖文本，并在显示 BASE_INFO 时计入高度。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = GunBaseInfoPart.class, remap = false)
public abstract class GunBaseInfoPartMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "build(Ldev/xcolorful/customgun/client/gui/tooltip/gun/ClientGunTooltip$Context;Lnet/minecraft/client/gui/Font;)V",
            at = @At("TAIL"), remap = false)
    private void cgcmoverrider$buildBaseInfo(ClientGunTooltip.Context context, Font font, CallbackInfo ci) {
        TooltipExtensionHelper.buildGunBaseInfo(context, font);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "measureHeight(Ldev/xcolorful/customgun/client/gui/tooltip/gun/ClientGunTooltip$Context;)I",
            at = @At("RETURN"), cancellable = true, remap = false)
    private void cgcmoverrider$measureBaseInfo(ClientGunTooltip.Context context,
                                               CallbackInfoReturnable<Integer> cir) {
        if (!context.visibleParts.contains(GunTooltipMask.BASE_INFO)) {
            return;
        }
        int extra = TooltipExtensionHelper.getHeight(context, context);
        if (extra > 0) {
            cir.setReturnValue(cir.getReturnValue() + extra);
        }
    }
}
