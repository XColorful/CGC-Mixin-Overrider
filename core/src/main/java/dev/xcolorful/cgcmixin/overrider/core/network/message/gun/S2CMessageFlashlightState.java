package dev.xcolorful.cgcmixin.overrider.core.network.message.gun;

import dev.xcolorful.cgcmixin.overrider.client.network.message.gun._S2CMessageFlashlightState;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.network.MessageDirection;
import dev.xcolorful.customgun.core.api.network.message.IMessage;
import net.minecraft.network.FriendlyByteBuf;

import java.util.function.Consumer;

/**
 * 服务端下发的手电筒权威开关状态（网络 ID 1029）。
 */
@NeedHumanReview
@PureAiGenerated
public record S2CMessageFlashlightState(int entityId, boolean enabled) implements IMessage<S2CMessageFlashlightState> {

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void encode(FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.entityId);
        buffer.writeBoolean(this.enabled);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static S2CMessageFlashlightState decode(FriendlyByteBuf buffer) {
        return new S2CMessageFlashlightState(buffer.readVarInt(), buffer.readBoolean());
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void handle(Consumer<Runnable> handler, NetworkContext context) {
        if (context.direction() == MessageDirection.SERVER_TO_CLIENT) {
            S2CMessageFlashlightState message = this;
            handler.accept(() -> _S2CMessageFlashlightState.apply(message));
        }
    }
}
