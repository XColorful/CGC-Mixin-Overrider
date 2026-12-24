package dev.xcolorful.cgcmixin.overrider.core.paint;

import dev.xcolorful.customgun.core.util.NetworkUtils;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

/**
 * F20 涂装更新负载（对应上游 {@code PaintUpdate}，protocol record type 3）。
 * <p>
 * 上游把该负载嵌入 TaCZ 的 {@code C2SRaw} 有序通道（type=3，protocolVersion=2）；
 * CGC 复用自身 {@code INetworkAdapter}，由专属消息 ID 1030 承载同一字节布局。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F20 涂装系统：涂装更新协议 record（type 3 / protocol v2）"})
public record PaintUpdate(int slot, String gunUuid, ResourceLocation moduleLocation, PaintState state) {

    public static final int TYPE_PAINT_UPDATE = 3;
    public static final int PROTOCOL_VERSION = 2;
    public static final int MAX_BYTES = 100000;
    public static final int MAX_ID_CHARS = 32767;
    public static final int MAX_UUID_CHARS = 64;

    public PaintUpdate {
        if (slot < 0
                || slot > 8
                || gunUuid == null
                || gunUuid.isEmpty()
                || gunUuid.length() > MAX_UUID_CHARS
                || moduleLocation == null
                || moduleLocation.toString().length() > MAX_ID_CHARS
                || state == null) {
            throw new IllegalArgumentException("Paint target");
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public byte[] encode() {
        FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
        try {
            buffer.writeByte(PROTOCOL_VERSION);
            buffer.writeByte(this.slot);
            buffer.writeUtf(this.gunUuid, MAX_UUID_CHARS);
            NetworkUtils.writeResourceLocation(buffer, this.moduleLocation);
            for (int q : this.state.values()) {
                buffer.writeInt(q);
            }
            byte[] bytes = new byte[buffer.readableBytes()];
            buffer.readBytes(bytes);
            return bytes;
        } finally {
            buffer.release();
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static PaintUpdate decode(byte[] bytes) {
        if (bytes == null
                || bytes.length < PaintState.SIZE * Integer.BYTES + 4
                || bytes.length > MAX_BYTES) {
            return null;
        }
        FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.wrappedBuffer(bytes));
        try {
            if (buffer.readUnsignedByte() != PROTOCOL_VERSION) {
                return null;
            }
            int slot = buffer.readUnsignedByte();
            String uuid = buffer.readUtf(MAX_UUID_CHARS);
            var module = NetworkUtils.readResourceLocation(buffer);
            if (buffer.readableBytes() != PaintState.SIZE * Integer.BYTES) {
                return null;
            }
            int[] q = new int[PaintState.SIZE];
            for (int i = 0; i < q.length; i++) {
                q[i] = buffer.readInt();
            }
            return new PaintUpdate(slot, uuid, module, new PaintState(q));
        } catch (RuntimeException malformed) {
            return null;
        } finally {
            buffer.release();
        }
    }
}
