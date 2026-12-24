package dev.xcolorful.cgcmixin.overrider.core.extras;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.storage.PlayerExtras;
import dev.xcolorful.cgcmixin.overrider.core.storage.PlayerExtrasServer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import dev.xcolorful.customgun.core.api.entity.ShootState;
import dev.xcolorful.customgun.core.entity.shooter.modifier.ShooterGunModifierManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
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
    public static final String MISSILE_FLIGHT_PROFILE_TYPE = GunKeys.MISSILE_FLIGHT_PROFILE_TYPE;
    public static final String ENFORCING_SIMPLE_LOCK_MODE = GunKeys.ENFORCING_SIMPLE_LOCK_MODE;
    public static final String OVERRIDE_TEXTURE = GunKeys.OVERRIDE_TEXTURE;
    public static final String HIDE_AMMO_COUNT = GunKeys.HIDE_AMMO_COUNT;
    public static final String OVERRIDE_AMMO_COUNT = GunKeys.OVERRIDE_AMMO_COUNT;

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

    @NeedHumanReview
    @PureAiGenerated
    public static boolean getEnforcingSimpleLocking(ItemStack gunItem) {
        return getGunBoolean(gunItem, ENFORCING_SIMPLE_LOCK_MODE, false);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setEnforcingSimpleLocking(ItemStack gunItem, boolean value) {
        setGunBoolean(gunItem, ENFORCING_SIMPLE_LOCK_MODE, value);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable Integer getMissileFlightProfileType(ItemStack gunItem) {
        CompoundTag root = getGunRootTag(gunItem);
        if (root == null || !root.contains(MISSILE_FLIGHT_PROFILE_TYPE, Tag.TAG_INT)) {
            return null;
        }
        return root.getInt(MISSILE_FLIGHT_PROFILE_TYPE);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setMissileFlightProfileType(ItemStack gunItem, int value) {
        if (value < 0) {
            removeGunKey(gunItem, MISSILE_FLIGHT_PROFILE_TYPE);
        } else {
            setGunInt(gunItem, MISSILE_FLIGHT_PROFILE_TYPE, value);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable String getGunUuid(ItemStack gunItem) {
        String value = getGunString(gunItem, GunKeys.GUN_UUID);
        if (value != null && !value.isEmpty()) {
            return value;
        }
        return getGunString(gunItem, "Gun_UUID");
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean hasGunUuidKey(ItemStack gunItem) {
        CompoundTag root = getGunRootTag(gunItem);
        return root != null && root.contains(GunKeys.GUN_UUID, Tag.TAG_STRING)
                && !root.getString(GunKeys.GUN_UUID).isEmpty();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setGunUuid(ItemStack gunItem, @Nullable String value) {
        setGunString(gunItem, GunKeys.GUN_UUID, value);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable String getOverrideTexture(ItemStack gunItem) {
        return getGunString(gunItem, OVERRIDE_TEXTURE);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setOverrideTexture(ItemStack gunItem, @Nullable String value) {
        setGunString(gunItem, OVERRIDE_TEXTURE, value);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean hasFlashlightKey(ItemStack gunItem) {
        CompoundTag root = getGunRootTag(gunItem);
        return root != null && root.contains(GunKeys.FLASHLIGHT, Tag.TAG_BYTE);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean getFlashlight(ItemStack gunItem) {
        CompoundTag root = getGunRootTag(gunItem);
        if (root != null && root.contains(GunKeys.FLASHLIGHT, Tag.TAG_BYTE)) {
            return root.getBoolean(GunKeys.FLASHLIGHT);
        }
        return dev.xcolorful.cgcmixin.overrider.core.config.ServerConfig.getDefaultFlashlightState();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setFlashlight(ItemStack gunItem, boolean value) {
        setGunBoolean(gunItem, GunKeys.FLASHLIGHT, value);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable Boolean getOverrideNightVision(ItemStack gunItem) {
        return getGunBooleanOrNull(gunItem, GunKeys.OVERRIDE_NIGHT_VISION);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setOverrideNightVision(ItemStack gunItem, @Nullable Boolean value) {
        setNullableGunBoolean(gunItem, GunKeys.OVERRIDE_NIGHT_VISION, value);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable Boolean getOverrideThermalImaging(ItemStack gunItem) {
        return getGunBooleanOrNull(gunItem, GunKeys.OVERRIDE_THERMAL_IMAGING);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setOverrideThermalImaging(ItemStack gunItem, @Nullable Boolean value) {
        setNullableGunBoolean(gunItem, GunKeys.OVERRIDE_THERMAL_IMAGING, value);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable Boolean getOverrideMonochrome(ItemStack gunItem) {
        return getGunBooleanOrNull(gunItem, GunKeys.OVERRIDE_MONOCHROME);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setOverrideMonochrome(ItemStack gunItem, @Nullable Boolean value) {
        setNullableGunBoolean(gunItem, GunKeys.OVERRIDE_MONOCHROME, value);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static @Nullable Boolean getGunBooleanOrNull(ItemStack gunItem, String key) {
        CompoundTag root = getGunRootTag(gunItem);
        if (root == null || !root.contains(key, Tag.TAG_BYTE)) {
            return null;
        }
        return root.getBoolean(key);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void setNullableGunBoolean(ItemStack gunItem, String key, @Nullable Boolean value) {
        if (value == null) {
            removeGunKey(gunItem, key);
        } else {
            setGunBoolean(gunItem, key, value);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable CompoundTag getUnderBarrelRootTag(ItemStack gunItem) {
        CompoundTag root = getGunRootTag(gunItem);
        if (root == null || !root.contains(GunKeys.UNDER_BARREL_ROOT, Tag.TAG_COMPOUND)) {
            return null;
        }
        return root.getCompound(GunKeys.UNDER_BARREL_ROOT);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static CompoundTag getOrCreateUnderBarrelRootTag(ItemStack gunItem) {
        CompoundTag root = getOrCreateGunRootTag(gunItem);
        if (!root.contains(GunKeys.UNDER_BARREL_ROOT, Tag.TAG_COMPOUND)) {
            root.put(GunKeys.UNDER_BARREL_ROOT, new CompoundTag());
        }
        return root.getCompound(GunKeys.UNDER_BARREL_ROOT);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void deleteUnderBarrelRootTag(ItemStack gunItem) {
        CompoundTag root = getGunRootTag(gunItem);
        if (root != null) {
            root.remove(GunKeys.UNDER_BARREL_ROOT);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static CompoundTag getOrCreateGunRootTag(ItemStack gunItem) {
        CompoundTag tag = gunItem.getOrCreateTag();
        if (!tag.contains(GunKeys.ROOT, Tag.TAG_COMPOUND)) {
            tag.put(GunKeys.ROOT, new CompoundTag());
        }
        return tag.getCompound(GunKeys.ROOT);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean getUsingUnderBarrel(ItemStack gunItem) {
        return getGunBoolean(gunItem, GunKeys.USING_UNDER_BARREL, false);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setUsingUnderBarrel(ItemStack gunItem, boolean value) {
        setGunBoolean(gunItem, GunKeys.USING_UNDER_BARREL, value);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable ResourceLocation getCurrentExtraAmmoLocation(ItemStack gunItem) {
        CompoundTag root = getUsingUnderBarrel(gunItem) ? getUnderBarrelRootTag(gunItem) : getGunRootTag(gunItem);
        if (root == null || !root.contains(GunKeys.EXTRA_AMMO, Tag.TAG_STRING)) {
            return null;
        }
        return ResourceLocation.tryParse(root.getString(GunKeys.EXTRA_AMMO));
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setCurrentExtraAmmoLocation(ItemStack gunItem, @Nullable ResourceLocation ammoLocation) {
        CompoundTag root = getUsingUnderBarrel(gunItem) ? getOrCreateUnderBarrelRootTag(gunItem) : getOrCreateGunRootTag(gunItem);
        if (ammoLocation == null) {
            root.remove(GunKeys.EXTRA_AMMO);
        } else {
            root.putString(GunKeys.EXTRA_AMMO, ammoLocation.toString());
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static int getOverrideBulletAmount(ItemStack gunItem) {
        return getGunInt(gunItem, GunKeys.OVERRIDE_BULLET_AMOUNT, -1);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setOverrideBulletAmount(ItemStack gunItem, @Nullable Integer value) {
        if (value == null || value < 0) {
            removeGunKey(gunItem, GunKeys.OVERRIDE_BULLET_AMOUNT);
        } else {
            setGunInt(gunItem, GunKeys.OVERRIDE_BULLET_AMOUNT, value);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean shouldHideAmmoCount(ItemStack gunItem) {
        return getGunBoolean(gunItem, HIDE_AMMO_COUNT, false);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setHideAmmoCount(ItemStack gunItem, boolean value) {
        setGunBoolean(gunItem, HIDE_AMMO_COUNT, value);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static int getOverrideAmmoCount(ItemStack gunItem) {
        return getGunInt(gunItem, OVERRIDE_AMMO_COUNT, -1);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setOverrideAmmoCount(ItemStack gunItem, @Nullable Integer value) {
        if (value == null || value < 0) {
            removeGunKey(gunItem, OVERRIDE_AMMO_COUNT);
        } else {
            setGunInt(gunItem, OVERRIDE_AMMO_COUNT, value);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean getGunBoolean(ItemStack gunItem, String key, boolean defaultValue) {
        CompoundTag root = getGunRootTag(gunItem);
        if (root == null || !root.contains(key, Tag.TAG_BYTE)) {
            return defaultValue;
        }
        return root.getBoolean(key);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static int getGunInt(ItemStack gunItem, String key, int defaultValue) {
        CompoundTag root = getGunRootTag(gunItem);
        if (root == null || !root.contains(key, Tag.TAG_INT)) {
            return defaultValue;
        }
        return root.getInt(key);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable String getGunString(ItemStack gunItem, String key) {
        CompoundTag root = getGunRootTag(gunItem);
        if (root == null || !root.contains(key, Tag.TAG_STRING)) {
            return null;
        }
        return root.getString(key);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setGunFloat(ItemStack gunItem, String key, float value) {
        getOrCreateGunRootTag(gunItem).putFloat(key, value);
        refreshModifierCache(gunItem, null);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setGunInt(ItemStack gunItem, String key, int value) {
        getOrCreateGunRootTag(gunItem).putInt(key, value);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setGunBoolean(ItemStack gunItem, String key, boolean value) {
        getOrCreateGunRootTag(gunItem).putBoolean(key, value);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setGunString(ItemStack gunItem, String key, @Nullable String value) {
        CompoundTag root = getOrCreateGunRootTag(gunItem);
        if (value == null) {
            root.remove(key);
        } else {
            root.putString(key, value);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void removeGunKey(ItemStack gunItem, String key) {
        CompoundTag root = getGunRootTag(gunItem);
        if (root != null) {
            root.remove(key);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean getPlayerBoolean(LivingEntity player, String key, boolean defaultValue) {
        CompoundTag root = getPlayerRootTag(player);
        if (root == null || !root.contains(key, Tag.TAG_BYTE)) {
            return defaultValue;
        }
        return root.getBoolean(key);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static int getPlayerInt(LivingEntity player, String key, int defaultValue) {
        CompoundTag root = getPlayerRootTag(player);
        if (root == null || !root.contains(key, Tag.TAG_INT)) {
            return defaultValue;
        }
        return root.getInt(key);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable String getPlayerString(LivingEntity player, String key) {
        CompoundTag root = getPlayerRootTag(player);
        if (root == null || !root.contains(key, Tag.TAG_STRING)) {
            return null;
        }
        return root.getString(key);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setPlayerFloat(LivingEntity player, String key, float value) {
        CompoundTag root = PlayerExtrasServerUpdate.root(player);
        root.putFloat(key, value);
        PlayerExtrasServerUpdate.commit(player, root);
        refreshModifierCache(player.getMainHandItem(), player);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setPlayerBoolean(LivingEntity player, String key, boolean value) {
        CompoundTag root = PlayerExtrasServerUpdate.root(player);
        root.putBoolean(key, value);
        PlayerExtrasServerUpdate.commit(player, root);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setPlayerString(LivingEntity player, String key, @Nullable String value) {
        CompoundTag root = PlayerExtrasServerUpdate.root(player);
        if (value == null) {
            root.remove(key);
        } else {
            root.putString(key, value);
        }
        PlayerExtrasServerUpdate.commit(player, root);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static float getRpmModifier(@Nullable LivingEntity shooter, ItemStack gunItem) {
        return getGunFloat(gunItem, GunKeys.RPM_MODIFIER, 1.0f)
                * (shooter == null ? 1.0f : getPlayerFloat(shooter, GunKeys.RPM_MODIFIER, 1.0f));
    }

    @NeedHumanReview
    @PureAiGenerated
    public static float getReloadTimeModifier(@Nullable LivingEntity shooter, ItemStack gunItem) {
        return getGunFloat(gunItem, GunKeys.RELOAD_TIME_MODIFIER, 1.0f)
                * (shooter == null ? 1.0f : getPlayerFloat(shooter, GunKeys.RELOAD_TIME_MODIFIER, 1.0f));
    }

    @NeedHumanReview
    @PureAiGenerated
    public static float getAimTimeModifier(@Nullable LivingEntity shooter, ItemStack gunItem) {
        return getGunFloat(gunItem, GunKeys.AIM_TIME_MODIFIER, 1.0f)
                * (shooter == null ? 1.0f : getPlayerFloat(shooter, GunKeys.AIM_TIME_MODIFIER, 1.0f));
    }

    @NeedHumanReview
    @PureAiGenerated
    public static float getDrawTimeModifier(@Nullable LivingEntity shooter, ItemStack gunItem) {
        return getGunFloat(gunItem, GunKeys.DRAW_TIME_MODIFIER, 1.0f)
                * (shooter == null ? 1.0f : getPlayerFloat(shooter, GunKeys.DRAW_TIME_MODIFIER, 1.0f));
    }

    @NeedHumanReview
    @PureAiGenerated
    public static float getBoltTimeModifier(@Nullable LivingEntity shooter, ItemStack gunItem) {
        return getGunFloat(gunItem, GunKeys.BOLT_TIME_MODIFIER, 1.0f)
                * (shooter == null ? 1.0f : getPlayerFloat(shooter, GunKeys.BOLT_TIME_MODIFIER, 1.0f));
    }

    @NeedHumanReview
    @PureAiGenerated
    public static float getJumpSpreadModifier(@Nullable LivingEntity shooter, ItemStack gunItem) {
        float gunBase = ExtrasLookup.getGunExtras(gunItem).jumpSpreadModifier();
        return gunBase
                * getGunFloat(gunItem, GunKeys.JUMP_SPREAD_MODIFIER, 1.0f)
                * (shooter == null ? 1.0f : getPlayerFloat(shooter, GunKeys.JUMP_SPREAD_MODIFIER, 1.0f));
    }

    @NeedHumanReview
    @PureAiGenerated
    public static float getRecoilModifier(@Nullable LivingEntity shooter, ItemStack gunItem, @Nullable ShootState state) {
        return getStateModifier(shooter, gunItem, GunKeys.getRecoilKey(state), GunKeys.getRecoilKey(null));
    }

    @NeedHumanReview
    @PureAiGenerated
    public static float getSpreadModifier(@Nullable LivingEntity shooter, ItemStack gunItem, @Nullable ShootState state) {
        return getStateModifier(shooter, gunItem, GunKeys.getSpreadKey(state), GunKeys.getSpreadKey(null));
    }

    @NeedHumanReview
    @PureAiGenerated
    private static float getStateModifier(@Nullable LivingEntity shooter, ItemStack gunItem, String key, String allKey) {
        float gunValue = getGunFloat(gunItem, key, getGunFloat(gunItem, allKey, 1.0f));
        float playerValue = shooter == null ? 1.0f
                : getPlayerFloat(shooter, key, getPlayerFloat(shooter, allKey, 1.0f));
        return gunValue * playerValue;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean shouldOnlyBoltOnRelease(ItemStack gunItem) {
        return ExtrasLookup.getGunExtras(gunItem).onlyBoltOnRelease();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean shouldDisableScrollOnAim(ItemStack gunItem) {
        return ExtrasLookup.getGunExtras(gunItem).disableScrollOnAim();
    }

    /**
     * 是否套用内置配件的属性修饰。
     * <p>
     * CGC 现有实现默认会读取内置配件修饰，因此未在枪械 {@code extras} 中显式配置
     * {@code apply_builtin_attachments_modifiers} 时保持 CGC 原有行为（返回 {@code true}）；
     * 显式配置时以配置值为准。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static boolean shouldApplyBuiltinAttachmentsModifiers(ItemStack gunItem) {
        GunExtraHolder extras = ExtrasLookup.getGunExtras(gunItem);
        if (extras.rawJson().has("apply_builtin_attachments_modifiers")) {
            return extras.applyBuiltinAttachmentsModifiers();
        }
        return true;
    }

    /**
     * 读取 {@code block_aim_while_reloading} 开关：枪械显式配置优先，否则使用配置默认值。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static boolean shouldBlockAimWhileReloading(ItemStack gunItem, boolean defaultValue) {
        Boolean configured = ExtrasLookup.getGunExtras(gunItem).blockAimWhileReloading();
        return configured != null ? configured : defaultValue;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void refreshModifierCache(ItemStack gunItem, @Nullable LivingEntity shooter) {
        if (shooter != null) {
            ShooterGunModifierManager.postChangeEvent(shooter, gunItem);
        }
    }

    /**
     * 服务端玩家扩展数据写入辅助：通过 {@code PlayerExtrasServer} 持久化并 S2C 同步，
     * 客户端写入直接更新本地缓存。
     */
    @NeedHumanReview
    @PureAiGenerated
    private static final class PlayerExtrasServerUpdate {

        private PlayerExtrasServerUpdate() {
        }

        @NeedHumanReview
        @PureAiGenerated
        private static CompoundTag root(LivingEntity player) {
            if (!player.level().isClientSide) {
                return PlayerExtrasServer.getOrCreatePlayerExtraData(player);
            }
            CompoundTag root = PlayerExtras.getPlayerExtraData(player);
            return root == null ? new CompoundTag() : root;
        }

        @NeedHumanReview
        @PureAiGenerated
        private static void commit(LivingEntity player, CompoundTag tag) {
            if (!player.level().isClientSide && player instanceof ServerPlayer serverPlayer) {
                PlayerExtrasServer.setPlayerExtraData(serverPlayer, tag);
            }
        }
    }
}
