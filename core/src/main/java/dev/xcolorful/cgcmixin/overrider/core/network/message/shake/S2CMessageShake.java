package dev.xcolorful.cgcmixin.overrider.core.network.message.shake;

import dev.xcolorful.cgcmixin.overrider.client.network.message.shake._S2CMessageShake;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.network.MessageDirection;
import dev.xcolorful.customgun.core.api.network.message.IMessage;
import net.minecraft.network.FriendlyByteBuf;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

/**
 * 服务端下发一次性镜头抖动（对应上游 {@code S2CShake}）。
 */
@NeedHumanReview
@PureAiGenerated
public record S2CMessageShake(
        float amplitudeYRot,
        float amplitudeXRot,
        long durationMillis,
        float frequencyHz,
        float randomness,
        boolean dynamicPhaseOffset,
        @Nullable Float phaseOffsetYRot,
        @Nullable Float phaseOffsetXRot
) implements IMessage<S2CMessageShake> {

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void encode(FriendlyByteBuf buffer) {
        buffer.writeFloat(this.amplitudeYRot);
        buffer.writeFloat(this.amplitudeXRot);
        buffer.writeLong(this.durationMillis);
        buffer.writeFloat(this.frequencyHz);
        buffer.writeFloat(this.randomness);
        buffer.writeBoolean(this.dynamicPhaseOffset);
        buffer.writeBoolean(this.phaseOffsetYRot != null);
        if (this.phaseOffsetYRot != null) {
            buffer.writeFloat(this.phaseOffsetYRot);
        }
        buffer.writeBoolean(this.phaseOffsetXRot != null);
        if (this.phaseOffsetXRot != null) {
            buffer.writeFloat(this.phaseOffsetXRot);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static S2CMessageShake decode(FriendlyByteBuf buffer) {
        float amplitudeYRot = buffer.readFloat();
        float amplitudeXRot = buffer.readFloat();
        long durationMillis = buffer.readLong();
        float frequencyHz = buffer.readFloat();
        float randomness = buffer.readFloat();
        boolean dynamicPhaseOffset = buffer.readBoolean();
        Float phaseOffsetYRot = buffer.readBoolean() ? buffer.readFloat() : null;
        Float phaseOffsetXRot = buffer.readBoolean() ? buffer.readFloat() : null;
        return new S2CMessageShake(amplitudeYRot, amplitudeXRot, durationMillis, frequencyHz,
                randomness, dynamicPhaseOffset, phaseOffsetYRot, phaseOffsetXRot);
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void handle(Consumer<Runnable> handler, NetworkContext context) {
        if (context.direction() == MessageDirection.SERVER_TO_CLIENT) {
            S2CMessageShake message = this;
            handler.accept(() -> _S2CMessageShake.apply(message));
        }
    }
}
