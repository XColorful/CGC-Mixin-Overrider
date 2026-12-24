package dev.xcolorful.cgcmixin.overrider.core.network.message.camera;

import dev.xcolorful.cgcmixin.overrider.client.network.message.camera._S2CMessageRemoteCamera;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.network.MessageDirection;
import dev.xcolorful.customgun.core.api.network.message.IMessage;
import net.minecraft.network.FriendlyByteBuf;

import java.util.function.Consumer;

/**
 * 服务端同步远程相机会话状态（对应上游 {@code BindCamera} / {@code UNBIND_CAMERA} 的客户端状态）。
 * <p>
 * 实际相机实体切换由原版 {@code ClientboundSetCameraPacket} 完成；本消息告知客户端会话是否激活及
 * 移动/转动输入锁，用于客户端相机状态与限制。
 */
@NeedHumanReview
@PureAiGenerated
public record S2CMessageRemoteCamera(boolean active, int entityId, boolean allowMove, boolean allowRotate,
                                     int durationTicks)
        implements IMessage<S2CMessageRemoteCamera> {

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void encode(FriendlyByteBuf buffer) {
        buffer.writeBoolean(this.active);
        buffer.writeVarInt(this.entityId);
        buffer.writeBoolean(this.allowMove);
        buffer.writeBoolean(this.allowRotate);
        buffer.writeVarInt(Math.max(0, this.durationTicks));
    }

    @NeedHumanReview
    @PureAiGenerated
    public static S2CMessageRemoteCamera decode(FriendlyByteBuf buffer) {
        return new S2CMessageRemoteCamera(
                buffer.readBoolean(),
                buffer.readVarInt(),
                buffer.readBoolean(),
                buffer.readBoolean(),
                buffer.readVarInt());
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void handle(Consumer<Runnable> handler, NetworkContext context) {
        if (context.direction() == MessageDirection.SERVER_TO_CLIENT) {
            S2CMessageRemoteCamera message = this;
            handler.accept(() -> _S2CMessageRemoteCamera.apply(message));
        }
    }
}
