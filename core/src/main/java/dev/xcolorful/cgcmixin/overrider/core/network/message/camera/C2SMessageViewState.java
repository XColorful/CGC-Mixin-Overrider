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
 * 客户端上报当前相机视角状态（对应上游 {@code C2SViewState}）。
 * <p>
 * 仅在远程相机/镜头路径激活时按客户端 tick 采样发送；服务端校验来源实体或路径会话后保存，
 * 用于相机射线追踪等条件（F13）。
 */
@NeedHumanReview
@PureAiGenerated
public record C2SMessageViewState(Source source, double originX, double originY, double originZ,
                                  float yaw, float pitch,
                                  @Nullable Integer cameraEntityId,
                                  @Nullable Long cameraPathSessionId,
                                  long sequence)
        implements IMessage<C2SMessageViewState> {

    /**
     * 视角来源（对应上游 {@code C2SViewState.Source}）。
     */
    @NeedHumanReview
    @PureAiGenerated
    public enum Source {
        PLAYER,
        REMOTE_PROJECTILE,
        CAMERA_PATH
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void encode(FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.source.ordinal());
        buffer.writeDouble(this.originX);
        buffer.writeDouble(this.originY);
        buffer.writeDouble(this.originZ);
        buffer.writeFloat(this.yaw);
        buffer.writeFloat(this.pitch);
        buffer.writeBoolean(this.cameraEntityId != null);
        if (this.cameraEntityId != null) {
            buffer.writeVarInt(this.cameraEntityId);
        }
        buffer.writeBoolean(this.cameraPathSessionId != null);
        if (this.cameraPathSessionId != null) {
            buffer.writeLong(this.cameraPathSessionId);
        }
        buffer.writeLong(this.sequence);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static C2SMessageViewState decode(FriendlyByteBuf buffer) {
        int ordinal = buffer.readVarInt();
        Source[] sources = Source.values();
        Source source = ordinal >= 0 && ordinal < sources.length ? sources[ordinal] : Source.PLAYER;
        double originX = buffer.readDouble();
        double originY = buffer.readDouble();
        double originZ = buffer.readDouble();
        float yaw = buffer.readFloat();
        float pitch = buffer.readFloat();
        Integer cameraEntityId = buffer.readBoolean() ? buffer.readVarInt() : null;
        Long cameraPathSessionId = buffer.readBoolean() ? buffer.readLong() : null;
        long sequence = buffer.readLong();
        return new C2SMessageViewState(source, originX, originY, originZ, yaw, pitch,
                cameraEntityId, cameraPathSessionId, sequence);
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void handle(Consumer<Runnable> handler, NetworkContext context) {
        if (context.direction() == MessageDirection.CLIENT_TO_SERVER) {
            C2SMessageViewState message = this;
            handler.accept(() -> {
                if (context.sender() instanceof ServerPlayer player) {
                    CameraViewStateManager.update(player, message);
                }
            });
        }
    }
}
