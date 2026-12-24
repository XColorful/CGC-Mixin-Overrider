package dev.xcolorful.cgcmixin.overrider.core.sound;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.network.message.sound.S2CMessageDynamicSound;
import dev.xcolorful.cgcmixin.overrider.core.util.SendUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * F25 服务端动态音效下发入口（对应上游技能动作 {@code Sound} 的 S2CSound 发送部分）。
 * <p>
 * 供 F12/F14 技能动作与调试指令调用；客户端按 {@code group} 播放/停止，
 * 声音文件由客户端从 CGC 声音资源目录解析，缺失时客户端跳过并仅记录一次警告。
 */
@NeedHumanReview
@PureAiGenerated
public final class DynamicSoundService {

    private static final String DEFAULT_GROUP = "default";

    private DynamicSoundService() {
    }

    /**
     * 向单个玩家下发动态音效播放消息。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void play(ServerPlayer player, String group, String soundName, SoundSource source,
                            int distance, float volume, float pitch, boolean mono,
                            Vec3 sourcePos, @Nullable Entity sourceEntity) {
        if (player == null || soundName == null || soundName.isEmpty()) {
            return;
        }
        var parsed = ResourceLocation.tryParse(soundName);
        if (parsed == null) {
            return;
        }
        SoundSource safeSource = source == null ? SoundSource.PLAYERS : source;
        int safeDistance = Math.max(0, distance);
        float safeVolume = Float.isFinite(volume) ? Math.max(0.0f, volume) : 1.0f;
        float safePitch = Float.isFinite(pitch) && pitch > 0.0f ? pitch : 1.0f;
        Vec3 pos = sourcePos == null ? sourceEntity != null ? sourceEntity.position() : Vec3.ZERO : sourcePos;
        int entityId = sourceEntity != null ? sourceEntity.getId() : -1;
        SendUtils.sendMessageToPlayer(player, S2CMessageDynamicSound.play(
                normalizeGroup(group), parsed.toString(), safeSource.ordinal(), safeDistance,
                safeVolume, safePitch, mono, pos.x, pos.y, pos.z, entityId));
    }

    /**
     * 以实体为声源（跟随实体位置并随实体移动）下发动态音效。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void playAttached(ServerPlayer player, String group, String soundName,
                                    Entity sourceEntity, int distance, float volume, float pitch,
                                    boolean mono) {
        if (sourceEntity == null) {
            return;
        }
        play(player, group, soundName, SoundSource.PLAYERS, distance, volume, pitch, mono,
                sourceEntity.position(), sourceEntity);
    }

    /**
     * 向单个玩家下发停止指定分组动态音效消息。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void stop(ServerPlayer player, String group) {
        if (player == null) {
            return;
        }
        SendUtils.sendMessageToPlayer(player, S2CMessageDynamicSound.stop(normalizeGroup(group)));
    }

    @NeedHumanReview
    @PureAiGenerated
    private static String normalizeGroup(String group) {
        return group == null || group.isBlank() ? DEFAULT_GROUP : group;
    }
}
