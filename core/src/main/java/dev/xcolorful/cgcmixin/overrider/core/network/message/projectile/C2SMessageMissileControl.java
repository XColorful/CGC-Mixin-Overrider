package dev.xcolorful.cgcmixin.overrider.core.network.message.projectile;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.missile.MissileManager;
import dev.xcolorful.customgun.core.api.network.MessageDirection;
import dev.xcolorful.customgun.core.api.network.message.IMessage;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

import java.util.function.Consumer;

/**
 * F09 客户端上报 TV/无人机导弹相机控制（网络 ID 1024，对应上游 {@code C2SActionKey.Action.CAMERA} 与
 * {@code UNBIND_CAMERA}）。
 */
@NeedHumanReview
@PureAiGenerated
public record C2SMessageMissileControl(Action action, float yaw, float pitch,
                                       double inputX, double inputY, double inputZ)
        implements IMessage<C2SMessageMissileControl> {

    /**
     * 控制动作（按 ordinal 编码，只能追加）。
     */
    @NeedHumanReview
    @PureAiGenerated
    public enum Action {
        UPDATE,
        UNBIND
    }

    @NeedHumanReview
    @PureAiGenerated
    public static C2SMessageMissileControl update(float yaw, float pitch,
                                                  double inputX, double inputY, double inputZ) {
        return new C2SMessageMissileControl(Action.UPDATE, yaw, pitch, inputX, inputY, inputZ);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static C2SMessageMissileControl unbind() {
        return new C2SMessageMissileControl(Action.UNBIND, 0.0f, 0.0f, 0.0, 0.0, 0.0);
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void encode(FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.action.ordinal());
        buffer.writeFloat(this.yaw);
        buffer.writeFloat(this.pitch);
        buffer.writeDouble(this.inputX);
        buffer.writeDouble(this.inputY);
        buffer.writeDouble(this.inputZ);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static C2SMessageMissileControl decode(FriendlyByteBuf buffer) {
        int ordinal = buffer.readVarInt();
        Action[] actions = Action.values();
        Action action = ordinal >= 0 && ordinal < actions.length ? actions[ordinal] : Action.UPDATE;
        float yaw = buffer.readFloat();
        float pitch = buffer.readFloat();
        double inputX = buffer.readDouble();
        double inputY = buffer.readDouble();
        double inputZ = buffer.readDouble();
        return new C2SMessageMissileControl(action, yaw, pitch, inputX, inputY, inputZ);
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void handle(Consumer<Runnable> handler, NetworkContext context) {
        if (context.direction() == MessageDirection.CLIENT_TO_SERVER) {
            C2SMessageMissileControl message = this;
            handler.accept(() -> {
                if (context.sender() instanceof ServerPlayer player) {
                    MissileManager.handleControl(player, message);
                }
            });
        }
    }
}
