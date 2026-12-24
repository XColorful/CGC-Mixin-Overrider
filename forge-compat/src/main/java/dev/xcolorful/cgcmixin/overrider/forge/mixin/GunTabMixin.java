package dev.xcolorful.cgcmixin.overrider.forge.mixin;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.metadata.IndexMetadata;
import dev.xcolorful.customgun.core.api.item.gun.GunCategory;
import dev.xcolorful.customgun.core.api.minecraft.tab.GunTab;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/**
 * 从 CGC 枪械分类创造页中过滤索引元数据 {@code misc: true} 的枪械（改为仅在 Overrider 杂项页显示，对应上游
 * {@code MixinAbstractGunItem#rewriteFillCondition}）。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = GunTab.class, remap = false)
public abstract class GunTabMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "buildGunItems", at = @At("RETURN"), remap = false)
    private static void cgcmoverrider$filterMisc(GunCategory gunCategory,
                                                 CallbackInfoReturnable<List<ItemStack>> cir) {
        List<ItemStack> items = cir.getReturnValue();
        if (items != null) {
            items.removeIf(IndexMetadata::isMiscGun);
        }
    }
}
