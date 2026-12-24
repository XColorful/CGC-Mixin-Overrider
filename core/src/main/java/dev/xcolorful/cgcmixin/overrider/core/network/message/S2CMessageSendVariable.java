package dev.xcolorful.cgcmixin.overrider.core.network.message;

import dev.xcolorful.cgcmixin.overrider.client.network.message._S2CMessageSendVariable;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.network.MessageDirection;
import dev.xcolorful.customgun.core.api.network.message.IMessage;
import net.minecraft.network.FriendlyByteBuf;

import java.util.function.Consumer;

/**
 * 服务端下发变量值或客户端上下文状态（对应上游 {@code S2CSendVariable}，网络 ID 1019）。
 */
@NeedHumanReview
@PureAiGenerated
public record S2CMessageSendVariable(Type type, String variable, String value)
        implements IMessage<S2CMessageSendVariable> {

    @NeedHumanReview
    @PureAiGenerated
    public enum Type {
        VOLATILE,
        UTIL_API,
        VARIABLE,
        INVALIDATE_VARIABLE,
        INVALIDATE_ALL_VARIABLE
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void encode(FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.type.ordinal());
        buffer.writeUtf(this.variable);
        buffer.writeUtf(this.value);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static S2CMessageSendVariable decode(FriendlyByteBuf buffer) {
        int ordinal = buffer.readVarInt();
        Type[] types = Type.values();
        Type type = ordinal >= 0 && ordinal < types.length ? types[ordinal] : Type.VOLATILE;
        String variable = buffer.readUtf();
        String value = buffer.readUtf();
        return new S2CMessageSendVariable(type, variable, value);
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void handle(Consumer<Runnable> handler, NetworkContext context) {
        if (context.direction() == MessageDirection.SERVER_TO_CLIENT) {
            S2CMessageSendVariable message = this;
            handler.accept(() -> _S2CMessageSendVariable.apply(message));
        }
    }
}
