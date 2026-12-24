package dev.xcolorful.cgcmixin.overrider.core.surface;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import org.jetbrains.annotations.Nullable;

import java.util.Set;

/**
 * F21 屏幕相机更新（对应上游 {@code SurfaceCameraUpdate}）。
 * <p>
 * 承载网络包/指令/技能动作的已求值可选字段；{@code null} 表示本次不修改该字段。
 * 资源 JSON 中的相机定义使用独立结构（{@code SurfaceConfig.Camera}），由客户端适配。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F21 屏幕画面系统：屏幕相机覆盖更新与字段校验"})
public record SurfaceCameraUpdate(
        @Nullable String space,
        @Nullable Integer anchor,
        @Nullable Double x,
        @Nullable Double y,
        @Nullable Double z,
        @Nullable Float yaw,
        @Nullable Float pitch,
        @Nullable Float roll,
        @Nullable Long durationMillis,
        @Nullable Float fov,
        @Nullable Float distance,
        @Nullable String vision,
        @Nullable Boolean shaders,
        @Nullable String bone
) {

    private static final Set<String> SPACES = Set.of("world", "player", "entity", "bone");
    private static final Set<String> VISIONS = Set.of("normal", "night", "thermal");

    public SurfaceCameraUpdate {
        if (space != null && !SPACES.contains(space)) {
            throw new IllegalArgumentException("Unknown surface camera space: " + space);
        }
        if ("bone".equals(space) && anchor != null
                || bone != null && (bone.isBlank() || space != null && !"bone".equals(space))) {
            throw new IllegalArgumentException("Bone cameras use the receiver's main-hand gun and a bone name");
        }
        if (vision != null && !VISIONS.contains(vision)) {
            throw new IllegalArgumentException("Unknown surface camera vision: " + vision);
        }
        if (anchor != null && anchor < -1 || durationMillis != null && durationMillis < 0L) {
            throw new IllegalArgumentException("Invalid camera anchor/duration");
        }
        for (Number value : new Number[]{x, y, z, yaw, pitch, roll, fov, distance}) {
            if (value != null && !Double.isFinite(value.doubleValue())) {
                throw new IllegalArgumentException("Camera values must be finite");
            }
        }
        if (fov != null && (fov <= 1.0f || fov >= 179.0f)
                || distance != null && (distance < 16.0f || distance > 512.0f)) {
            throw new IllegalArgumentException("Invalid camera FOV/distance");
        }
        if (bone != null && bone.length() > 128) {
            throw new IllegalArgumentException("Surface camera bone name is too long");
        }
    }

    public SurfaceCameraUpdate(@Nullable String space, @Nullable Integer anchor,
                               @Nullable Double x, @Nullable Double y, @Nullable Double z,
                               @Nullable Float yaw, @Nullable Float pitch, @Nullable Float roll,
                               @Nullable Long durationMillis, @Nullable Float fov,
                               @Nullable Float distance, @Nullable String vision,
                               @Nullable Boolean shaders) {
        this(space, anchor, x, y, z, yaw, pitch, roll, durationMillis, fov, distance, vision, shaders, null);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static <T> T value(T update, T previous) {
        return update == null ? previous : update;
    }

    /**
     * 将本次更新合并到既有覆盖上；空间切换时清理旧空间的锚点/骨骼。
     */
    @NeedHumanReview
    @PureAiGenerated
    public SurfaceCameraUpdate merge(@Nullable SurfaceCameraUpdate previous) {
        if (previous == null) {
            return this;
        }
        boolean spaceChanged = this.space != null && !this.space.equals(previous.space);
        Integer nextAnchor = spaceChanged ? this.anchor : value(this.anchor, previous.anchor);
        String nextBone = spaceChanged ? this.bone : value(this.bone, previous.bone);
        return new SurfaceCameraUpdate(
                value(this.space, previous.space),
                nextAnchor,
                value(this.x, previous.x),
                value(this.y, previous.y),
                value(this.z, previous.z),
                value(this.yaw, previous.yaw),
                value(this.pitch, previous.pitch),
                value(this.roll, previous.roll),
                this.durationMillis,
                value(this.fov, previous.fov),
                value(this.distance, previous.distance),
                value(this.vision, previous.vision),
                value(this.shaders, previous.shaders),
                nextBone);
    }
}
