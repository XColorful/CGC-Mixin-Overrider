package dev.xcolorful.cgcmixin.overrider.core.hud;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtraAmmoResolver;
import dev.xcolorful.cgcmixin.overrider.core.script.GunScriptApiCommon;
import dev.xcolorful.cgcmixin.overrider.core.storage.PlayerExtrasServer;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.gun.IGunGetter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * F24 变量查询服务（对应上游 {@code C2SGetVariableImpl} 的服务端变量求值）。
 * <p>
 * 支持内置变量 {@code VarName/VarUUID/VarID/VarX/VarY/VarZ/VarYaw/VarPitch/VarHP/VarMaxHP/
 * VarGunID/VarGunAmmo/VarGunAmmoId/VarGunMagSize}，以及 F11/F30 的
 * {@code Var_}/{@code VarFloat_}/{@code VarString_} 与玩家扩展数据键。
 * 可通过 {@link #registerResolver(VariableResolver)} 注入 F13 表达式解析器；未知变量返回 {@code "未知"}。
 */
@NeedHumanReview
@PureAiGenerated
public final class VariableService {

    public static final String UNKNOWN = "未知";

    /**
     * 可插拔变量解析器（供 F13 表达式集成）。
     */
    @FunctionalInterface
    public interface VariableResolver {
        @NeedHumanReview
        @PureAiGenerated
        @Nullable String resolve(ServerPlayer player, String variable);
    }

    private static final CopyOnWriteArrayList<VariableResolver> RESOLVERS = new CopyOnWriteArrayList<>();

    private VariableService() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void registerResolver(VariableResolver resolver) {
        if (resolver != null) {
            RESOLVERS.addIfAbsent(resolver);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void unregisterResolver(VariableResolver resolver) {
        RESOLVERS.remove(resolver);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static String resolve(ServerPlayer player, String variable) {
        if (player == null || variable == null || variable.isEmpty()) {
            return UNKNOWN;
        }
        if (!isValidVariableName(variable)) {
            return UNKNOWN;
        }
        for (VariableResolver resolver : RESOLVERS) {
            try {
                String result = resolver.resolve(player, variable);
                if (result != null) {
                    return result;
                }
            } catch (RuntimeException ignored) {
            }
        }
        if (variable.startsWith("Var_") || variable.startsWith("VarFloat_") || variable.startsWith("VarString_")) {
            String stored = GunScriptApiCommon.getPlayerScoreString(player, variable);
            return stored == null || stored.isEmpty() ? UNKNOWN : stored;
        }
        CompoundTag extras = PlayerExtrasServer.getPlayerExtraData(player);
        if (extras != null && extras.contains(variable)) {
            String value = extras.getString(variable);
            if (!value.isEmpty()) {
                return value;
            }
        }
        return resolveBuiltin(player, variable);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static String resolveBuiltin(ServerPlayer player, String variable) {
        return switch (variable) {
            case "VarName" -> player.getGameProfile().getName();
            case "VarUUID" -> player.getUUID().toString();
            case "VarID" -> String.valueOf(player.getId());
            case "VarX" -> formatCoordinate(player.getX());
            case "VarY" -> formatCoordinate(player.getY());
            case "VarZ" -> formatCoordinate(player.getZ());
            case "VarYaw" -> formatCoordinate(player.getYRot());
            case "VarPitch" -> formatCoordinate(player.getXRot());
            case "VarHP" -> formatCoordinate(player.getHealth());
            case "VarMaxHP" -> formatCoordinate(player.getMaxHealth());
            case "VarGunID" -> resolveGunId(player);
            case "VarGunAmmo" -> resolveGunAmmo(player);
            case "VarGunAmmoId" -> resolveGunAmmoId(player);
            case "VarGunMagSize" -> resolveGunMagSize(player);
            default -> UNKNOWN;
        };
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean isValidVariableName(String variable) {
        for (int i = 0; i < variable.length(); i++) {
            char c = variable.charAt(i);
            if (!Character.isLetterOrDigit(c) && c != '_') {
                return false;
            }
        }
        return true;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static String formatCoordinate(double value) {
        return String.format(Locale.ROOT, "%.2f", value);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static String resolveGunId(ServerPlayer player) {
        @Nullable IGun iGun = IGunGetter.fromItemStack(player.getMainHandItem());
        if (iGun == null) {
            return UNKNOWN;
        }
        var location = iGun.getGunLocation(player.getMainHandItem());
        return location == null ? UNKNOWN : location.toString();
    }

    @NeedHumanReview
    @PureAiGenerated
    private static String resolveGunAmmo(ServerPlayer player) {
        ItemStack stack = player.getMainHandItem();
        @Nullable IGun iGun = IGunGetter.fromItemStack(stack);
        return iGun == null ? UNKNOWN : String.valueOf(iGun.getMagAmmoCount(stack));
    }

    @NeedHumanReview
    @PureAiGenerated
    private static String resolveGunAmmoId(ServerPlayer player) {
        ItemStack stack = player.getMainHandItem();
        var ammoLocation = GunExtraAmmoResolver.getCurrentAmmoLocation(stack);
        return ammoLocation == null ? UNKNOWN : ammoLocation.toString();
    }

    @NeedHumanReview
    @PureAiGenerated
    private static String resolveGunMagSize(ServerPlayer player) {
        ItemStack stack = player.getMainHandItem();
        @Nullable IGun iGun = IGunGetter.fromItemStack(stack);
        return iGun == null ? UNKNOWN : String.valueOf(iGun.getMagAmmoLimit(stack));
    }
}
