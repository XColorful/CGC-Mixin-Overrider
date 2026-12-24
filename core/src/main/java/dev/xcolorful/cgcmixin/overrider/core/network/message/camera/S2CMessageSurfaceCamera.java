package dev.xcolorful.cgcmixin.overrider.core.network.message.camera;

import dev.xcolorful.cgcmixin.overrider.client.network.message.camera._S2CMessageSurfaceCamera;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.surface.SurfaceCameraUpdate;
import dev.xcolorful.customgun.core.api.network.MessageDirection;
import dev.xcolorful.customgun.core.api.network.message.IMessage;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

/**
 * F21 服务端下发屏幕相机覆盖（对应上游 {@code S2CSurfaceCamera}，网络 ID 1031）。
 * <p>
 * {@code remove=true} 时移除指定 feed 的覆盖；{@code identifier=null} 表示清除全部覆盖。
 * 设置时要求 identifier 为合法 {@link ResourceLocation} 且 update 非空。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F21 屏幕画面系统：显示屏幕相机覆盖/移除/清空同步消息"})
public record S2CMessageSurfaceCamera(@Nullable String identifier, boolean remove,
                                      @Nullable SurfaceCameraUpdate update)
        implements IMessage<S2CMessageSurfaceCamera> {

    private static final int MAX_IDENTIFIER_LENGTH = 256;
    private static final int MAX_VALUE_STRING_LENGTH = 128;

    public S2CMessageSurfaceCamera {
        if (identifier != null && identifier.length() > MAX_IDENTIFIER_LENGTH) {
            throw new IllegalArgumentException("Surface identifier is too long");
        }
        if (remove) {
            if (identifier != null && !isValidIdentifier(identifier)) {
                throw new IllegalArgumentException("Invalid surface identifier: " + identifier);
            }
        } else {
            if (identifier == null || !isValidIdentifier(identifier)) {
                throw new IllegalArgumentException("Invalid surface identifier: " + identifier);
            }
            if (update == null) {
                throw new IllegalArgumentException("Surface camera update must not be null");
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isValidIdentifier(@Nullable String identifier) {
        if (identifier == null || identifier.isBlank() || identifier.length() > MAX_IDENTIFIER_LENGTH) {
            return false;
        }
        var parsed = ResourceLocation.tryParse(identifier);
        return parsed != null && parsed.toString().equals(identifier);
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void encode(FriendlyByteBuf buffer) {
        buffer.writeBoolean(this.identifier != null);
        if (this.identifier != null) {
            buffer.writeUtf(this.identifier, MAX_IDENTIFIER_LENGTH);
        }
        buffer.writeBoolean(this.remove);
        if (this.remove || this.update == null) {
            return;
        }
        SurfaceCameraUpdate values = this.update;
        writeOptionalString(buffer, values.space());
        buffer.writeBoolean(values.anchor() != null);
        if (values.anchor() != null) {
            buffer.writeVarInt(values.anchor());
        }
        writeOptionalDouble(buffer, values.x());
        writeOptionalDouble(buffer, values.y());
        writeOptionalDouble(buffer, values.z());
        writeOptionalFloat(buffer, values.yaw());
        writeOptionalFloat(buffer, values.pitch());
        writeOptionalFloat(buffer, values.roll());
        buffer.writeBoolean(values.durationMillis() != null);
        if (values.durationMillis() != null) {
            buffer.writeVarLong(values.durationMillis());
        }
        writeOptionalFloat(buffer, values.fov());
        writeOptionalFloat(buffer, values.distance());
        writeOptionalString(buffer, values.vision());
        buffer.writeBoolean(values.shaders() != null);
        if (values.shaders() != null) {
            buffer.writeBoolean(values.shaders());
        }
        writeOptionalString(buffer, values.bone());
    }

    @NeedHumanReview
    @PureAiGenerated
    public static S2CMessageSurfaceCamera decode(FriendlyByteBuf buffer) {
        String identifier = buffer.readBoolean() ? buffer.readUtf(MAX_IDENTIFIER_LENGTH) : null;
        boolean remove = buffer.readBoolean();
        if (remove) {
            return new S2CMessageSurfaceCamera(identifier, true, null);
        }
        String space = readOptionalString(buffer);
        Integer anchor = buffer.readBoolean() ? buffer.readVarInt() : null;
        Double x = readOptionalDouble(buffer);
        Double y = readOptionalDouble(buffer);
        Double z = readOptionalDouble(buffer);
        Float yaw = readOptionalFloat(buffer);
        Float pitch = readOptionalFloat(buffer);
        Float roll = readOptionalFloat(buffer);
        Long durationMillis = buffer.readBoolean() ? buffer.readVarLong() : null;
        Float fov = readOptionalFloat(buffer);
        Float distance = readOptionalFloat(buffer);
        String vision = readOptionalString(buffer);
        Boolean shaders = buffer.readBoolean() ? buffer.readBoolean() : null;
        String bone = readOptionalString(buffer);
        return new S2CMessageSurfaceCamera(identifier, false, new SurfaceCameraUpdate(
                space, anchor, x, y, z, yaw, pitch, roll, durationMillis,
                fov, distance, vision, shaders, bone));
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void writeOptionalString(FriendlyByteBuf buffer, @Nullable String value) {
        buffer.writeBoolean(value != null);
        if (value != null) {
            buffer.writeUtf(value, MAX_VALUE_STRING_LENGTH);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static @Nullable String readOptionalString(FriendlyByteBuf buffer) {
        return buffer.readBoolean() ? buffer.readUtf(MAX_VALUE_STRING_LENGTH) : null;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void writeOptionalDouble(FriendlyByteBuf buffer, @Nullable Double value) {
        buffer.writeBoolean(value != null);
        if (value != null) {
            buffer.writeDouble(value);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static @Nullable Double readOptionalDouble(FriendlyByteBuf buffer) {
        return buffer.readBoolean() ? buffer.readDouble() : null;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void writeOptionalFloat(FriendlyByteBuf buffer, @Nullable Float value) {
        buffer.writeBoolean(value != null);
        if (value != null) {
            buffer.writeFloat(value);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static @Nullable Float readOptionalFloat(FriendlyByteBuf buffer) {
        return buffer.readBoolean() ? buffer.readFloat() : null;
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void handle(Consumer<Runnable> handler, NetworkContext context) {
        if (context.direction() == MessageDirection.SERVER_TO_CLIENT) {
            S2CMessageSurfaceCamera message = this;
            handler.accept(() -> _S2CMessageSurfaceCamera.apply(message));
        }
    }
}
