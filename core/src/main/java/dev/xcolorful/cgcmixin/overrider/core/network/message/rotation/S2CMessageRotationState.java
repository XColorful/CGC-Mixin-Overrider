package dev.xcolorful.cgcmixin.overrider.core.network.message.rotation;

import dev.xcolorful.customgun.core.util.NetworkUtils;
import dev.xcolorful.cgcmixin.overrider.client.network.message.rotation._S2CMessageRotationState;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.rotation.RotationLimit;
import dev.xcolorful.customgun.core.api.network.MessageDirection;
import dev.xcolorful.customgun.core.api.network.message.IMessage;
import net.minecraft.network.FriendlyByteBuf;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * 服务端下发的视角旋转限制状态（对应上游 {@code S2CRotationState}）。
 * <p>
 * 携带递增 revision、玩家实体 ID、维度与当前合并前的全部 {@link RotationLimit} 来源；
 * 客户端只接受 revision 更大的状态与同维度/同实体的消息。
 */
@NeedHumanReview
@PureAiGenerated
public record S2CMessageRotationState(long revision, int entityId, String dimension,
                                      List<RotationLimit> limits)
        implements IMessage<S2CMessageRotationState> {

    public static final int MAX_SOURCES = 32;

    public S2CMessageRotationState {
        limits = List.copyOf(limits);
        if (limits.size() > MAX_SOURCES) {
            throw new IllegalArgumentException("rotation source count exceeds " + MAX_SOURCES);
        }
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void encode(FriendlyByteBuf buffer) {
        buffer.writeLong(this.revision);
        buffer.writeInt(this.entityId);
        NetworkUtils.writeUtf(buffer, this.dimension == null ? "" : this.dimension);
        buffer.writeVarInt(this.limits.size());
        for (RotationLimit limit : this.limits) {
            buffer.writeDouble(limit.yawCenter());
            buffer.writeDouble(limit.yawMin());
            buffer.writeDouble(limit.yawMax());
            buffer.writeDouble(limit.pitchMin());
            buffer.writeDouble(limit.pitchMax());
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static S2CMessageRotationState decode(FriendlyByteBuf buffer) {
        long revision = buffer.readLong();
        int entityId = buffer.readInt();
        String dimension = NetworkUtils.readUtf(buffer);
        int count = buffer.readVarInt();
        if (count < 0 || count > MAX_SOURCES) {
            throw new IllegalArgumentException("rotation source count exceeds " + MAX_SOURCES);
        }
        List<RotationLimit> limits = new ArrayList<>(count);
        for (int index = 0; index < count; index++) {
            limits.add(new RotationLimit(
                    buffer.readDouble(),
                    buffer.readDouble(),
                    buffer.readDouble(),
                    buffer.readDouble(),
                    buffer.readDouble()));
        }
        return new S2CMessageRotationState(revision, entityId, dimension, limits);
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void handle(Consumer<Runnable> handler, NetworkContext context) {
        if (context.direction() == MessageDirection.SERVER_TO_CLIENT) {
            S2CMessageRotationState message = this;
            handler.accept(() -> _S2CMessageRotationState.apply(message));
        }
    }
}
