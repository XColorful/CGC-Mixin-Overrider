package dev.xcolorful.cgcmixin.overrider.core.network.message.skill;

import dev.xcolorful.customgun.core.util.NetworkUtils;
import dev.xcolorful.cgcmixin.overrider.client.network.message.skill._S2CMessageAnimation;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.network.MessageDirection;
import dev.xcolorful.customgun.core.api.network.message.IMessage;
import net.minecraft.network.FriendlyByteBuf;

import java.util.function.Consumer;

/**
 * 服务端向客户端下发额外轨道动画/动画重定向指令（对应上游 {@code S2CAnimation}，网络 ID 1026）。
 */
@NeedHumanReview
@PureAiGenerated
public record S2CMessageAnimation(Action action, int track, String name, String to,
                                  boolean blending, int playMode, float transitionTime)
        implements IMessage<S2CMessageAnimation> {

    @NeedHumanReview
    @PureAiGenerated
    public enum Action {
        PLAY,
        STOP,
        ADD_REDIRECT,
        REMOVE_REDIRECT
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void encode(FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.action.ordinal());
        buffer.writeVarInt(this.track);
        NetworkUtils.writeUtf(buffer, this.name);
        NetworkUtils.writeUtf(buffer, this.to);
        buffer.writeBoolean(this.blending);
        buffer.writeVarInt(this.playMode);
        buffer.writeFloat(this.transitionTime);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static S2CMessageAnimation decode(FriendlyByteBuf buffer) {
        int ordinal = buffer.readVarInt();
        Action[] actions = Action.values();
        Action action = ordinal >= 0 && ordinal < actions.length ? actions[ordinal] : Action.PLAY;
        int track = buffer.readVarInt();
        String name = NetworkUtils.readUtf(buffer);
        String to = NetworkUtils.readUtf(buffer);
        boolean blending = buffer.readBoolean();
        int playMode = buffer.readVarInt();
        float transitionTime = buffer.readFloat();
        return new S2CMessageAnimation(action, track, name, to, blending, playMode, transitionTime);
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void handle(Consumer<Runnable> handler, NetworkContext context) {
        if (context.direction() == MessageDirection.SERVER_TO_CLIENT) {
            S2CMessageAnimation message = this;
            handler.accept(() -> _S2CMessageAnimation.apply(message));
        }
    }
}
