package dev.xcolorful.cgcmixin.overrider.core.hud;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.network.message.hud.S2CMessageAddHUD;
import dev.xcolorful.cgcmixin.overrider.core.network.message.hud.S2CMessageFlash;
import dev.xcolorful.cgcmixin.overrider.core.network.message.hud.S2CMessageFrostbite;
import dev.xcolorful.cgcmixin.overrider.core.network.message.hud.S2CMessageRemoveHUD;
import dev.xcolorful.cgcmixin.overrider.core.network.message.hud.S2CMessageTVOverlay;
import dev.xcolorful.cgcmixin.overrider.core.util.SendUtils;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * F24 服务端自定义 HUD 与状态覆盖层下发管理（对应上游 {@code SetHUD} /
 * {@code FlashEmitter} / {@code Frostbite} / 导弹 TV 覆盖层）。
 * <p>
 * 每个玩家维护按插入顺序排列的 HUD 元素；登录/重生/切维度时由同步流程重发。
 * 所有消息复用 CGC {@link SendUtils} 与 {@link dev.xcolorful.cgcmixin.overrider.core.network.message} 消息。
 */
@NeedHumanReview
@PureAiGenerated
public final class HudManager {

    private static final Map<UUID, Map<String, HudElement>> ELEMENTS = new ConcurrentHashMap<>();

    private HudManager() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void add(ServerPlayer player, HudElement element) {
        if (player == null || element == null) {
            return;
        }
        ELEMENTS.computeIfAbsent(player.getUUID(), ignored -> Collections.synchronizedMap(new LinkedHashMap<>()))
                .put(element.identifier(), element);
        SendUtils.sendMessageToPlayer(player, new S2CMessageAddHUD(element));
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void remove(ServerPlayer player, @Nullable String identifier) {
        if (player == null) {
            return;
        }
        Map<String, HudElement> elements = ELEMENTS.get(player.getUUID());
        if (identifier == null) {
            if (elements != null) {
                elements.clear();
            }
        } else if (elements != null) {
            elements.remove(identifier);
        }
        SendUtils.sendMessageToPlayer(player, new S2CMessageRemoveHUD(identifier));
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void clearPlayer(ServerPlayer player) {
        if (player == null) {
            return;
        }
        ELEMENTS.remove(player.getUUID());
        SendUtils.sendMessageToPlayer(player, new S2CMessageRemoveHUD(null));
    }

    /**
     * 玩家登出时清理服务端记录，不发送消息。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void discardPlayer(ServerPlayer player) {
        if (player != null) {
            ELEMENTS.remove(player.getUUID());
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void syncPlayer(ServerPlayer player) {
        if (player == null) {
            return;
        }
        Map<String, HudElement> elements = ELEMENTS.get(player.getUUID());
        if (elements == null) {
            return;
        }
        Map<String, HudElement> copy;
        synchronized (elements) {
            copy = new LinkedHashMap<>(elements);
        }
        for (HudElement element : copy.values()) {
            SendUtils.sendMessageToPlayer(player, new S2CMessageAddHUD(element));
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Map<String, HudElement> getElements(UUID playerId) {
        Map<String, HudElement> elements = ELEMENTS.get(playerId);
        if (elements == null) {
            return Collections.emptyMap();
        }
        synchronized (elements) {
            return Collections.unmodifiableMap(new LinkedHashMap<>(elements));
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void clear() {
        ELEMENTS.clear();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void sendFlash(ServerPlayer player, long durationMillis, long fadeInMillis,
                                 long fadeOutMillis, int strength) {
        if (player == null) {
            return;
        }
        SendUtils.sendMessageToPlayer(player,
                new S2CMessageFlash(durationMillis, fadeInMillis, fadeOutMillis, strength));
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void sendFrostbite(ServerPlayer player, int ticks) {
        if (player == null) {
            return;
        }
        SendUtils.sendMessageToPlayer(player, new S2CMessageFrostbite(Math.max(0, ticks)));
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void sendTvOverlay(ServerPlayer player, boolean active, float yaw, float speed,
                                     float maxSpeed, float relativeHeight, @Nullable String texture) {
        if (player == null) {
            return;
        }
        SendUtils.sendMessageToPlayer(player,
                new S2CMessageTVOverlay(active, yaw, speed, maxSpeed, relativeHeight, texture));
    }
}
