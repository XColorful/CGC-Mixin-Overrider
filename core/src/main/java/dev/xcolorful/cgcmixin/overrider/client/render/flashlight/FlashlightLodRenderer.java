package dev.xcolorful.cgcmixin.overrider.client.render.flashlight;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.model.ModelObject;
import dev.xcolorful.customgun.client.model.bedrock.BedrockPart;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * F22 手电筒定位节点解析（对应上游 {@code FlashlightLodRenderer} 的定位路径部分）。
 * <p>
 * CGC 的附件高模与低模均为 {@code AttachmentModelObject}，节点 {@code flashlight} 的父链
 * 在模型内即可求出；这里按模型实例缓存路径，低模走同一解析逻辑，不再需要上游的
 * high-model 矩阵缓存（CGC 低模直接在自身模型空间渲染）。
 */
@NeedHumanReview
@PureAiGenerated
public final class FlashlightLodRenderer {

    private static final Map<ModelObject, List<BedrockPart>> PATH_CACHE =
            Collections.synchronizedMap(new WeakHashMap<>());

    private FlashlightLodRenderer() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static List<BedrockPart> resolvePath(@Nullable ModelObject model) {
        if (model == null) {
            return List.of();
        }
        List<BedrockPart> cached = PATH_CACHE.get(model);
        if (cached != null) {
            return cached;
        }
        BedrockPart node = model.getNode("flashlight");
        List<BedrockPart> path = List.of();
        if (node != null) {
            ArrayList<BedrockPart> reversed = new ArrayList<>();
            Set<BedrockPart> visited = Collections.newSetFromMap(new IdentityHashMap<>());
            BedrockPart current = node;
            while (current != null && visited.add(current)) {
                reversed.add(current);
                current = current.getParent();
            }
            Collections.reverse(reversed);
            path = List.copyOf(reversed);
        }
        PATH_CACHE.put(model, path);
        return path;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void clearCache() {
        PATH_CACHE.clear();
    }
}
