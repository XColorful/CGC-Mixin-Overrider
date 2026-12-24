package dev.xcolorful.cgcmixin.overrider.core.network.message.camera;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.camera.CameraViewStateManager;
import dev.xcolorful.customgun.core.api.network.MessageDirection;
import dev.xcolorful.customgun.core.api.network.message.IMessage;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

/**
 * 客户端相机控制消息（对应上游 {@code C2SActionKey} 中的相机动作）：
 * 更新镜头路径相机角度、解绑镜头路径或解绑远程相机。
 */
@NeedHumanReview
@PureAiGenerated
public record C2SMessageCameraControl(Action action, @Nullable Float yaw, @Nullable Float pitch)
        implements IMessage<C2SMessageCameraControl> {

    /**
     * 相机控制动作。
     */
    @NeedHumanReview
    @PureAiGenerated
    public enum Action {
        UPDATE_CLIENT_CAMERA,
        UNBIND_CLIENT_CAMERA,
        UNBIND_CAMERA
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void encode(FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.action.ordinal());
        buffer.writeBoolean(this.yaw != null);
        if (this.yaw != null) {
            buffer.writeFloat(this.yaw);
        }
        buffer.writeBoolean(this.pitch != null);
        if (this.pitch != null) {
            buffer.writeFloat(this.pitch);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static C2SMessageCameraControl decode(FriendlyByteBuf buffer) {
        int ordinal = buffer.readVarInt();
        Action[] actions = Action.values();
        Action action = ordinal >= 0 && ordinal < actions.length
                ? actions[ordinal] : Action.UPDATE_CLIENT_CAMERA;
        Float yaw = buffer.readBoolean() ? buffer.readFloat() : null;
        Float pitch = buffer.readBoolean() ? buffer.readFloat() : null;
        return new C2SMessageCameraControl(action, yaw, pitch);
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void handle(Consumer<Runnable> handler, NetworkContext context) {
        if (context.direction() == MessageDirection.CLIENT_TO_SERVER) {
            C2SMessageCameraControl message = this;
            handler.accept(() -> {
                if (context.sender() instanceof ServerPlayer player) {
                    CameraViewStateManager.handleControl(player, message);
                }
            });
        }
    }
}
