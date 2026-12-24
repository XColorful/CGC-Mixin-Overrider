package dev.xcolorful.cgcmixin.overrider.core.ammo;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * F03 临时切换弹种成功事件，供后续动画/模型控制（{@code auto_model_control} /
 * {@code change_model_delay}）等扩展订阅。
 */
@NeedHumanReview
@PureAiGenerated
public record GunAmmoSwitchEvent(
        ServerPlayer player,
        ItemStack gunItem,
        @Nullable ResourceLocation previousAmmoLocation,
        ResourceLocation currentAmmoLocation,
        boolean autoModelControl,
        float changeModelDelay
) {
}
