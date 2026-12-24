package dev.xcolorful.cgcmixin.overrider.core.network.message.hud;

import dev.xcolorful.cgcmixin.overrider.client.network.message.hud._S2CMessageFrostbite;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.network.MessageDirection;
import dev.xcolorful.customgun.core.api.network.message.IMessage;
import net.minecraft.network.FriendlyByteBuf;

import java.util.function.Consumer;

/**
 * 服务端触发客户端冻伤覆盖层（网络 ID 1021）。
 * 对应的移动/跳跃/转向锁定由 F24 范围外动作锁系统（F08）处理。
 */
@NeedHumanReview
@PureAiGenerated
public record S2CMessageFrostbite(int ticks) implements IMessage<S2CMessageFrostbite> {

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void encode(FriendlyByteBuf buffer) {
        buffer.writeVarInt(Math.max(0, this.ticks));
    }

    @NeedHumanReview
    @PureAiGenerated
    public static S2CMessageFrostbite decode(FriendlyByteBuf buffer) {
        return new S2CMessageFrostbite(Math.max(0, buffer.readVarInt()));
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void handle(Consumer<Runnable> handler, NetworkContext context) {
        if (context.direction() == MessageDirection.SERVER_TO_CLIENT) {
            S2CMessageFrostbite message = this;
            handler.accept(() -> _S2CMessageFrostbite.apply(message));
        }
    }
}
