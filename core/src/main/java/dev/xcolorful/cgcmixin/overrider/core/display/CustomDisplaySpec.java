package dev.xcolorful.cgcmixin.overrider.core.display;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * F18 自定义展示实体的生成参数（对应上游 {@code CustomDisplay} 动作字段）。
 * <p>
 * 服务端专属的 {@code viewers}/{@code onDeath} 不参与同步；客户端渲染所需参数通过实体
 * {@link net.minecraft.network.syncher.EntityDataSerializers#COMPOUND_TAG} 同步。
 * 环境音、Snowstorm 粒子等上游字段不在本记录内（F19 阻塞，参见 {@link CustomDisplayParticleHook}）。
 */
@NeedHumanReview
@PureAiGenerated
public record CustomDisplaySpec(
        String modelId,
        String textureId,
        @Nullable String animationId,
        @Nullable String animationName,
        int animationDelay,
        @Nullable String deathAnimationName,
        int life,
        float scale,
        boolean visible,
        @Nullable Float dimensionWidth,
        @Nullable Float dimensionHeight,
        @Nullable Double maxHealth,
        @Nullable List<String> immuneTable,
        boolean immuneExceptPlayer,
        @Nullable String entityName,
        @Nullable Predicate<ServerPlayer> viewers,
        @Nullable Consumer<CustomDisplayEntity> onDeath
) {

    public CustomDisplaySpec {
        if (modelId == null) {
            throw new IllegalArgumentException("modelId must not be null");
        }
        if (textureId == null) {
            throw new IllegalArgumentException("textureId must not be null");
        }
        if (!Float.isFinite(scale) || scale <= 0.0f) {
            throw new IllegalArgumentException("scale must be finite and > 0");
        }
        if (dimensionWidth != null && (!Float.isFinite(dimensionWidth) || dimensionWidth <= 0.0f)) {
            throw new IllegalArgumentException("dimensionWidth must be finite and > 0");
        }
        if (dimensionHeight != null && (!Float.isFinite(dimensionHeight) || dimensionHeight <= 0.0f)) {
            throw new IllegalArgumentException("dimensionHeight must be finite and > 0");
        }
        if (maxHealth != null && (!Double.isFinite(maxHealth) || maxHealth <= 0.0)) {
            throw new IllegalArgumentException("maxHealth must be finite and > 0");
        }
        immuneTable = immuneTable == null ? null : List.copyOf(immuneTable);
    }

    /**
     * 最小参数构造：仅指定模型、贴图与存在时长（tick，负数表示不自动消亡）。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static CustomDisplaySpec basic(String modelId, String textureId, int life) {
        return new CustomDisplaySpec(modelId, textureId, null, null, 0, null,
                life, 1.0f, true, null, null, null, null, false, null, null, null);
    }

    @NeedHumanReview
    @PureAiGenerated
    public CustomDisplaySpec withAnimation(@Nullable String animationId, @Nullable String animationName,
                                           int animationDelay, @Nullable String deathAnimationName) {
        return new CustomDisplaySpec(modelId, textureId, animationId, animationName, animationDelay,
                deathAnimationName, life, scale, visible, dimensionWidth, dimensionHeight, maxHealth,
                immuneTable, immuneExceptPlayer, entityName, viewers, onDeath);
    }

    @NeedHumanReview
    @PureAiGenerated
    public CustomDisplaySpec withVisibility(boolean visible, float scale) {
        return new CustomDisplaySpec(modelId, textureId, animationId, animationName, animationDelay,
                deathAnimationName, life, scale, visible, dimensionWidth, dimensionHeight, maxHealth,
                immuneTable, immuneExceptPlayer, entityName, viewers, onDeath);
    }
}
