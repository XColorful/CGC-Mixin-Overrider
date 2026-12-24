package dev.xcolorful.cgcmixin.overrider.core.compat.placeholderapi;

import dev.xcolorful.cgcmixin.overrider.CgcmOverrider;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.compat.bukkit.BukkitForge;
import dev.xcolorful.cgcmixin.overrider.core.compat.bukkit.BukkitHelper;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

/**
 * PlaceholderAPI 占位符解析桥接（对应上游 PlaceholderAPIForge），全程反射调用，不引入编译期依赖。
 * 插件不可用、玩家无法转换或反射失败时返回原始文本，保证调用方可直接降级。
 */
@NeedHumanReview
@PureAiGenerated
public final class PlaceholderAPIForge {

    private static final Object LOCK = new Object();
    private static volatile Method setPlaceholdersMethod;
    private static volatile boolean disabled;

    private PlaceholderAPIForge() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isUsable() {
        if (!PlaceholderAPIHelper.hasPlaceholderAPI() || disabled) return false;
        return resolve() != null;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Nullable
    public static String setPlaceholders(@Nullable Player player, @Nullable String message) {
        if (message == null || message.isEmpty()) return message;
        if (player == null || !PlaceholderAPIHelper.hasPlaceholderAPI() || disabled) return message;
        Method method = resolve();
        if (method == null) return message;
        Object bukkitPlayer = BukkitForge.forgeToBukkit(player);
        if (bukkitPlayer == null) return message;
        try {
            Object result = method.invoke(null, bukkitPlayer, message);
            return result instanceof String resolved ? resolved : message;
        } catch (LinkageError error) {
            disable("linkage error during placeholder resolution", error);
            return message;
        } catch (ReflectiveOperationException error) {
            if (error.getCause() instanceof LinkageError linkageError) {
                disable("linkage error during placeholder resolution", linkageError);
                return message;
            }
            logResolutionFailure(error);
            return message;
        } catch (RuntimeException error) {
            logResolutionFailure(error);
            return message;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @Nullable
    private static Method resolve() {
        Method current = setPlaceholdersMethod;
        if (current != null || disabled) return current;
        synchronized (LOCK) {
            if (setPlaceholdersMethod != null || disabled) return setPlaceholdersMethod;
            try {
                ClassLoader classLoader = locateClassLoader();
                Class<?> placeholderApi = Class.forName("me.clip.placeholderapi.PlaceholderAPI", true, classLoader);
                Class<?> playerClass = Class.forName("org.bukkit.entity.Player", false, classLoader);
                Method resolved = findSetPlaceholdersMethod(placeholderApi, playerClass);
                if (resolved == null) {
                    throw new NoSuchMethodException("PlaceholderAPI#setPlaceholders");
                }
                resolved.trySetAccessible();
                setPlaceholdersMethod = resolved;
            } catch (ClassNotFoundException | NoSuchMethodException error) {
                disable("API structure not supported", error);
            } catch (RuntimeException error) {
                disable("API structure not supported", error);
            } catch (LinkageError error) {
                disable("linkage error while loading API", error);
            }
            return setPlaceholdersMethod;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @Nullable
    private static Method findSetPlaceholdersMethod(Class<?> placeholderApi, Class<?> playerClass) {
        Method candidate = null;
        for (Method method : placeholderApi.getMethods()) {
            if (!Modifier.isStatic(method.getModifiers())) continue;
            if (!"setPlaceholders".equals(method.getName())) continue;
            Class<?>[] parameterTypes = method.getParameterTypes();
            if (parameterTypes.length != 2 || parameterTypes[1] != String.class) continue;
            if (!parameterTypes[0].isAssignableFrom(playerClass)) continue;
            if (parameterTypes[0] == playerClass) return method;
            if (candidate == null) candidate = method;
        }
        return candidate;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static ClassLoader locateClassLoader() {
        ClassLoader pluginLoader = BukkitHelper.getPluginClassLoader(PlaceholderAPIHelper.PLUGIN_NAME);
        if (pluginLoader != null) return pluginLoader;
        ClassLoader contextLoader = Thread.currentThread().getContextClassLoader();
        if (contextLoader != null) return contextLoader;
        return PlaceholderAPIForge.class.getClassLoader();
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void disable(String reason, Throwable error) {
        synchronized (LOCK) {
            if (disabled) return;
            disabled = true;
            CgcmOverrider.LOGGER.warn("[cgcmoverrider] PlaceholderAPI integration disabled: {}", reason, error);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void logResolutionFailure(Throwable error) {
        CgcmOverrider.LOGGER.warn("[cgcmoverrider] Failed to resolve PlaceholderAPI placeholders", error);
    }
}
