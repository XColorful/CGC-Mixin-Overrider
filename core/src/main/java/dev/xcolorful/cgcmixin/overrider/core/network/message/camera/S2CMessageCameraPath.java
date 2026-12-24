package dev.xcolorful.cgcmixin.overrider.core.network.message.camera;

import dev.xcolorful.cgcmixin.overrider.client.network.message.camera._S2CMessageCameraPath;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.camera.CameraPath;
import dev.xcolorful.customgun.core.api.network.MessageDirection;
import dev.xcolorful.customgun.core.api.network.message.IMessage;
import net.minecraft.network.FriendlyByteBuf;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * 服务端下发镜头路径（对应上游 {@code S2CSendCameraPath}）。
 * <p>
 * {@code allowMove}/{@code allowRotate} 为 true 时玩家仍可移动/转动，否则由客户端相机输入锁阻止；
 * 路径节点少于 2 个时客户端重置相机并恢复原视角类型。
 */
@NeedHumanReview
@PureAiGenerated
public record S2CMessageCameraPath(boolean allowMove, boolean allowRotate,
                                   List<CameraPath> cameraPathList, long sessionId)
        implements IMessage<S2CMessageCameraPath> {

    public static final int MAX_PATHS = 256;

    public S2CMessageCameraPath {
        cameraPathList = List.copyOf(cameraPathList);
        if (cameraPathList.size() > MAX_PATHS) {
            throw new IllegalArgumentException("camera path count exceeds " + MAX_PATHS);
        }
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void encode(FriendlyByteBuf buffer) {
        buffer.writeBoolean(this.allowMove);
        buffer.writeBoolean(this.allowRotate);
        buffer.writeLong(this.sessionId);
        buffer.writeVarInt(this.cameraPathList.size());
        for (CameraPath path : this.cameraPathList) {
            path.writeTo(buffer);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static S2CMessageCameraPath decode(FriendlyByteBuf buffer) {
        boolean allowMove = buffer.readBoolean();
        boolean allowRotate = buffer.readBoolean();
        long sessionId = buffer.readLong();
        int count = buffer.readVarInt();
        if (count < 0 || count > MAX_PATHS) {
            throw new IllegalArgumentException("camera path count exceeds " + MAX_PATHS);
        }
        List<CameraPath> paths = new ArrayList<>(count);
        for (int index = 0; index < count; index++) {
            paths.add(CameraPath.readFrom(buffer));
        }
        return new S2CMessageCameraPath(allowMove, allowRotate, paths, sessionId);
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void handle(Consumer<Runnable> handler, NetworkContext context) {
        if (context.direction() == MessageDirection.SERVER_TO_CLIENT) {
            S2CMessageCameraPath message = this;
            handler.accept(() -> _S2CMessageCameraPath.apply(message));
        }
    }
}
