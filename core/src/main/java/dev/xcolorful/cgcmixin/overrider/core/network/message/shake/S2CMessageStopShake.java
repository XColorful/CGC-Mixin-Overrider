package dev.xcolorful.cgcmixin.overrider.core.network.message.shake;

import dev.xcolorful.cgcmixin.overrider.client.network.message.shake._S2CMessageStopShake;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.network.MessageDirection;
import dev.xcolorful.customgun.core.api.network.message.IMessage;
import net.minecraft.network.FriendlyByteBuf;

import java.util.function.Consumer;

/**
 * 服务端通知客户端清除服务端触发的抖动（对应上游 {@code S2CAction.Action.StopShake}）。
 */
@NeedHumanReview
@PureAiGenerated
public record S2CMessageStopShake() implements IMessage<S2CMessageStopShake> {

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void encode(FriendlyByteBuf buffer) {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static S2CMessageStopShake decode(FriendlyByteBuf buffer) {
        return new S2CMessageStopShake();
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void handle(Consumer<Runnable> handler, NetworkContext context) {
        if (context.direction() == MessageDirection.SERVER_TO_CLIENT) {
            handler.accept(_S2CMessageStopShake::apply);
        }
    }
}
