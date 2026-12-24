package dev.xcolorful.cgcmixin.overrider.core.extras;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.storage.PlayerExtras;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * 枪械物品 NBT 与玩家扩展数据中的 {@code Extras} 乘数/覆盖值读取（对应上游 {@code GunKeys} / {@code GunExtras}）。
 * <p>
 * 枪械侧读取物品标签根下的 {@code Extras} 复合标签；玩家侧直接读取 Overrider 玩家扩展数据复合标签。
 */
@NeedHumanReview
@PureAiGenerated
public final class GunExtrasNbt {

    public static final String ROOT_KEY = "Extras";
    public static final String AIM_SHAKE_X_MODIFIER = "AimShakeXModifier";
    public static final String AIM_SHAKE_Y_MODIFIER = "AimShakeYModifier";
    public static final String AIM_SHAKE_FREQUENCY_MODIFIER = "AimShakeFrequencyModifier";
    public static final String DURABILITY_DAMAGE = "DurabilityDamage";
    public static final String OVERRIDE_BLOCKING_POWER = "OverrideBlockingPower";

    private GunExtrasNbt() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable CompoundTag getGunRootTag(ItemStack gunItem) {
        CompoundTag tag = gunItem.getTag();
        if (tag == null || !tag.contains(ROOT_KEY, Tag.TAG_COMPOUND)) {
            return null;
        }
        return tag.getCompound(ROOT_KEY);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable CompoundTag getPlayerRootTag(LivingEntity player) {
        return PlayerExtras.getPlayerExtraData(player);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static float getGunFloat(ItemStack gunItem, String key, float defaultValue) {
        CompoundTag root = getGunRootTag(gunItem);
        if (root == null || !root.contains(key, Tag.TAG_FLOAT)) {
            return defaultValue;
        }
        return root.getFloat(key);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static float getPlayerFloat(LivingEntity player, String key, float defaultValue) {
        CompoundTag root = getPlayerRootTag(player);
        if (root == null || !root.contains(key, Tag.TAG_FLOAT)) {
            return defaultValue;
        }
        return root.getFloat(key);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static float getAimShakeXModifier(@Nullable LivingEntity shooter, ItemStack gunItem) {
        return getGunFloat(gunItem, AIM_SHAKE_X_MODIFIER, 1.0f)
                * (shooter == null ? 1.0f : getPlayerFloat(shooter, AIM_SHAKE_X_MODIFIER, 1.0f));
    }

    @NeedHumanReview
    @PureAiGenerated
    public static float getAimShakeYModifier(@Nullable LivingEntity shooter, ItemStack gunItem) {
        return getGunFloat(gunItem, AIM_SHAKE_Y_MODIFIER, 1.0f)
                * (shooter == null ? 1.0f : getPlayerFloat(shooter, AIM_SHAKE_Y_MODIFIER, 1.0f));
    }

    @NeedHumanReview
    @PureAiGenerated
    public static float getAimShakeFrequencyModifier(@Nullable LivingEntity shooter, ItemStack gunItem) {
        return getGunFloat(gunItem, AIM_SHAKE_FREQUENCY_MODIFIER, 1.0f)
                * (shooter == null ? 1.0f : getPlayerFloat(shooter, AIM_SHAKE_FREQUENCY_MODIFIER, 1.0f));
    }

    @NeedHumanReview
    @PureAiGenerated
    public static int getDurabilityDamage(ItemStack gunItem) {
        CompoundTag root = getGunRootTag(gunItem);
        if (root == null || !root.contains(DURABILITY_DAMAGE, Tag.TAG_INT)) {
            return 0;
        }
        return root.getInt(DURABILITY_DAMAGE);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setDurabilityDamage(ItemStack gunItem, int value) {
        CompoundTag tag = gunItem.getOrCreateTag();
        CompoundTag root = tag.contains(ROOT_KEY, Tag.TAG_COMPOUND) ? tag.getCompound(ROOT_KEY) : new CompoundTag();
        root.putInt(DURABILITY_DAMAGE, value);
        tag.put(ROOT_KEY, root);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable Float getOverrideBlockingPower(ItemStack gunItem) {
        CompoundTag root = getGunRootTag(gunItem);
        if (root == null || !root.contains(OVERRIDE_BLOCKING_POWER, Tag.TAG_FLOAT)) {
            return null;
        }
        return root.getFloat(OVERRIDE_BLOCKING_POWER);
    }
}
