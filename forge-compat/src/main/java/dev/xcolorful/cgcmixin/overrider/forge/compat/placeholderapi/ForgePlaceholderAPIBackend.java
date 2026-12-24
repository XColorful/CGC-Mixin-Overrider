package dev.xcolorful.cgcmixin.overrider.forge.compat.placeholderapi;

import dev.xcolorful.cgcmixin.overrider.CgcmOverrider;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.compat.bukkit.BukkitForge;
import dev.xcolorful.cgcmixin.overrider.core.compat.bukkit.BukkitHelper;
import dev.xcolorful.cgcmixin.overrider.core.compat.placeholderapi.IPlaceholderAPIBackend;
import dev.xcolorful.cgcmixin.overrider.core.compat.placeholderapi.PlaceholderAPIHelper;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

/**
 * 平台侧 PlaceholderAPI 占位符解析反射实现（对应上游 PlaceholderAPIForge），不引入编译期依赖。
 */
@NeedHumanReview
@PureAiGenerated
public final class ForgePlaceholderAPIBackend implements IPlaceholderAPIBackend {

    private static final Object LOCK = new Object();
    private static volatile Method setPlaceholdersMethod;
    private static volatile boolean disabled;

    @Override
    public boolean isUsable() {
        if (!PlaceholderAPIHelper.hasPlaceholderAPI() || disabled) return false;
        return resolve() != null;
    }

    @Override
    @Nullable
    public String setPlaceholders(@Nullable Player player, @Nullable String message) {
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

    private static ClassLoader locateClassLoader() {
        ClassLoader pluginLoader = BukkitHelper.getPluginClassLoader(PlaceholderAPIHelper.PLUGIN_NAME);
        if (pluginLoader != null) return pluginLoader;
        ClassLoader contextLoader = Thread.currentThread().getContextClassLoader();
        if (contextLoader != null) return contextLoader;
        return ForgePlaceholderAPIBackend.class.getClassLoader();
    }

    private static void disable(String reason, Throwable error) {
        synchronized (LOCK) {
            if (disabled) return;
            disabled = true;
            CgcmOverrider.LOGGER.warn("[cgcmoverrider] PlaceholderAPI integration disabled: {}", reason, error);
        }
    }

    private static void logResolutionFailure(Throwable error) {
        CgcmOverrider.LOGGER.warn("[cgcmoverrider] Failed to resolve PlaceholderAPI placeholders", error);
    }
}
