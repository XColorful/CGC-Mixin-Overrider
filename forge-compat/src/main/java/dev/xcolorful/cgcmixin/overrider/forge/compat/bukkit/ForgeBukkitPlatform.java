package dev.xcolorful.cgcmixin.overrider.forge.compat.bukkit;

import dev.xcolorful.cgcmixin.overrider.CgcmOverrider;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.compat.bukkit.IBukkitPlatform;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Method;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Forge 侧 Bukkit / Spigot 混合端探测实现（对应上游 BukkitHelper 探测部分）。
 * 全部通过反射访问 org.bukkit.Bukkit 与 PluginManager，不引入 Bukkit 编译期依赖。
 * 纯 Forge 环境下探测失败只记录调试日志，后续调用返回不可用。
 */
@NeedHumanReview
@PureAiGenerated
public final class ForgeBukkitPlatform implements IBukkitPlatform {

    private static final Object LOCK = new Object();
    private static final AtomicBoolean WARNED = new AtomicBoolean();
    private static volatile boolean resolved;
    private static volatile Api api;

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public boolean isBukkitAvailable() {
        return resolveApi() != null;
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public boolean isPluginEnabled(String pluginName) {
        if (pluginName == null || pluginName.isEmpty()) return false;
        Api current = resolveApi();
        if (current == null) return false;
        try {
            Object pluginManager = current.getPluginManagerMethod.invoke(null);
            if (pluginManager == null) return false;
            Object result = current.isPluginEnabledMethod.invoke(pluginManager, pluginName);
            return Boolean.TRUE.equals(result);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError error) {
            warnOnce("plugin enabled probe", error);
            return false;
        }
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    @Nullable
    public ClassLoader getPluginClassLoader(String pluginName) {
        if (pluginName == null || pluginName.isEmpty()) return null;
        Api current = resolveApi();
        if (current == null) return null;
        try {
            Object pluginManager = current.getPluginManagerMethod.invoke(null);
            if (pluginManager == null) return null;
            Object plugin = current.getPluginMethod.invoke(pluginManager, pluginName);
            if (plugin == null) return null;
            return plugin.getClass().getClassLoader();
        } catch (ReflectiveOperationException | RuntimeException | LinkageError error) {
            warnOnce("plugin classloader probe", error);
            return null;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @Nullable
    private static Api resolveApi() {
        if (resolved) return api;
        synchronized (LOCK) {
            if (resolved) return api;
            try {
                Class<?> bukkitClass = loadBukkitClass("org.bukkit.Bukkit");
                Class<?> pluginManagerClass = loadBukkitClass("org.bukkit.plugin.PluginManager");
                Method getPluginManager = bukkitClass.getMethod("getPluginManager");
                Method isPluginEnabled = pluginManagerClass.getMethod("isPluginEnabled", String.class);
                Method getPlugin = pluginManagerClass.getMethod("getPlugin", String.class);
                api = new Api(getPluginManager, isPluginEnabled, getPlugin);
            } catch (ClassNotFoundException | NoSuchMethodException error) {
                CgcmOverrider.LOGGER.debug("Bukkit API is unavailable", error);
            } catch (LinkageError | RuntimeException error) {
                CgcmOverrider.LOGGER.debug("Bukkit API probe failed; integration disabled", error);
            }
            resolved = true;
            return api;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static Class<?> loadBukkitClass(String name) throws ClassNotFoundException {
        ClassLoader ownLoader = ForgeBukkitPlatform.class.getClassLoader();
        if (ownLoader != null) {
            try {
                return Class.forName(name, false, ownLoader);
            } catch (ClassNotFoundException ignored) {
            }
        }
        ClassLoader contextLoader = Thread.currentThread().getContextClassLoader();
        if (contextLoader != null && contextLoader != ownLoader) {
            try {
                return Class.forName(name, false, contextLoader);
            } catch (ClassNotFoundException ignored) {
            }
        }
        return Class.forName(name);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void warnOnce(String operation, Throwable error) {
        if (WARNED.compareAndSet(false, true)) {
            CgcmOverrider.LOGGER.warn("[cgcmoverrider] Bukkit {} failed; plugin integration falls back to disabled", operation, error);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static final class Api {
        private final Method getPluginManagerMethod;
        private final Method isPluginEnabledMethod;
        private final Method getPluginMethod;

        private Api(Method getPluginManagerMethod, Method isPluginEnabledMethod, Method getPluginMethod) {
            this.getPluginManagerMethod = getPluginManagerMethod;
            this.isPluginEnabledMethod = isPluginEnabledMethod;
            this.getPluginMethod = getPluginMethod;
        }
    }
}
