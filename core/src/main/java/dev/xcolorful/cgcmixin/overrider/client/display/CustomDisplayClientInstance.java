package dev.xcolorful.cgcmixin.overrider.client.display;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.display.CustomDisplayEntity;
import dev.xcolorful.customgun.client.animation.AnimationHelper;
import dev.xcolorful.customgun.client.animation.controller.AnimController;
import dev.xcolorful.customgun.client.api.animation.AnimationPlayType;
import dev.xcolorful.customgun.client.api.resource.ClientResourceApi;
import dev.xcolorful.customgun.client.model.GunModelObject;
import dev.xcolorful.customgun.client.resource.assets.animation.BedrockAnimation;
import dev.xcolorful.customgun.client.resource.assets.model.BedrockModel;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * F18 客户端展示实体渲染实例（对应上游 {@code client/entity/CustomDisplayInstance}）。
 * <p>
 * 复用 CGC 的 {@link ClientResourceApi#getBedrockModel(ResourceLocation)} 与
 * {@link GunModelObject}（{@code AnimatedModelObject} 公开工厂）承载基岩模型与动画控制器；
 * 贴图直接使用同步的 {@code textureID}。模型不存在时由渲染器退化为线框包围盒。
 */
@NeedHumanReview
@PureAiGenerated
public final class CustomDisplayClientInstance {

    private final String modelId;
    private final String textureId;
    private final String animationId;
    private final @Nullable ResourceLocation textureLocation;
    private final @Nullable GunModelObject model;
    private final @Nullable AnimController controller;
    private final int animationDelay;
    private final @Nullable String animationName;
    private final @Nullable String deathAnimationName;
    private boolean animationPlayed;
    private boolean deathAnimationPlayed;

    private CustomDisplayClientInstance(String modelId, String textureId, String animationId,
                                        @Nullable ResourceLocation textureLocation, @Nullable GunModelObject model,
                                        @Nullable AnimController controller, int animationDelay,
                                        @Nullable String animationName, @Nullable String deathAnimationName) {
        this.modelId = modelId;
        this.textureId = textureId;
        this.animationId = animationId;
        this.textureLocation = textureLocation;
        this.model = model;
        this.controller = controller;
        this.animationDelay = animationDelay;
        this.animationName = animationName;
        this.deathAnimationName = deathAnimationName;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable CustomDisplayClientInstance create(CompoundTag data) {
        if (!data.contains(CustomDisplayEntity.KEY_MODEL_ID) || !data.contains(CustomDisplayEntity.KEY_TEXTURE_ID)) {
            return null;
        }
        String modelId = data.getString(CustomDisplayEntity.KEY_MODEL_ID);
        String textureId = data.getString(CustomDisplayEntity.KEY_TEXTURE_ID);
        String animationId = data.getString(CustomDisplayEntity.KEY_ANIMATION_ID);
        int animationDelay = data.getInt(CustomDisplayEntity.KEY_ANIMATION_DELAY);
        String animationName = data.getString(CustomDisplayEntity.KEY_ANIMATION_NAME);
        String deathAnimationName = data.contains(CustomDisplayEntity.KEY_DEATH_ANIMATION_NAME)
                ? data.getString(CustomDisplayEntity.KEY_DEATH_ANIMATION_NAME) : null;

        ResourceLocation textureLocation = ResourceLocation.tryParse(textureId);
        GunModelObject model = null;
        AnimController controller = null;
        try {
            ResourceLocation modelLocation = ResourceLocation.tryParse(modelId);
            if (modelLocation != null) {
                BedrockModel bedrockModel = ClientResourceApi.getBedrockModel(modelLocation);
                if (bedrockModel != null) {
                    model = GunModelObject.fromPojo(bedrockModel);
                }
            }
            if (model != null && !animationId.isEmpty()) {
                ResourceLocation animationLocation = ResourceLocation.tryParse(animationId);
                BedrockAnimation animation = animationLocation == null
                        ? null : ClientResourceApi.getBedrockAnimation(animationLocation);
                if (animation != null) {
                    controller = AnimationHelper.createControllerFromBedrock(animation, model);
                }
            }
        } catch (RuntimeException error) {
            model = null;
            controller = null;
        }
        return new CustomDisplayClientInstance(modelId, textureId, animationId, textureLocation,
                model, controller, animationDelay,
                animationName.isEmpty() ? null : animationName,
                deathAnimationName == null || deathAnimationName.isEmpty() ? null : deathAnimationName);
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean matches(CompoundTag data) {
        return this.modelId.equals(data.getString(CustomDisplayEntity.KEY_MODEL_ID))
                && this.textureId.equals(data.getString(CustomDisplayEntity.KEY_TEXTURE_ID))
                && this.animationId.equals(data.getString(CustomDisplayEntity.KEY_ANIMATION_ID));
    }

    @NeedHumanReview
    @PureAiGenerated
    public void tick(CustomDisplayEntity entity) {
        if (this.deathAnimationPlayed || this.animationPlayed) {
            return;
        }
        if (entity.tickCount >= this.animationDelay) {
            this.animationPlayed = true;
            if (this.controller != null && this.animationName != null) {
                this.controller.runAnimation(0, this.animationName, AnimationPlayType.PLAY_ONCE_HOLD, 0.0f);
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public void onDeath() {
        if (this.deathAnimationPlayed) {
            return;
        }
        this.deathAnimationPlayed = true;
        if (this.controller != null && this.deathAnimationName != null) {
            this.controller.runAnimation(0, this.deathAnimationName, AnimationPlayType.PLAY_ONCE_HOLD, 0.0f);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable GunModelObject getModel() {
        return this.model;
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable AnimController getController() {
        return this.controller;
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable ResourceLocation getTextureLocation() {
        return this.textureLocation;
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable ResourceLocation getTextureForEntity() {
        return this.textureLocation;
    }
}
