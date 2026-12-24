package dev.xcolorful.cgcmixin.overrider.core.extras;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import dev.xcolorful.cgcmixin.overrider.CgcmOverrider;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.resource.data.data.AttachmentData;
import dev.xcolorful.customgun.core.resource.data.data.GunData;
import dev.xcolorful.customgun.core.resource.data.data.gun._BulletData;
import dev.xcolorful.customgun.core.resource.data.index.AmmoIndex;
import dev.xcolorful.customgun.core.resource.data.index.AttachmentIndex;
import dev.xcolorful.customgun.core.resource.data.index.GunIndex;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.Set;

/**
 * CGC {@code ResourcePojo} 自定义字段的解析帧与 JSON 读写桥接。
 * <p>
 * CGC 的流式反序列化在静态 {@code PARSER} 实例上调用 {@code readCustomKey}，而不是在新创建的
 * Pojo 上调用；因此这里用线程局部栈按解析顺序暂存自定义字段，并在具体类型的
 * {@code fromJsonReader} 返回时再挂载到真正的 Pojo 上，同时避免并发解析互相污染。
 */
@NeedHumanReview
@PureAiGenerated
public final class ExtrasCapture {

    public static final String EXTRAS_KEY = "extras";

    private static final Set<String> INDEX_METADATA_KEYS = Set.of(
            "misc",
            "preview",
            "preview_scale",
            "preview_offset_x",
            "preview_offset_y",
            "preview_offset_z",
            "preview_title",
            "preview_detail",
            "tooltip_hide_flags"
    );

    private static final ThreadLocal<Deque<Frame>> FRAMES = ThreadLocal.withInitial(ArrayDeque::new);

    private ExtrasCapture() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void push(ExtrasKind kind) {
        FRAMES.get().push(new Frame(kind));
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void completeGun(Object pojo) {
        Frame frame = popFrame();
        if (frame == null || frame.kind != ExtrasKind.GUN || frame.extrasJson == null) {
            return;
        }
        if (pojo instanceof PojoExtrasHolder holder) {
            holder.setOverriderGunExtras(GunExtraHolder.parse(frame.extrasJson, "gun.extras"));
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void completeAttachment(Object pojo) {
        Frame frame = popFrame();
        if (frame == null || frame.kind != ExtrasKind.ATTACHMENT || frame.extrasJson == null) {
            return;
        }
        if (pojo instanceof PojoExtrasHolder holder) {
            holder.setOverriderAttachmentExtras(AttachmentExtraHolder.parse(frame.extrasJson, "attachment.extras"));
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void completeBullet(Object pojo) {
        Frame frame = popFrame();
        if (frame == null || frame.kind != ExtrasKind.BULLET || frame.extrasJson == null) {
            return;
        }
        if (pojo instanceof PojoExtrasHolder holder) {
            holder.setOverriderBulletExtras(BulletExtraHolder.parse(frame.extrasJson, "bullet.extras"));
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void completeIndex(Object pojo, float defaultPreviewScale, String context) {
        Frame frame = popFrame();
        if (frame == null || !isIndexKind(frame.kind) || frame.indexMetadataJson == null) {
            return;
        }
        if (pojo instanceof PojoExtrasHolder holder) {
            holder.setOverriderIndexExtras(IndexExtraHolder.parse(frame.indexMetadataJson, defaultPreviewScale, context));
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean captureCustomKey(Object owner, String key, JsonReader reader) throws IOException {
        Frame frame = FRAMES.get().peek();
        if (frame == null || !matches(frame.kind, owner)) {
            return false;
        }
        if (EXTRAS_KEY.equals(key) && isDataKind(frame.kind)) {
            JsonElement element = JsonParser.parseReader(reader);
            if (element.isJsonObject()) {
                frame.extrasJson = element.getAsJsonObject();
            } else {
                CgcmOverrider.LOGGER.warn("[cgcmoverrider] Malformed extras field '{}': expected object, got {}",
                        contextPath(frame.kind), element);
            }
            return true;
        }
        if (isIndexKind(frame.kind) && INDEX_METADATA_KEYS.contains(key)) {
            JsonElement element = JsonParser.parseReader(reader);
            if (frame.indexMetadataJson == null) {
                frame.indexMetadataJson = new JsonObject();
            }
            frame.indexMetadataJson.add(key, element);
            return true;
        }
        return false;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void writeCustomValue(Object owner, JsonWriter writer) {
        if (!(owner instanceof PojoExtrasHolder holder)) {
            return;
        }
        try {
            if (owner instanceof GunData) {
                GunExtraHolder extras = holder.getOverriderGunExtras();
                writeExtras(writer, extras == null ? null : extras.rawJson());
            } else if (owner instanceof AttachmentData) {
                AttachmentExtraHolder extras = holder.getOverriderAttachmentExtras();
                writeExtras(writer, extras == null ? null : extras.rawJson());
            } else if (owner instanceof _BulletData) {
                BulletExtraHolder extras = holder.getOverriderBulletExtras();
                writeExtras(writer, extras == null ? null : extras.rawJson());
            }
            if (owner instanceof GunIndex || owner instanceof AttachmentIndex || owner instanceof AmmoIndex) {
                IndexExtraHolder extras = holder.getOverriderIndexExtras();
                if (extras == null) {
                    return;
                }
                for (Map.Entry<String, JsonElement> entry : extras.rawJson().entrySet()) {
                    writer.name(entry.getKey()).jsonValue(entry.getValue().toString());
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void copyExtras(Object from, Object to) {
        if (!(from instanceof PojoExtrasHolder source) || !(to instanceof PojoExtrasHolder target)) {
            return;
        }
        target.setOverriderGunExtras(source.getOverriderGunExtras());
        target.setOverriderAttachmentExtras(source.getOverriderAttachmentExtras());
        target.setOverriderBulletExtras(source.getOverriderBulletExtras());
        target.setOverriderIndexExtras(source.getOverriderIndexExtras());
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void writeExtras(JsonWriter writer, @Nullable JsonObject rawJson) throws IOException {
        if (rawJson != null) {
            writer.name(EXTRAS_KEY).jsonValue(rawJson.toString());
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static @Nullable Frame popFrame() {
        Deque<Frame> stack = FRAMES.get();
        Frame frame = stack.poll();
        if (frame == null) {
            FRAMES.remove();
            return null;
        }
        if (stack.isEmpty()) {
            FRAMES.remove();
        }
        return frame;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean matches(ExtrasKind kind, Object owner) {
        return switch (kind) {
            case GUN -> owner instanceof GunData;
            case ATTACHMENT -> owner instanceof AttachmentData;
            case BULLET -> owner instanceof _BulletData;
            case GUN_INDEX -> owner instanceof GunIndex;
            case ATTACHMENT_INDEX -> owner instanceof AttachmentIndex;
            case AMMO_INDEX -> owner instanceof AmmoIndex;
        };
    }

    @NeedHumanReview
    @PureAiGenerated
    private static String contextPath(ExtrasKind kind) {
        return switch (kind) {
            case GUN -> "gun.extras";
            case ATTACHMENT -> "attachment.extras";
            case BULLET -> "bullet.extras";
            case GUN_INDEX -> "gun_index.extras";
            case ATTACHMENT_INDEX -> "attachment_index.extras";
            case AMMO_INDEX -> "ammo_index.extras";
        };
    }

    /**
     * 单次 Pojo 反序列化期间暂存的自定义字段。
     */
    @NeedHumanReview
    @PureAiGenerated
    private static final class Frame {
        private final ExtrasKind kind;
        private @Nullable JsonObject extrasJson;
        private @Nullable JsonObject indexMetadataJson;

        private Frame(ExtrasKind kind) {
            this.kind = kind;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean isDataKind(@Nullable ExtrasKind kind) {
        return kind == ExtrasKind.GUN || kind == ExtrasKind.ATTACHMENT || kind == ExtrasKind.BULLET;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean isIndexKind(@Nullable ExtrasKind kind) {
        return kind == ExtrasKind.GUN_INDEX || kind == ExtrasKind.ATTACHMENT_INDEX || kind == ExtrasKind.AMMO_INDEX;
    }
}
