package dev.xcolorful.cgcmixin.overrider.core.network.message.paint;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.paint.PaintUpdate;
import dev.xcolorful.cgcmixin.overrider.core.paint.PaintUpdateHandler;
import dev.xcolorful.customgun.core.api.network.MessageDirection;
import dev.xcolorful.customgun.core.api.network.message.IMessage;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

import java.util.function.Consumer;

/**
 * 客户端提交涂装更新（网络 ID 1030）：负载为 {@link PaintUpdate#encode()} 的字节数组。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F20 涂装系统：C2S 涂装更新消息（ID 1030），沿用 PaintUpdate 协议字节布局"})
public record C2SMessagePaintUpdate(byte[] data) implements IMessage<C2SMessagePaintUpdate> {

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void encode(FriendlyByteBuf buffer) {
        byte[] bytes = this.data == null ? new byte[0] : this.data;
        int length = Math.min(bytes.length, PaintUpdate.MAX_BYTES);
        buffer.writeVarInt(length);
        buffer.writeBytes(bytes, 0, length);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static C2SMessagePaintUpdate decode(FriendlyByteBuf buffer) {
        return new C2SMessagePaintUpdate(buffer.readByteArray(PaintUpdate.MAX_BYTES));
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void handle(Consumer<Runnable> handler, NetworkContext context) {
        if (context.direction() == MessageDirection.CLIENT_TO_SERVER) {
            C2SMessagePaintUpdate message = this;
            handler.accept(() -> {
                if (context.sender() instanceof ServerPlayer player) {
                    PaintUpdate update = PaintUpdate.decode(message.data());
                    PaintUpdateHandler.apply(player, update);
                }
            });
        }
    }
}
