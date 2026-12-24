package dev.xcolorful.cgcmixin.overrider.core.network.message.projectile;

import dev.xcolorful.cgcmixin.overrider.client.network.message.projectile._S2CMessageMissileSync;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.network.MessageDirection;
import dev.xcolorful.customgun.core.api.network.message.IMessage;
import net.minecraft.network.FriendlyByteBuf;

import java.util.function.Consumer;

/**
 * F09 服务端同步 TV/无人机导弹状态（网络 ID 1023，对应上游 {@code S2CSyncBullet} 与
 * {@code TV_ROTATION_*}/速度同步数据）。
 * <p>
 * {@code active=false} 时仅携带 {@code entityId}（-1 表示通用解绑），用于关闭客户端相机会话。
 */
@NeedHumanReview
@PureAiGenerated
public record S2CMessageMissileSync(
        int entityId,
        boolean active,
        double x, double y, double z,
        float yaw, float pitch,
        double velocityX, double velocityY, double velocityZ,
        boolean rotationLock,
        boolean rotationClamp,
        float rotationClampModifier,
        float accelerationLimit,
        float speedPerTick,
        float maxSpeedPerTick
) implements IMessage<S2CMessageMissileSync> {

    @NeedHumanReview
    @PureAiGenerated
    public static S2CMessageMissileSync inactive(int entityId) {
        return new S2CMessageMissileSync(entityId, false, 0.0, 0.0, 0.0, 0.0f, 0.0f,
                0.0, 0.0, 0.0, false, false, 0.0f, 0.0f, 0.0f, 0.0f);
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void encode(FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.entityId);
        buffer.writeBoolean(this.active);
        buffer.writeDouble(this.x);
        buffer.writeDouble(this.y);
        buffer.writeDouble(this.z);
        buffer.writeFloat(this.yaw);
        buffer.writeFloat(this.pitch);
        buffer.writeDouble(this.velocityX);
        buffer.writeDouble(this.velocityY);
        buffer.writeDouble(this.velocityZ);
        buffer.writeBoolean(this.rotationLock);
        buffer.writeBoolean(this.rotationClamp);
        buffer.writeFloat(this.rotationClampModifier);
        buffer.writeFloat(this.accelerationLimit);
        buffer.writeFloat(this.speedPerTick);
        buffer.writeFloat(this.maxSpeedPerTick);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static S2CMessageMissileSync decode(FriendlyByteBuf buffer) {
        int entityId = buffer.readVarInt();
        boolean active = buffer.readBoolean();
        double x = buffer.readDouble();
        double y = buffer.readDouble();
        double z = buffer.readDouble();
        float yaw = buffer.readFloat();
        float pitch = buffer.readFloat();
        double velocityX = buffer.readDouble();
        double velocityY = buffer.readDouble();
        double velocityZ = buffer.readDouble();
        boolean rotationLock = buffer.readBoolean();
        boolean rotationClamp = buffer.readBoolean();
        float rotationClampModifier = buffer.readFloat();
        float accelerationLimit = buffer.readFloat();
        float speedPerTick = buffer.readFloat();
        float maxSpeedPerTick = buffer.readFloat();
        return new S2CMessageMissileSync(entityId, active, x, y, z, yaw, pitch,
                velocityX, velocityY, velocityZ, rotationLock, rotationClamp,
                rotationClampModifier, accelerationLimit, speedPerTick, maxSpeedPerTick);
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void handle(Consumer<Runnable> handler, NetworkContext context) {
        if (context.direction() == MessageDirection.SERVER_TO_CLIENT) {
            S2CMessageMissileSync message = this;
            handler.accept(() -> _S2CMessageMissileSync.apply(message));
        }
    }
}
