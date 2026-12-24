package dev.xcolorful.cgcmixin.overrider.core.storage;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;

import java.util.function.Function;

/**
 * 玩家扩展数据双端读取入口：服务端读取 DataStorage，客户端读取 S2CSyncPlayerStorage 缓存。
 */
@NeedHumanReview
@PureAiGenerated
public final class PlayerExtras {

    private static Function<LivingEntity, CompoundTag> serverGetPlayerExtraDataDelegate;
    private static Function<LivingEntity, CompoundTag> clientGetPlayerExtraDataDelegate;

    private PlayerExtras() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setServerDelegate(Function<LivingEntity, CompoundTag> delegate) {
        serverGetPlayerExtraDataDelegate = delegate;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setClientDelegate(Function<LivingEntity, CompoundTag> delegate) {
        clientGetPlayerExtraDataDelegate = delegate;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable CompoundTag getPlayerExtraData(LivingEntity player) {
        if (!player.level().isClientSide) {
            return serverGetPlayerExtraDataDelegate == null ? null : serverGetPlayerExtraDataDelegate.apply(player);
        }
        return clientGetPlayerExtraDataDelegate == null ? null : clientGetPlayerExtraDataDelegate.apply(player);
    }
}
