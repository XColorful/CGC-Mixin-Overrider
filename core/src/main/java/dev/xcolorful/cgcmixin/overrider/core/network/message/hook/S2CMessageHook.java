package dev.xcolorful.cgcmixin.overrider.core.network.message.hook;

import dev.xcolorful.cgcmixin.overrider.client.network.message.hook._S2CMessageHook;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.extras.HookData;
import dev.xcolorful.cgcmixin.overrider.core.extras.HookType;
import dev.xcolorful.cgcmixin.overrider.core.hook.HookInstance;
import dev.xcolorful.customgun.core.api.network.MessageDirection;
import dev.xcolorful.customgun.core.api.network.message.IMessage;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.phys.Vec3;

import java.util.function.Consumer;

/**
 * 服务端同步钩爪连接建立/断开（对应上游 {@code S2CAction.Action.Hook}）。
 */
@NeedHumanReview
@PureAiGenerated
public record S2CMessageHook(HookInstance hook) implements IMessage<S2CMessageHook> {

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void encode(FriendlyByteBuf buffer) {
        HookData data = this.hook.data();
        buffer.writeInt(this.hook.type().ordinal());
        buffer.writeInt(this.hook.fromEntityId());
        buffer.writeInt(this.hook.toEntityId());
        buffer.writeDouble(this.hook.toPos().x);
        buffer.writeDouble(this.hook.toPos().y);
        buffer.writeDouble(this.hook.toPos().z);
        buffer.writeBoolean(data.isHook());
        buffer.writeFloat(data.maxLength());
        buffer.writeInt(data.type().ordinal());
        buffer.writeDouble(data.force());
        buffer.writeBoolean(data.runLock());
        buffer.writeBoolean(data.jumpLock());
        buffer.writeBoolean(data.reloadLock());
        buffer.writeBoolean(data.inspectLock());
        buffer.writeBoolean(data.moveLock());
        buffer.writeBoolean(data.inventoryLock());
        buffer.writeFloat(data.accelerationPerTick());
    }

    @NeedHumanReview
    @PureAiGenerated
    public static S2CMessageHook decode(FriendlyByteBuf buffer) {
        HookInstance.Type[] hookTypes = HookInstance.Type.values();
        int typeOrdinal = buffer.readInt();
        HookInstance.Type type = typeOrdinal >= 0 && typeOrdinal < hookTypes.length
                ? hookTypes[typeOrdinal] : HookInstance.Type.ATTACH_ENTITY;
        int fromEntityId = buffer.readInt();
        int toEntityId = buffer.readInt();
        Vec3 toPos = new Vec3(buffer.readDouble(), buffer.readDouble(), buffer.readDouble());
        boolean isHook = buffer.readBoolean();
        float maxLength = buffer.readFloat();
        HookType[] hookTypeValues = HookType.values();
        int hookTypeOrdinal = buffer.readInt();
        HookType hookType = hookTypeOrdinal >= 0 && hookTypeOrdinal < hookTypeValues.length
                ? hookTypeValues[hookTypeOrdinal] : HookType.CHASING;
        double force = buffer.readDouble();
        boolean runLock = buffer.readBoolean();
        boolean jumpLock = buffer.readBoolean();
        boolean reloadLock = buffer.readBoolean();
        boolean inspectLock = buffer.readBoolean();
        boolean moveLock = buffer.readBoolean();
        boolean inventoryLock = buffer.readBoolean();
        float accelerationPerTick = buffer.readFloat();
        HookData data = new HookData(isHook, maxLength, hookType, force, runLock, jumpLock,
                reloadLock, inspectLock, moveLock, inventoryLock, accelerationPerTick);
        return new S2CMessageHook(new HookInstance(type, fromEntityId, toEntityId, toPos, data));
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void handle(Consumer<Runnable> handler, NetworkContext context) {
        if (context.direction() == MessageDirection.SERVER_TO_CLIENT) {
            S2CMessageHook message = this;
            handler.accept(() -> _S2CMessageHook.apply(message));
        }
    }
}
