package dev.xcolorful.cgcmixin.overrider.core.network.message.hud;

import dev.xcolorful.cgcmixin.overrider.client.network.message.hud._S2CMessageFlash;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.network.MessageDirection;
import dev.xcolorful.customgun.core.api.network.message.IMessage;
import net.minecraft.network.FriendlyByteBuf;

import java.util.function.Consumer;

/**
 * 服务端触发客户端闪光/眩目覆盖层（对应上游 {@code S2CFlash}，网络 ID 1020）。
 */
@NeedHumanReview
@PureAiGenerated
public record S2CMessageFlash(long durationMillis, long fadeInMillis, long fadeOutMillis, int strength)
        implements IMessage<S2CMessageFlash> {

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void encode(FriendlyByteBuf buffer) {
        buffer.writeLong(this.durationMillis);
        buffer.writeLong(this.fadeInMillis);
        buffer.writeLong(this.fadeOutMillis);
        buffer.writeInt(this.strength);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static S2CMessageFlash decode(FriendlyByteBuf buffer) {
        return new S2CMessageFlash(buffer.readLong(), buffer.readLong(), buffer.readLong(), buffer.readInt());
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void handle(Consumer<Runnable> handler, NetworkContext context) {
        if (context.direction() == MessageDirection.SERVER_TO_CLIENT) {
            S2CMessageFlash message = this;
            handler.accept(() -> _S2CMessageFlash.apply(message));
        }
    }
}
