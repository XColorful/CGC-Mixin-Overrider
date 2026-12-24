package dev.xcolorful.cgcmixin.overrider.client.animation;

import dev.xcolorful.cgcmixin.overrider.CgcmOverrider;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.api.animation.AnimationChannelType;
import dev.xcolorful.customgun.client.api.animation.listener.IAnimationListener;
import dev.xcolorful.customgun.client.api.model.bedrock.IBedrockRenderer;
import dev.xcolorful.customgun.client.model.AnimatedModelObject;
import dev.xcolorful.customgun.client.resource.assets.model.bedrock.geometry._Bone;
import org.jetbrains.annotations.Nullable;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * F26 模型位移监听覆盖（CGC 适配版，对应上游 {@code ModelTranslateListenerOverride}）。
 * <p>
 * CGC 已自带等价的 {@code ModelTranslateListener}，此覆盖类实现 CGC 的 {@link IAnimationListener}，
 * 保留相同的位移语义并额外允许通过 {@link #registerTransformer(TranslateTransformer)} 注入扩展变换。
 * 弹药模型在 CGC 中是无动画的 {@code AmmoModelObject}（不继承 {@code AnimatedModelObject}），
 * 上游面向弹药模型的监听器覆盖在 CGC 中没有对应目标，详见分支记录。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F26：CGC ModelTranslateListener 适配覆盖 + 扩展变换钩子"})
public final class ModelTranslateListenerOverride implements IAnimationListener {

    @NeedHumanReview
    @PureAiGenerated
    @FunctionalInterface
    public interface TranslateTransformer {
        /**
         * 在写入节点偏移前修改 {@code values}（长度 3，单位与动画通道一致）。
         */
        void transform(AnimatedModelObject model,
                       IBedrockRenderer renderer,
                       String nodeName,
                       float[] values,
                       boolean blend);
    }

    private static final List<TranslateTransformer> TRANSFORMERS = new CopyOnWriteArrayList<>();
    private static final Set<TranslateTransformer> WARNED = java.util.Collections.synchronizedSet(
            java.util.Collections.newSetFromMap(new IdentityHashMap<>()));

    private final AnimatedModelObject model;
    private final IBedrockRenderer renderer;
    private final String nodeName;
    private final @Nullable _Bone bone;

    public ModelTranslateListenerOverride(AnimatedModelObject model,
                                          IBedrockRenderer renderer,
                                          String nodeName) {
        this.model = model;
        this.renderer = renderer;
        this.nodeName = nodeName;
        if (model.getShouldRender().contains(renderer.getModelRenderer())) {
            this.bone = model.getIndexBones().get(nodeName);
        } else {
            this.bone = null;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void registerTransformer(TranslateTransformer transformer) {
        TRANSFORMERS.add(transformer);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean unregisterTransformer(TranslateTransformer transformer) {
        return TRANSFORMERS.removeIf(entry -> entry == transformer);
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public AnimationChannelType getType() {
        return AnimationChannelType.TRANSLATION;
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void update(float[] values, boolean blend) {
        if (values == null || values.length < 3) {
            return;
        }
        for (TranslateTransformer transformer : TRANSFORMERS) {
            try {
                transformer.transform(this.model, this.renderer, this.nodeName, values, blend);
            } catch (RuntimeException error) {
                if (WARNED.add(transformer)) {
                    CgcmOverrider.LOGGER.warn("[cgcmoverrider] Model translate transformer {} failed: {}",
                            transformer.getClass().getName(), error.toString());
                }
            }
        }
        if (blend) {
            this.renderer.addOffsetX(values[0]);
            this.renderer.addOffsetY(-values[1]);
            this.renderer.addOffsetZ(values[2]);
        } else {
            this.renderer.setOffsetX(values[0]);
            this.renderer.setOffsetY(-values[1]);
            this.renderer.setOffsetZ(values[2]);
        }
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public float[] initialValue() {
        float[] recover = new float[3];
        if (this.bone != null && this.bone.getPivot() != null) {
            float[] pivot = this.bone.getPivot();
            recover[0] = pivot[0] / 16.0f;
            recover[1] = -pivot[1] / 16.0f;
            recover[2] = pivot[2] / 16.0f;
        } else {
            recover[0] = this.renderer.getRotationPointX() / 16.0f;
            recover[1] = this.renderer.getRotationPointY() / 16.0f;
            recover[2] = this.renderer.getRotationPointZ() / 16.0f;
        }
        return recover;
    }
}
