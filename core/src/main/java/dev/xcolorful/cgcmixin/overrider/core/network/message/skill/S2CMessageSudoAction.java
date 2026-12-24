package dev.xcolorful.cgcmixin.overrider.core.network.message.skill;

import dev.xcolorful.cgcmixin.overrider.client.network.message.skill._S2CMessageSudoAction;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.network.MessageDirection;
import dev.xcolorful.customgun.core.api.network.message.IMessage;
import net.minecraft.network.FriendlyByteBuf;

import java.util.function.Consumer;

/**
 * 服务端让客户端执行一次玩家操作（对应上游 {@code S2CAction}，网络 ID 1027）。
 * <p>
 * 除上游的 action/signal 外，额外携带 yaw/pitch 与 velocity 字段，供 {@code Rotate}/{@code SetVelocity}
 * 等内部生成的消息复用；无对应载荷时保持 0。
 */
@NeedHumanReview
@PureAiGenerated
public record S2CMessageSudoAction(Action action, int signal, float yaw, float pitch,
                                   double velocityX, double velocityY, double velocityZ)
        implements IMessage<S2CMessageSudoAction> {

    @NeedHumanReview
    @PureAiGenerated
    public enum Action {
        REFRESH_CACHE,
        RELOAD,
        DRAW,
        STOP_SHAKE,
        SAVE_DRAW_STACK,
        SHOOT,
        INSPECT,
        BIND_CAMERA,
        BIND_TARGET,
        BIND_LOCKING_TIME,
        BIND_CURRENT_LOCKING_TIME,
        FROSTBITE,
        ROTATE,
        HOOK,
        SET_VELOCITY,
        FORCE_SHOOT,
        MELEE_ATTACK
    }

    @NeedHumanReview
    @PureAiGenerated
    public static S2CMessageSudoAction of(Action action, int signal) {
        return new S2CMessageSudoAction(action, signal, 0.0f, 0.0f, 0.0, 0.0, 0.0);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static S2CMessageSudoAction velocity(double x, double y, double z) {
        return new S2CMessageSudoAction(Action.SET_VELOCITY, 0, 0.0f, 0.0f, x, y, z);
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void encode(FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.action.ordinal());
        buffer.writeVarInt(this.signal);
        buffer.writeFloat(this.yaw);
        buffer.writeFloat(this.pitch);
        buffer.writeDouble(this.velocityX);
        buffer.writeDouble(this.velocityY);
        buffer.writeDouble(this.velocityZ);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static S2CMessageSudoAction decode(FriendlyByteBuf buffer) {
        int ordinal = buffer.readVarInt();
        Action[] actions = Action.values();
        Action action = ordinal >= 0 && ordinal < actions.length ? actions[ordinal] : Action.INSPECT;
        return new S2CMessageSudoAction(action, buffer.readVarInt(), buffer.readFloat(), buffer.readFloat(),
                buffer.readDouble(), buffer.readDouble(), buffer.readDouble());
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void handle(Consumer<Runnable> handler, NetworkContext context) {
        if (context.direction() == MessageDirection.SERVER_TO_CLIENT) {
            S2CMessageSudoAction message = this;
            handler.accept(() -> _S2CMessageSudoAction.apply(message));
        }
    }
}
