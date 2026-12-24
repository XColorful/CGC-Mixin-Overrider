package dev.xcolorful.cgcmixin.overrider.core.network.message.player;

import dev.xcolorful.cgcmixin.overrider.client.network.message.player._S2CMessageActionLockState;
import dev.xcolorful.cgcmixin.overrider.core.action.ActionLockAction;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.network.MessageDirection;
import dev.xcolorful.customgun.core.api.network.message.IMessage;
import net.minecraft.network.FriendlyByteBuf;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;
import java.util.function.Consumer;

/**
 * 服务端下发的动作锁状态（对应上游 {@code S2CActionLockState}）。
 * <p>
 * 携带当前被锁动作集合与递增 revision；客户端只接受 revision 更大的状态。
 */
@NeedHumanReview
@PureAiGenerated
public record S2CMessageActionLockState(Set<ActionLockAction> actions, long revision)
        implements IMessage<S2CMessageActionLockState> {

    public S2CMessageActionLockState {
        actions = actions.isEmpty() ? Collections.emptySet() : Set.copyOf(actions);
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void encode(FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.actions.size());
        for (ActionLockAction action : this.actions) {
            buffer.writeVarInt(action.ordinal());
        }
        buffer.writeLong(this.revision);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static S2CMessageActionLockState decode(FriendlyByteBuf buffer) {
        int size = buffer.readVarInt();
        EnumSet<ActionLockAction> actions = EnumSet.noneOf(ActionLockAction.class);
        ActionLockAction[] values = ActionLockAction.values();
        for (int i = 0; i < size; i++) {
            int ordinal = buffer.readVarInt();
            if (ordinal >= 0 && ordinal < values.length) {
                actions.add(values[ordinal]);
            }
        }
        long revision = buffer.readLong();
        return new S2CMessageActionLockState(actions, revision);
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void handle(Consumer<Runnable> handler, NetworkContext context) {
        if (context.direction() == MessageDirection.SERVER_TO_CLIENT) {
            S2CMessageActionLockState message = this;
            handler.accept(() -> _S2CMessageActionLockState.apply(message));
        }
    }
}
