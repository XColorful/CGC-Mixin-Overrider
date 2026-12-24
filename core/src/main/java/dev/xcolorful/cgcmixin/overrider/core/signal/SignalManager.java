package dev.xcolorful.cgcmixin.overrider.core.signal;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.CustomGun;
import net.minecraft.server.MinecraftServer;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 全局信号状态管理（对应上游 SignalManager）。
 * <p>
 * 当前仅维护信号过期时间与查询；触发技能（F12 的 ON_SIGNAL 等）尚未实现，
 * 后续由技能系统调用 {@link #dispatchSignal(String, int)} 与 {@link #isSignalActive(String)}。
 */
@NeedHumanReview
@PureAiGenerated
public final class SignalManager {

    private static final Map<String, Integer> SIGNAL_MAP = new LinkedHashMap<>();

    private SignalManager() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void dispatchSignal(String signal, int duration) {
        if (duration >= 0) {
            MinecraftServer server = CustomGun.getMinecraftServer();
            if (server == null) {
                return;
            }
            SIGNAL_MAP.put(signal, server.getTickCount() + duration);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isSignalActive(String signal) {
        Integer expireTick = SIGNAL_MAP.get(signal);
        if (expireTick == null) {
            return false;
        }
        MinecraftServer server = CustomGun.getMinecraftServer();
        if (server == null) {
            return false;
        }
        return server.getTickCount() <= expireTick;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static int getSignalLife(String signal) {
        Integer expireTick = SIGNAL_MAP.get(signal);
        if (expireTick == null) {
            return -1;
        }
        MinecraftServer server = CustomGun.getMinecraftServer();
        if (server == null) {
            return -1;
        }
        return expireTick - server.getTickCount();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Map<String, Integer> snapshotSignalLife() {
        Map<String, Integer> snapshot = new LinkedHashMap<>();
        MinecraftServer server = CustomGun.getMinecraftServer();
        if (server == null) {
            return snapshot;
        }
        int currentTick = server.getTickCount();
        SIGNAL_MAP.forEach((name, expireTick) -> {
            int remaining = expireTick - currentTick;
            if (remaining >= 0) {
                snapshot.put(name, remaining);
            }
        });
        return snapshot;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void onServerTick() {
        MinecraftServer server = CustomGun.getMinecraftServer();
        if (server == null) {
            return;
        }
        int currentTick = server.getTickCount();
        SIGNAL_MAP.entrySet().removeIf(entry -> entry.getValue() <= currentTick);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void clear() {
        SIGNAL_MAP.clear();
    }
}
