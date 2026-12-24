package dev.xcolorful.cgcmixin.overrider.core.ammo;

import org.jetbrains.annotations.Nullable;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.item.IAmmo;
import dev.xcolorful.customgun.core.api.item.IAmmoBox;
import dev.xcolorful.customgun.core.api.item.ammo.IAmmoGetter;
import dev.xcolorful.customgun.core.api.item.ammobox.IAmmoBoxGetter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * F03 背包弹药统计：区分普通弹药、无限供弹弹药箱与全能创造弹药箱。
 */
@NeedHumanReview
@PureAiGenerated
public final class GunAmmoInventory {

    private static final int INFINITE_AMOUNT = 9999;

    private GunAmmoInventory() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public record Result(int amount, boolean allTypeCreative) {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Result countAmmo(Player player, ResourceLocation ammoLocation) {
        Inventory inventory = player.getInventory();
        long total = 0L;
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (stack.isEmpty()) {
                continue;
            }
            @Nullable IAmmoBox iAmmoBox = IAmmoBoxGetter.fromItemStack(stack);
            if (iAmmoBox != null) {
                if (iAmmoBox.isAlmightyAmmo(stack) && iAmmoBox.hasInfiniteFeed(stack)) {
                    return new Result(INFINITE_AMOUNT, true);
                }
                if (ammoLocation.equals(iAmmoBox.getAmmoLocation(stack))) {
                    if (iAmmoBox.hasInfiniteFeed(stack)) {
                        return new Result(INFINITE_AMOUNT, false);
                    }
                    total += Math.max(0, iAmmoBox.getAmmoCount(stack));
                }
                continue;
            }
            @Nullable IAmmo iAmmo = IAmmoGetter.fromItemStack(stack);
            if (iAmmo == null) {
                continue;
            }
            if (iAmmo.isAlmightyAmmo(stack) && iAmmo.hasInfiniteFeed(stack)) {
                return new Result(INFINITE_AMOUNT, true);
            }
            if (ammoLocation.equals(iAmmo.getAmmoLocation(stack))) {
                if (iAmmo.hasInfiniteFeed(stack)) {
                    return new Result(INFINITE_AMOUNT, false);
                }
                total += Math.max(0, iAmmo.getAmmoCount(stack));
            }
        }
        return new Result((int) Math.min(Integer.MAX_VALUE, total), false);
    }
}
