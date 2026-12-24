package dev.xcolorful.cgcmixin.overrider.core.camera;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.network.FriendlyByteBuf;
import org.jetbrains.annotations.Nullable;

/**
 * 镜头路径节点（对应上游 {@code CameraPath}）：可选位置/角度覆盖、到下一节点的持续时间与坐标类型。
 * <p>
 * 空字段表示沿用前一个节点的值；第一个节点在客户端使用玩家当前视角补全。
 */
@NeedHumanReview
@PureAiGenerated
public record CameraPath(@Nullable Double x, @Nullable Double y, @Nullable Double z,
                         @Nullable Float yaw, @Nullable Float pitch, @Nullable Float roll,
                         long durationMillis, CoordinateType coordinateType) {

    public CameraPath {
        if (coordinateType == null) {
            throw new IllegalArgumentException("coordinateType must not be null");
        }
        if (durationMillis < 0) {
            throw new IllegalArgumentException("durationMillis must be >= 0");
        }
        for (Double value : new Double[] {x, y, z}) {
            if (value != null && !Double.isFinite(value)) {
                throw new IllegalArgumentException("camera position must be finite");
            }
        }
        for (Float value : new Float[] {yaw, pitch, roll}) {
            if (value != null && !Float.isFinite(value)) {
                throw new IllegalArgumentException("camera angle must be finite");
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public void writeTo(FriendlyByteBuf buffer) {
        writeOptionalDouble(buffer, this.x);
        writeOptionalDouble(buffer, this.y);
        writeOptionalDouble(buffer, this.z);
        writeOptionalFloat(buffer, this.yaw);
        writeOptionalFloat(buffer, this.pitch);
        writeOptionalFloat(buffer, this.roll);
        buffer.writeLong(this.durationMillis);
        buffer.writeVarInt(this.coordinateType.ordinal());
    }

    @NeedHumanReview
    @PureAiGenerated
    public static CameraPath readFrom(FriendlyByteBuf buffer) {
        Double x = readOptionalDouble(buffer);
        Double y = readOptionalDouble(buffer);
        Double z = readOptionalDouble(buffer);
        Float yaw = readOptionalFloat(buffer);
        Float pitch = readOptionalFloat(buffer);
        Float roll = readOptionalFloat(buffer);
        long durationMillis = buffer.readLong();
        int ordinal = buffer.readVarInt();
        CoordinateType[] values = CoordinateType.values();
        CoordinateType coordinateType = ordinal >= 0 && ordinal < values.length
                ? values[ordinal] : CoordinateType.WORLD_SPACE;
        return new CameraPath(x, y, z, yaw, pitch, roll, durationMillis, coordinateType);
    }

    private static void writeOptionalDouble(FriendlyByteBuf buffer, @Nullable Double value) {
        buffer.writeBoolean(value != null);
        if (value != null) {
            buffer.writeDouble(value);
        }
    }

    private static void writeOptionalFloat(FriendlyByteBuf buffer, @Nullable Float value) {
        buffer.writeBoolean(value != null);
        if (value != null) {
            buffer.writeFloat(value);
        }
    }

    private static @Nullable Double readOptionalDouble(FriendlyByteBuf buffer) {
        return buffer.readBoolean() ? buffer.readDouble() : null;
    }

    private static @Nullable Float readOptionalFloat(FriendlyByteBuf buffer) {
        return buffer.readBoolean() ? buffer.readFloat() : null;
    }
}
