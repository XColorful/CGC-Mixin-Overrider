package dev.xcolorful.cgcmixin.overrider.client.storage;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.storage.PlayerExtras;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;

/**
 * 客户端玩家扩展数据缓存：由 S2CSyncPlayerStorage 更新，退出世界/断开连接时重置。
 */
@NeedHumanReview
@PureAiGenerated
public final class PlayerExtrasClient {

    private static CompoundTag data = new CompoundTag();

    private PlayerExtrasClient() {
    }

    public static void init() {
        PlayerExtras.setClientDelegate(PlayerExtrasClient::getPlayerExtraData);
    }

    public static void reset() {
        data = new CompoundTag();
    }

    public static void setData(@Nullable CompoundTag data) {
        PlayerExtrasClient.data = data == null ? new CompoundTag() : data;
    }

    public static CompoundTag getData() {
        return data;
    }

    public static @Nullable CompoundTag getPlayerExtraData(LivingEntity player) {
        return player == Minecraft.getInstance().player ? data : null;
    }
}
