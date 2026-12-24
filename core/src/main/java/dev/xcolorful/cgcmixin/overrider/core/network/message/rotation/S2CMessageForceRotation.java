package dev.xcolorful.cgcmixin.overrider.core.network.message.rotation;

import dev.xcolorful.cgcmixin.overrider.client.network.message.rotation._S2CMessageForceRotation;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.network.MessageDirection;
import dev.xcolorful.customgun.core.api.network.message.IMessage;
import net.minecraft.network.FriendlyByteBuf;

import java.util.function.Consumer;

/**
 * 服务端通知客户端开始一次强制转向（对应上游 {@code S2CAction.Action.Rotate} 的客户端动画）。
 * <p>
 * 服务端同时推进自己的玩家 yaw/pitch，并在结束时发送原版旋转同步包；客户端按
 * {@code durationTicks} 从起始角度平滑插值到目标角度，{@code durationTicks <= 0} 时立即应用。
 */
@NeedHumanReview
@PureAiGenerated
public record S2CMessageForceRotation(float startYaw, float startPitch, float targetYaw, float targetPitch,
                                      int durationTicks)
        implements IMessage<S2CMessageForceRotation> {

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void encode(FriendlyByteBuf buffer) {
        buffer.writeFloat(this.startYaw);
        buffer.writeFloat(this.startPitch);
        buffer.writeFloat(this.targetYaw);
        buffer.writeFloat(this.targetPitch);
        buffer.writeVarInt(Math.max(0, this.durationTicks));
    }

    @NeedHumanReview
    @PureAiGenerated
    public static S2CMessageForceRotation decode(FriendlyByteBuf buffer) {
        float startYaw = buffer.readFloat();
        float startPitch = buffer.readFloat();
        float targetYaw = buffer.readFloat();
        float targetPitch = buffer.readFloat();
        int durationTicks = buffer.readVarInt();
        return new S2CMessageForceRotation(startYaw, startPitch, targetYaw, targetPitch, durationTicks);
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void handle(Consumer<Runnable> handler, NetworkContext context) {
        if (context.direction() == MessageDirection.SERVER_TO_CLIENT) {
            S2CMessageForceRotation message = this;
            handler.accept(() -> _S2CMessageForceRotation.apply(message));
        }
    }
}
