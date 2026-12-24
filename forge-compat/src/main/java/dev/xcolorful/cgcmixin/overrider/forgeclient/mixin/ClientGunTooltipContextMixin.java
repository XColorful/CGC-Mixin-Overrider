package dev.xcolorful.cgcmixin.overrider.forgeclient.mixin;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.metadata.IndexMetadata;
import dev.xcolorful.customgun.client.api.item.gun.GunTooltipMask;
import dev.xcolorful.customgun.client.gui.tooltip.gun.ClientGunTooltip;
import dev.xcolorful.customgun.core.gui.tooltip.gun.GunTooltip;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * 根据枪械索引元数据 {@code tooltip_hide_flags} 从 CGC 枪械 Tooltip 可见部分中隐藏对应项
 * （对应上游 {@code MixinClientGunTooltip#shouldShow}）。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = ClientGunTooltip.Context.class, remap = false)
public abstract class ClientGunTooltipContextMixin {

    @Shadow
    @Final
    public EnumSet<GunTooltipMask> visibleParts;

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "<init>", at = @At("TAIL"), remap = false)
    private void cgcmoverrider$applyTooltipHideFlags(ClientGunTooltip.View view, GunTooltip gunTooltip,
                                                     CallbackInfo ci) {
        List<String> hideFlags = IndexMetadata.getGunTooltipHideFlags(gunTooltip.gunLocation());
        if (hideFlags.isEmpty()) {
            return;
        }
        Set<String> normalizedFlags = new HashSet<>();
        for (String flag : hideFlags) {
            if (flag != null) {
                normalizedFlags.add(flag.trim().toLowerCase(Locale.ROOT));
            }
        }
        if (normalizedFlags.isEmpty()) {
            return;
        }
        this.visibleParts.removeIf(mask -> normalizedFlags.contains(mask.maskName));
    }
}
