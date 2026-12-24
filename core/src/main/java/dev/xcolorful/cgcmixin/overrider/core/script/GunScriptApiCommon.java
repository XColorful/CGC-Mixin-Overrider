package dev.xcolorful.cgcmixin.overrider.core.script;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtraAmmoResolver;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtrasNbt;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunKeys;
import dev.xcolorful.cgcmixin.overrider.core.extras.UnderBarrel;
import dev.xcolorful.cgcmixin.overrider.core.underbarrel.GunUnderBarrelResolver;
import dev.xcolorful.customgun.core.api.entity.ILivingShooter;
import dev.xcolorful.customgun.core.api.entity.ShootState;
import dev.xcolorful.customgun.core.api.item.IGun;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * F11 枪械脚本 API 的公共委托层（对应上游 {@code GunScriptAPICommon}）。
 * <p>
 * 服务端实现由 {@link GunScriptApiServer} 注册，客户端实现由
 * {@code dev.xcolorful.cgcmixin.overrider.client.script.GunScriptApiClient} 注册；
 * 扩展数据读写直接操作枪械 NBT {@code Extras} 与玩家扩展数据。
 * 依赖 F12/F13/F14 的表达式与动作入口保留委托钩子，未接入时安全降级。
 */
@NeedHumanReview
@PureAiGenerated
public final class GunScriptApiCommon {

    @NeedHumanReview
    @PureAiGenerated
    public interface ServerDelegate {
        int getPlayerScoreInt(LivingEntity player, String name);

        float getPlayerScoreFloat(LivingEntity player, String name);

        String getPlayerScoreString(LivingEntity player, String name);

        default boolean setPlayerScoreInt(LivingEntity player, String name, int value) {
            return false;
        }

        default boolean setPlayerScoreFloat(LivingEntity player, String name, float value) {
            return false;
        }

        default boolean setPlayerScoreString(LivingEntity player, String name, String value) {
            return false;
        }

        default boolean dispatchSignal(LivingEntity player, String signal, int duration) {
            return false;
        }

        default @Nullable String parseExpression(LivingEntity player, String expression) {
            return null;
        }

        default void modify(LivingEntity player, String name, String action, String expression) {
        }

        default void storeLockingTarget(LivingEntity player) {
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public interface ClientDelegate {
        int getPlayerScoreInt(LivingEntity player, String name);

        float getPlayerScoreFloat(LivingEntity player, String name);

        String getPlayerScoreString(LivingEntity player, String name);

        default void refreshVariable(LivingEntity player, String variable) {
        }

        default void refreshAllVariable(LivingEntity player) {
        }

        default int getWindowWidth() {
            return 0;
        }

        default int getWindowHeight() {
            return 0;
        }

        default int getGuiScaledWidth() {
            return 0;
        }

        default int getGuiScaledHeight() {
            return 0;
        }

        default double getGuiScale() {
            return 0.0;
        }
    }

    private static @Nullable ServerDelegate serverDelegate;
    private static @Nullable ClientDelegate clientDelegate;

    private GunScriptApiCommon() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setServerDelegate(@Nullable ServerDelegate delegate) {
        serverDelegate = delegate;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setClientDelegate(@Nullable ClientDelegate delegate) {
        clientDelegate = delegate;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static int getPlayerScoreInt(@Nullable LivingEntity player, String name) {
        if (player == null) {
            return 0;
        }
        if (player.level().isClientSide) {
            return clientDelegate == null ? 0 : clientDelegate.getPlayerScoreInt(player, name);
        }
        return serverDelegate == null ? 0 : serverDelegate.getPlayerScoreInt(player, name);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static float getPlayerScoreFloat(@Nullable LivingEntity player, String name) {
        if (player == null) {
            return 0.0f;
        }
        if (player.level().isClientSide) {
            return clientDelegate == null ? 0.0f : clientDelegate.getPlayerScoreFloat(player, name);
        }
        return serverDelegate == null ? 0.0f : serverDelegate.getPlayerScoreFloat(player, name);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static String getPlayerScoreString(@Nullable LivingEntity player, String name) {
        if (player == null) {
            return "";
        }
        if (player.level().isClientSide) {
            return clientDelegate == null ? "" : clientDelegate.getPlayerScoreString(player, name);
        }
        return serverDelegate == null ? "" : serverDelegate.getPlayerScoreString(player, name);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean setPlayerScoreInt(@Nullable LivingEntity player, String name, int value) {
        if (player == null || player.level().isClientSide || serverDelegate == null) {
            return false;
        }
        return serverDelegate.setPlayerScoreInt(player, name, value);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean setPlayerScoreFloat(@Nullable LivingEntity player, String name, float value) {
        if (player == null || player.level().isClientSide || serverDelegate == null) {
            return false;
        }
        return serverDelegate.setPlayerScoreFloat(player, name, value);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean setPlayerScoreString(@Nullable LivingEntity player, String name, String value) {
        if (player == null || player.level().isClientSide || serverDelegate == null) {
            return false;
        }
        return serverDelegate.setPlayerScoreString(player, name, value);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean dispatchSignal(@Nullable LivingEntity player, String signal, int duration) {
        if (player == null || player.level().isClientSide || serverDelegate == null) {
            return false;
        }
        return serverDelegate.dispatchSignal(player, signal, duration);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable String parseExpression(@Nullable LivingEntity player, String expression) {
        if (player == null || player.level().isClientSide || serverDelegate == null) {
            return null;
        }
        return serverDelegate.parseExpression(player, expression);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void refreshVariable(@Nullable LivingEntity player, String variable) {
        if (player != null && player.level().isClientSide && clientDelegate != null) {
            clientDelegate.refreshVariable(player, variable);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void refreshAllVariable(@Nullable LivingEntity player) {
        if (player != null && player.level().isClientSide && clientDelegate != null) {
            clientDelegate.refreshAllVariable(player);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void modify(@Nullable LivingEntity player, String name, String action, String expression) {
        if (player != null && !player.level().isClientSide && serverDelegate != null) {
            serverDelegate.modify(player, name, action, expression);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void storeLockingTarget(@Nullable LivingEntity player) {
        if (player != null && !player.level().isClientSide && serverDelegate != null) {
            serverDelegate.storeLockingTarget(player);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static int getWindowWidth() {
        return clientDelegate == null ? 0 : clientDelegate.getWindowWidth();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static int getWindowHeight() {
        return clientDelegate == null ? 0 : clientDelegate.getWindowHeight();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static int getGuiScaledWidth() {
        return clientDelegate == null ? 0 : clientDelegate.getGuiScaledWidth();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static int getGuiScaledHeight() {
        return clientDelegate == null ? 0 : clientDelegate.getGuiScaledHeight();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static double getGuiScale() {
        return clientDelegate == null ? 0.0 : clientDelegate.getGuiScale();
    }

    // --------Gun/Player Extras NBT access--------

    @NeedHumanReview
    @PureAiGenerated
    public static CompoundTag getGunExtrasTag(ItemStack gunItem) {
        CompoundTag root = GunExtrasNbt.getGunRootTag(gunItem);
        return root == null ? new CompoundTag() : root;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static CompoundTag getPlayerExtrasTag(@Nullable LivingEntity player) {
        if (player == null) {
            return new CompoundTag();
        }
        CompoundTag root = GunExtrasNbt.getPlayerRootTag(player);
        return root == null ? new CompoundTag() : root;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static float getGunExtraFloat(ItemStack gunItem, String key, float defaultValue) {
        return GunExtrasNbt.getGunFloat(gunItem, key, defaultValue);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static int getGunExtraInt(ItemStack gunItem, String key, int defaultValue) {
        return GunExtrasNbt.getGunInt(gunItem, key, defaultValue);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static String getGunExtraString(ItemStack gunItem, String key) {
        String value = GunExtrasNbt.getGunString(gunItem, key);
        return value == null ? "" : value;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean getGunExtraBoolean(ItemStack gunItem, String key, boolean defaultValue) {
        return GunExtrasNbt.getGunBoolean(gunItem, key, defaultValue);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setGunExtraFloat(@Nullable LivingEntity shooter, ItemStack gunItem, String key, float value) {
        GunExtrasNbt.setGunFloat(gunItem, key, value);
        if (shooter != null) {
            GunExtrasNbt.refreshModifierCache(gunItem, shooter);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setGunExtraInt(ItemStack gunItem, String key, int value) {
        GunExtrasNbt.setGunInt(gunItem, key, value);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setGunExtraString(ItemStack gunItem, String key, @Nullable String value) {
        GunExtrasNbt.setGunString(gunItem, key, value);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setGunExtraBoolean(@Nullable LivingEntity shooter, ItemStack gunItem, String key, boolean value) {
        GunExtrasNbt.setGunBoolean(gunItem, key, value);
        if (shooter != null) {
            GunExtrasNbt.refreshModifierCache(gunItem, shooter);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void removeGunExtra(@Nullable LivingEntity shooter, ItemStack gunItem, String key) {
        GunExtrasNbt.removeGunKey(gunItem, key);
        if (shooter != null) {
            GunExtrasNbt.refreshModifierCache(gunItem, shooter);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean getUsingUnderBarrel(ItemStack gunItem) {
        return GunExtrasNbt.getUsingUnderBarrel(gunItem);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setUsingUnderBarrel(@Nullable LivingEntity shooter, ItemStack gunItem, boolean value) {
        GunExtrasNbt.setUsingUnderBarrel(gunItem, value);
        if (shooter != null) {
            GunExtrasNbt.refreshModifierCache(gunItem, shooter);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static String getCurrentExtraAmmoId(ItemStack gunItem) {
        var currentExtraAmmoLocation = GunExtrasNbt.getCurrentExtraAmmoLocation(gunItem);
        return currentExtraAmmoLocation == null ? "" : currentExtraAmmoLocation.toString();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setCurrentExtraAmmoId(@Nullable LivingEntity shooter, ItemStack gunItem, @Nullable String ammoId) {
        GunExtrasNbt.setCurrentExtraAmmoLocation(gunItem, ammoId == null || ammoId.isEmpty() ? null : ResourceLocation.tryParse(ammoId));
        if (shooter != null) {
            GunExtrasNbt.refreshModifierCache(gunItem, shooter);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static CompoundTag getUnderBarrelRootTag(ItemStack gunItem) {
        CompoundTag root = GunExtrasNbt.getUnderBarrelRootTag(gunItem);
        return root == null ? new CompoundTag() : root;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static CompoundTag getOrCreateUnderBarrelRootTag(ItemStack gunItem) {
        return GunExtrasNbt.getOrCreateUnderBarrelRootTag(gunItem);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void deleteUnderBarrelRootTag(ItemStack gunItem) {
        GunExtrasNbt.deleteUnderBarrelRootTag(gunItem);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static float getRpmModifier(@Nullable LivingEntity shooter, ItemStack gunItem) {
        return GunExtrasNbt.getRpmModifier(shooter, gunItem);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static float getAimTimeModifier(@Nullable LivingEntity shooter, ItemStack gunItem) {
        return GunExtrasNbt.getAimTimeModifier(shooter, gunItem);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static float getReloadTimeModifier(@Nullable LivingEntity shooter, ItemStack gunItem) {
        return GunExtrasNbt.getReloadTimeModifier(shooter, gunItem);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static float getDrawTimeModifier(@Nullable LivingEntity shooter, ItemStack gunItem) {
        return GunExtrasNbt.getDrawTimeModifier(shooter, gunItem);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static float getBoltTimeModifier(@Nullable LivingEntity shooter, ItemStack gunItem) {
        return GunExtrasNbt.getBoltTimeModifier(shooter, gunItem);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static float getJumpSpreadModifier(@Nullable LivingEntity shooter, ItemStack gunItem) {
        return GunExtrasNbt.getJumpSpreadModifier(shooter, gunItem);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static float getRecoilModifier(@Nullable LivingEntity shooter, ItemStack gunItem) {
        ShootState state = shooter == null ? null : ShootState.fromLivingShooter(shooter);
        return GunExtrasNbt.getRecoilModifier(shooter, gunItem, state);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static float getSpreadModifier(@Nullable LivingEntity shooter, ItemStack gunItem) {
        ShootState state = shooter == null ? null : ShootState.fromLivingShooter(shooter);
        return GunExtrasNbt.getSpreadModifier(shooter, gunItem, state);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setPlayerExtraFloat(@Nullable LivingEntity player, String key, float value) {
        if (player != null) {
            GunExtrasNbt.setPlayerFloat(player, key, value);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setPlayerExtraBoolean(@Nullable LivingEntity player, String key, boolean value) {
        if (player != null) {
            GunExtrasNbt.setPlayerBoolean(player, key, value);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setPlayerExtraString(@Nullable LivingEntity player, String key, @Nullable String value) {
        if (player != null) {
            GunExtrasNbt.setPlayerString(player, key, value);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static float getPlayerExtraFloat(@Nullable LivingEntity player, String key, float defaultValue) {
        return player == null ? defaultValue : GunExtrasNbt.getPlayerFloat(player, key, defaultValue);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static String getPlayerExtraString(@Nullable LivingEntity player, String key) {
        if (player == null) {
            return "";
        }
        String value = GunExtrasNbt.getPlayerString(player, key);
        return value == null ? "" : value;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean getPlayerExtraBoolean(@Nullable LivingEntity player, String key, boolean defaultValue) {
        return player != null && GunExtrasNbt.getPlayerBoolean(player, key, defaultValue);
    }

    /**
     * 外部（F12/F14）可读取的当前键名常量透传，避免脚本侧硬编码字符串。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static String getModifierKeyName(String name) {
        return switch (name) {
            case "RPM" -> GunKeys.RPM_MODIFIER;
            case "Reload" -> GunKeys.RELOAD_TIME_MODIFIER;
            case "Aim" -> GunKeys.AIM_TIME_MODIFIER;
            case "Draw" -> GunKeys.DRAW_TIME_MODIFIER;
            case "Bolt" -> GunKeys.BOLT_TIME_MODIFIER;
            case "JumpSpread" -> GunKeys.JUMP_SPREAD_MODIFIER;
            default -> name;
        };
    }

    @NeedHumanReview
    @PureAiGenerated
    public static String getCurrentAmmoId(ItemStack gunItem) {
        var ammoLocation = GunExtraAmmoResolver.getCurrentAmmoLocation(gunItem);
        return ammoLocation == null ? "" : ammoLocation.toString();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static int getCurrentAmmoAmount(ItemStack gunItem) {
        return GunExtraAmmoResolver.getCurrentAmmoAmount(GunExtraAmmoResolver.getGunData(gunItem), gunItem);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static java.util.List<ResourceLocation> getAvailableAmmoIds(ItemStack gunItem) {
        return GunExtraAmmoResolver.getSelectableAmmoLocations(gunItem);
    }

    /**
     * 通过反射构造 LuaJ 1-based 字符串表，避免 Overrider 编译期引入 LuaJ 第三方依赖；
     * LuaJ 由 CGC 脚本引擎在运行时提供。返回类型为 Object，实际值为 LuaTable。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable Object getAvailableAmmoIdsLuaTable(ItemStack gunItem) {
        java.util.List<ResourceLocation> ammoLocations = getAvailableAmmoIds(gunItem);
        try {
            Class<?> luaValueClass = Class.forName("org.luaj.vm2.LuaValue");
            Class<?> luaTableClass = Class.forName("org.luaj.vm2.LuaTable");
            Object table = luaTableClass.getDeclaredConstructor().newInstance();
            java.lang.reflect.Method valueOf = luaValueClass.getMethod("valueOf", String.class);
            java.lang.reflect.Method set = luaTableClass.getMethod("set", int.class, luaValueClass);
            for (int i = 0; i < ammoLocations.size(); i++) {
                Object value = valueOf.invoke(null, ammoLocations.get(i).toString());
                set.invoke(table, i + 1, value);
            }
            return table;
        } catch (ReflectiveOperationException e) {
            dev.xcolorful.cgcmixin.overrider.CgcmOverrider.LOGGER.warn("Failed to create LuaTable for available ammo ids", e);
            return null;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static int getConsumableAmmoCount(@Nullable ILivingShooter iLivingShooter,
                                             @Nullable LivingEntity livingShooter,
                                             @Nullable IGun iGun, ItemStack gunItem) {
        if (iGun == null || livingShooter == null) {
            return 0;
        }
        return iGun.getConsumableAmmoCount(livingShooter, gunItem);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static int consumeAmmoOnce(@Nullable ILivingShooter iLivingShooter,
                                      @Nullable LivingEntity livingShooter,
                                      @Nullable IGun iGun, ItemStack gunItem) {
        if (iGun == null || livingShooter == null) {
            return 0;
        }
        return iGun.consumeAmmoOnce(livingShooter, gunItem);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static int getOverrideBulletAmount(ItemStack gunItem) {
        return GunExtrasNbt.getOverrideBulletAmount(gunItem);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setOverrideBulletAmount(@Nullable LivingEntity shooter, ItemStack gunItem, int value) {
        GunExtrasNbt.setOverrideBulletAmount(gunItem, value < 0 ? null : value);
        if (shooter != null) {
            GunExtrasNbt.refreshModifierCache(gunItem, shooter);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean hasUnderBarrel(ItemStack gunItem) {
        return GunUnderBarrelResolver.getValidUnderBarrel(gunItem) != null;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static String getUnderBarrelGunId(ItemStack gunItem) {
        UnderBarrel underBarrel = GunUnderBarrelResolver.getValidUnderBarrel(gunItem);
        return underBarrel == null || underBarrel.gunLocation() == null ? "" : underBarrel.gunLocation().toString();
    }
}
