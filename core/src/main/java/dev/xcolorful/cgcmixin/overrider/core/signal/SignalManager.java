package dev.xcolorful.cgcmixin.overrider.core.signal;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.skill.SkillManager;
import dev.xcolorful.cgcmixin.overrider.core.skill.TriggerType;
import dev.xcolorful.cgcmixin.overrider.core.skill.context.SkillContext;
import dev.xcolorful.customgun.CustomGun;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 全局信号状态管理（对应上游 SignalManager）。
 * <p>
 * 维护信号过期时间与查询；{@link #dispatchSignal(String, int)} 会按玩家背包槽位触发
 * F12 {@code ON_SIGNAL} 技能（对应上游 SignalManager 行为）。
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
        MinecraftServer server = CustomGun.getMinecraftServer();
        if (server != null) {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                int containerSize = player.getInventory().getContainerSize();
                for (int index = 0; index < containerSize; index++) {
                    SkillManager.trigger(TriggerType.ON_SIGNAL,
                            new SkillContext(player).setSignal(signal), index);
                }
            }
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
