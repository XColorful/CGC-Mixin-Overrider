package dev.xcolorful.cgcmixin.overrider.core.network.message.sound;

import dev.xcolorful.customgun.core.util.NetworkUtils;
import dev.xcolorful.cgcmixin.overrider.client.network.message.sound._S2CMessageDynamicSound;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.network.MessageDirection;
import dev.xcolorful.customgun.core.api.network.message.IMessage;
import net.minecraft.network.FriendlyByteBuf;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

/**
 * F25 动态音效同步（网络 ID 1025，对应上游 {@code S2CSound}）。
 * <p>
 * 客户端按 {@code group} 管理动态音效实例（最多 8 个，超出时停止最旧实例）；
 * {@code action=STOP} 时仅使用 {@code group}，其余字段填默认值。
 */
@NeedHumanReview
@PureAiGenerated
public record S2CMessageDynamicSound(
        Action action,
        String group,
        @Nullable String soundName,
        int sourceType,
        int distance,
        float volume,
        float pitch,
        boolean mono,
        double sourceX, double sourceY, double sourceZ,
        int sourceEntityId
) implements IMessage<S2CMessageDynamicSound> {

    public enum Action {
        PLAY,
        STOP
    }

    @NeedHumanReview
    @PureAiGenerated
    public static S2CMessageDynamicSound play(String group, String soundName, int sourceType,
                                              int distance, float volume, float pitch, boolean mono,
                                              double sourceX, double sourceY, double sourceZ,
                                              int sourceEntityId) {
        return new S2CMessageDynamicSound(Action.PLAY, group, soundName, sourceType, distance,
                volume, pitch, mono, sourceX, sourceY, sourceZ, sourceEntityId);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static S2CMessageDynamicSound stop(String group) {
        return new S2CMessageDynamicSound(Action.STOP, group, null, 0, 0,
                0.0f, 0.0f, true, 0.0, 0.0, 0.0, -1);
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void encode(FriendlyByteBuf buffer) {
        NetworkUtils.writeUtf(buffer, this.action.name());
        NetworkUtils.writeUtf(buffer, this.group);
        buffer.writeBoolean(this.soundName != null);
        if (this.soundName != null) {
            NetworkUtils.writeUtf(buffer, this.soundName);
        }
        buffer.writeInt(this.sourceType);
        buffer.writeInt(this.distance);
        buffer.writeFloat(this.volume);
        buffer.writeFloat(this.pitch);
        buffer.writeBoolean(this.mono);
        buffer.writeDouble(this.sourceX);
        buffer.writeDouble(this.sourceY);
        buffer.writeDouble(this.sourceZ);
        buffer.writeInt(this.sourceEntityId);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static S2CMessageDynamicSound decode(FriendlyByteBuf buffer) {
        String actionName = NetworkUtils.readUtf(buffer);
        Action action;
        try {
            action = Action.valueOf(actionName);
        } catch (IllegalArgumentException unknownAction) {
            action = Action.STOP;
        }
        String group = NetworkUtils.readUtf(buffer);
        String soundName = buffer.readBoolean() ? NetworkUtils.readUtf(buffer) : null;
        int sourceType = buffer.readInt();
        int distance = buffer.readInt();
        float volume = buffer.readFloat();
        float pitch = buffer.readFloat();
        boolean mono = buffer.readBoolean();
        double sourceX = buffer.readDouble();
        double sourceY = buffer.readDouble();
        double sourceZ = buffer.readDouble();
        int sourceEntityId = buffer.readInt();
        return new S2CMessageDynamicSound(action, group, soundName, sourceType, distance,
                volume, pitch, mono, sourceX, sourceY, sourceZ, sourceEntityId);
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void handle(Consumer<Runnable> handler, NetworkContext context) {
        if (context.direction() == MessageDirection.SERVER_TO_CLIENT) {
            S2CMessageDynamicSound message = this;
            handler.accept(() -> _S2CMessageDynamicSound.apply(message));
        }
    }
}
