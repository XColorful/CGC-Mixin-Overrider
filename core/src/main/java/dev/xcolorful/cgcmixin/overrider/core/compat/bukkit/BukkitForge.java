package dev.xcolorful.cgcmixin.overrider.core.compat.bukkit;

import dev.xcolorful.cgcmixin.overrider.CgcmOverrider;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Method;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Bukkit 与 Forge 实体桥接（对应上游 BukkitForge），全部通过反射调用 CraftBukkit 注入的方法。
 * 未处于 Bukkit 混合端或反射失败时返回 null / false，并在首次失败时记录告警。
 */
@NeedHumanReview
@PureAiGenerated
public final class BukkitForge {

    private static final ConcurrentHashMap<Class<?>, Optional<Method>> GET_HANDLE_CACHE = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Class<?>, Optional<Method>> GET_BUKKIT_ENTITY_CACHE = new ConcurrentHashMap<>();
    private static final Set<String> WARNED = ConcurrentHashMap.newKeySet();

    private BukkitForge() {
    }

    @NeedHumanReview
    @PureAiGenerated
    @Nullable
    public static Entity bukkitToForge(@Nullable Object bukkitEntity) {
        if (bukkitEntity == null || !BukkitHelper.hasBukkit()) return null;
        Method getHandle = cachedNoArgMethod(GET_HANDLE_CACHE, bukkitEntity.getClass(), "getHandle");
        if (getHandle == null) return null;
        try {
            Object handle = getHandle.invoke(bukkitEntity);
            return handle instanceof Entity entity ? entity : null;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError error) {
            warnOnce("bukkitToForge", error);
            return null;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @Nullable
    public static Object forgeToBukkit(@Nullable Entity forgeEntity) {
        if (forgeEntity == null || !BukkitHelper.hasBukkit()) return null;
        Method getBukkitEntity = cachedNoArgMethod(GET_BUKKIT_ENTITY_CACHE, forgeEntity.getClass(), "getBukkitEntity");
        if (getBukkitEntity == null) return null;
        try {
            return getBukkitEntity.invoke(forgeEntity);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError error) {
            warnOnce("forgeToBukkit", error);
            return null;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean hasPermission(@Nullable Player player, @Nullable String permission) {
        if (player == null || permission == null || !BukkitHelper.hasBukkit()) return false;
        Object bukkitPlayer = forgeToBukkit(player);
        if (bukkitPlayer == null) return false;
        try {
            Method hasPermission = bukkitPlayer.getClass().getMethod("hasPermission", String.class);
            hasPermission.trySetAccessible();
            Object result = hasPermission.invoke(bukkitPlayer, permission);
            return Boolean.TRUE.equals(result);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError error) {
            warnOnce("hasPermission", error);
            return false;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @Nullable
    private static Method cachedNoArgMethod(ConcurrentHashMap<Class<?>, Optional<Method>> cache,
                                             Class<?> type, String name) {
        return cache.computeIfAbsent(type, key -> Optional.ofNullable(findNoArgMethod(key, name))).orElse(null);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Nullable
    private static Method findNoArgMethod(Class<?> type, String name) {
        try {
            Method method = type.getMethod(name);
            method.trySetAccessible();
            return method;
        } catch (NoSuchMethodException ignored) {
        }
        Class<?> current = type;
        while (current != null) {
            try {
                Method method = current.getDeclaredMethod(name);
                method.trySetAccessible();
                return method;
            } catch (NoSuchMethodException ignored) {
                current = current.getSuperclass();
            }
        }
        return null;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void warnOnce(String operation, Throwable error) {
        if (WARNED.add(operation)) {
            CgcmOverrider.LOGGER.warn("[cgcmoverrider] Bukkit bridge operation '{}' failed; falling back to unavailable", operation, error);
        }
    }
}
