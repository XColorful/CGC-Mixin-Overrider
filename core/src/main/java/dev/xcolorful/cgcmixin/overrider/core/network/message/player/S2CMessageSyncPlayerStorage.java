package dev.xcolorful.cgcmixin.overrider.core.network.message.player;

import dev.xcolorful.cgcmixin.overrider.client.network.message.player._S2CMessageSyncPlayerStorage;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.network.MessageDirection;
import dev.xcolorful.customgun.core.api.network.message.IMessage;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;

import java.util.function.Consumer;

/**
 * 服务端下发玩家扩展数据（对应上游 S2CSyncPlayerStorage）。
 */
@NeedHumanReview
@PureAiGenerated
public record S2CMessageSyncPlayerStorage(CompoundTag data) implements IMessage<S2CMessageSyncPlayerStorage> {

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void encode(FriendlyByteBuf buffer) {
        buffer.writeNbt(this.data == null ? new CompoundTag() : this.data);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static S2CMessageSyncPlayerStorage decode(FriendlyByteBuf buffer) {
        CompoundTag tag = buffer.readNbt();
        return new S2CMessageSyncPlayerStorage(tag == null ? new CompoundTag() : tag);
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void handle(Consumer<Runnable> handler, NetworkContext context) {
        if (context.direction() == MessageDirection.SERVER_TO_CLIENT) {
            S2CMessageSyncPlayerStorage message = this;
            handler.accept(() -> _S2CMessageSyncPlayerStorage.apply(message));
        }
    }
}
