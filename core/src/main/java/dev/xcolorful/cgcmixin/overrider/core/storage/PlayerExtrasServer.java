package dev.xcolorful.cgcmixin.overrider.core.storage;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.network.message.player.S2CMessageSyncPlayerStorage;
import dev.xcolorful.cgcmixin.overrider.core.util.SendUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;

/**
 * 服务端玩家扩展数据管理：保存在 DataStorage 的内置 CompoundTag 计分板中，
 * 修改后通过 CGC 网络通道下发 S2CSyncPlayerStorage。
 */
@NeedHumanReview
@PureAiGenerated
public final class PlayerExtrasServer {

    private static final String BUILTIN_PLAYER_EXTRA = "__BUILTIN_PLAYER_EXTRA__";

    private PlayerExtrasServer() {
    }

    @NeedHumanReview
    @PureAiGenerated
    private static CompoundTagScoreData getPlayerExtraScore() {
        return DataStorage.get().getOrCreateScore(DataType.COMPOUND_TAG, BUILTIN_PLAYER_EXTRA);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable CompoundTag getPlayerExtraData(LivingEntity player) {
        CompoundTagScoreData score = getPlayerExtraScore();
        if (!score.hasValue(player)) {
            return null;
        }
        return score.getValue(player);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static CompoundTag getOrCreatePlayerExtraData(LivingEntity player) {
        return getPlayerExtraScore().getOrCreateValue(player);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setPlayerExtraData(LivingEntity player, CompoundTag value) {
        getPlayerExtraScore().setValue(player, value);
        notify(player, value);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void notify(LivingEntity player, CompoundTag value) {
        if (player instanceof ServerPlayer serverPlayer) {
            SendUtils.sendMessageToPlayer(serverPlayer, new S2CMessageSyncPlayerStorage(value));
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void notify(LivingEntity player) {
        CompoundTag value = getPlayerExtraData(player);
        if (value != null) {
            notify(player, value);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void init() {
        PlayerExtras.setServerDelegate(PlayerExtrasServer::getPlayerExtraData);
    }
}
