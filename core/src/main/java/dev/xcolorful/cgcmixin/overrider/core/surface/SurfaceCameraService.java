package dev.xcolorful.cgcmixin.overrider.core.surface;

import dev.xcolorful.cgcmixin.overrider.CgcmOverrider;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.config.ServerConfig;
import dev.xcolorful.cgcmixin.overrider.core.network.message.camera.S2CMessageSurfaceCamera;
import dev.xcolorful.cgcmixin.overrider.core.util.SendUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * F21 服务端屏幕相机覆盖状态管理：按玩家保存已下发覆盖，校验开关与 identifier，
 * 用于指令/技能动作下发与登录、重生、切换维度后重同步。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F21 屏幕画面系统：服务端屏幕相机覆盖校验、保存、下发与清理"})
public final class SurfaceCameraService {

    private static final Map<UUID, Map<String, SurfaceCameraUpdate>> PLAYER_OVERRIDES = new ConcurrentHashMap<>();

    private SurfaceCameraService() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isEnabled() {
        return ServerConfig.getEnableSurfaceSystem();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean validateIdentifier(@Nullable String identifier) {
        if (!S2CMessageSurfaceCamera.isValidIdentifier(identifier) || identifier == null) {
            return false;
        }
        var parsed = ResourceLocation.tryParse(identifier);
        return parsed != null && parsed.toString().equals(identifier);
    }

    /**
     * 合并并发送一条相机更新；返回是否已接受并发送。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static boolean apply(ServerPlayer player, @Nullable String identifier, SurfaceCameraUpdate update) {
        if (!isEnabled() || !validateIdentifier(identifier) || identifier == null || update == null) {
            CgcmOverrider.LOGGER.warn("[cgcmoverrider-debug] surface op=apply_rejected player={} id={} enabled={}",
                    player.getGameProfile().getName(), identifier, isEnabled());
            return false;
        }
        Map<String, SurfaceCameraUpdate> playerMap = PLAYER_OVERRIDES.computeIfAbsent(
                player.getUUID(), ignored -> new LinkedHashMap<>());
        SurfaceCameraUpdate merged = update.merge(playerMap.get(identifier));
        playerMap.put(identifier, merged);
        SendUtils.sendMessageToPlayer(player, new S2CMessageSurfaceCamera(identifier, false, update));
        CgcmOverrider.LOGGER.info("[cgcmoverrider-debug] surface op=apply player={} id={} space={} durationMillis={} vision={} bone={}",
                player.getGameProfile().getName(), identifier, merged.space(), merged.durationMillis(),
                merged.vision(), merged.bone());
        return true;
    }

    /**
     * 移除指定 feed 覆盖；identifier 为 null 时清除该玩家全部覆盖。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void remove(ServerPlayer player, @Nullable String identifier) {
        Map<String, SurfaceCameraUpdate> playerMap = PLAYER_OVERRIDES.get(player.getUUID());
        if (identifier == null) {
            if (playerMap != null) {
                playerMap.clear();
            }
            SendUtils.sendMessageToPlayer(player, new S2CMessageSurfaceCamera(null, true, null));
            CgcmOverrider.LOGGER.info("[cgcmoverrider-debug] surface op=clear player={}",
                    player.getGameProfile().getName());
            return;
        }
        if (!validateIdentifier(identifier)) {
            CgcmOverrider.LOGGER.warn("[cgcmoverrider-debug] surface op=remove_rejected player={} id={}",
                    player.getGameProfile().getName(), identifier);
            return;
        }
        if (playerMap != null) {
            playerMap.remove(identifier);
        }
        SendUtils.sendMessageToPlayer(player, new S2CMessageSurfaceCamera(identifier, true, null));
        CgcmOverrider.LOGGER.info("[cgcmoverrider-debug] surface op=remove player={} id={}",
                player.getGameProfile().getName(), identifier);
    }

    /**
     * 登录、重生、切换维度后重发该玩家的全部覆盖。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void syncPlayer(ServerPlayer player) {
        Map<String, SurfaceCameraUpdate> playerMap = PLAYER_OVERRIDES.get(player.getUUID());
        if (playerMap == null || playerMap.isEmpty()) {
            return;
        }
        if (!isEnabled()) {
            return;
        }
        for (Map.Entry<String, SurfaceCameraUpdate> entry : new LinkedHashMap<>(playerMap).entrySet()) {
            SendUtils.sendMessageToPlayer(player, new S2CMessageSurfaceCamera(entry.getKey(), false, entry.getValue()));
        }
        CgcmOverrider.LOGGER.info("[cgcmoverrider-debug] surface op=sync player={} count={}",
                player.getGameProfile().getName(), playerMap.size());
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void discardPlayer(ServerPlayer player) {
        PLAYER_OVERRIDES.remove(player.getUUID());
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void clearAll() {
        PLAYER_OVERRIDES.clear();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static Map<String, SurfaceCameraUpdate> snapshot(ServerPlayer player) {
        Map<String, SurfaceCameraUpdate> playerMap = PLAYER_OVERRIDES.get(player.getUUID());
        return playerMap == null ? Collections.emptyMap() : Collections.unmodifiableMap(new LinkedHashMap<>(playerMap));
    }
}
