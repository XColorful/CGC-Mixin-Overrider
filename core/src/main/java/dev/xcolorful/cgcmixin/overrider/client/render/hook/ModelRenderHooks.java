package dev.xcolorful.cgcmixin.overrider.client.render.hook;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.xcolorful.cgcmixin.overrider.CgcmOverrider;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.api.model.bedrock.IBedrockCube;
import dev.xcolorful.customgun.client.model.ModelObject;
import dev.xcolorful.customgun.client.model.bedrock.BedrockPart;
import dev.xcolorful.customgun.client.model.bedrock.BedrockPolygon;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * F26 模型渲染扩展钩子：面向枪械 / 配件 / 弹药 / 动画模型、基岩部件、立方体与多边形提供
 * 可注册的渲染前后回调，供扩展模组与 F20 / F23 / F32 等后续渲染功能联动。
 * <p>
 * 模型钩子按运行时的 {@link ModelObject} 子类匹配（{@code GunModelObject}、
 * {@code AttachmentModelObject}、{@code AmmoModelObject}、{@code AnimatedModelObject}、
 * {@code ModelObject} 等）；部件钩子按 {@link BedrockPart} 子类匹配（含
 * {@code FunctionalBedrockPart}）；立方体钩子按 {@link IBedrockCube} 子类匹配
 * （{@code BedrockCubeBox} / {@code BedrockCubePerFace}）；多边形钩子接收所有
 * {@link BedrockPolygon}。第一人称与 LOD 通过模型钩子的对应阶段回调通知。
 * <p>
 * 所有回调都在客户端渲染线程调用；回调抛出的异常会被捕获并只记录一次警告，避免影响主渲染。
 * 注意：模型/部件钩子在静态烘焙路径中会在状态段与几何段分别触发对应阶段回调，
 * 修改节点状态的回调应保持幂等，或只在对应阶段处理。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F26 模型渲染兼容钩子：为扩展模组与 F20/F23/F32 预留渲染联动入口"})
public final class ModelRenderHooks {

    /**
     * 模型级渲染回调；返回 {@code true} 时取消本次原始模型渲染（仅即时入口生效）。
     */
    @NeedHumanReview
    @PureAiGenerated
    public interface ModelRenderHook<T extends ModelObject> {
        @NeedHumanReview
        @PureAiGenerated
        default boolean beforeModelRender(T model,
                                          PoseStack poseStack,
                                          ItemDisplayContext transformType,
                                          int light, int overlay) {
            return false;
        }

        @NeedHumanReview
        @PureAiGenerated
        default void afterModelRender(T model,
                                      PoseStack poseStack,
                                      ItemDisplayContext transformType,
                                      int light, int overlay) {
        }

        @NeedHumanReview
        @PureAiGenerated
        default void beforeFirstPersonRender(T model,
                                             ItemStack itemStack,
                                             PoseStack poseStack,
                                             ItemDisplayContext transformType,
                                             int light, int overlay) {
        }

        @NeedHumanReview
        @PureAiGenerated
        default void afterFirstPersonRender(T model,
                                            ItemStack itemStack,
                                            PoseStack poseStack,
                                            ItemDisplayContext transformType,
                                            int light, int overlay) {
        }

        @NeedHumanReview
        @PureAiGenerated
        default void beforeLodRender(T model,
                                     ItemStack itemStack,
                                     PoseStack poseStack,
                                     ItemDisplayContext transformType,
                                     int light, int overlay) {
        }

        @NeedHumanReview
        @PureAiGenerated
        default void afterLodRender(T model,
                                    ItemStack itemStack,
                                    PoseStack poseStack,
                                    ItemDisplayContext transformType,
                                    int light, int overlay) {
        }
    }

    /**
     * 部件级渲染回调；返回 {@code true} 时取消本次即时部件渲染。
     */
    @NeedHumanReview
    @PureAiGenerated
    public interface PartRenderHook<T extends BedrockPart> {
        @NeedHumanReview
        @PureAiGenerated
        default boolean beforePartRender(T part,
                                         PoseStack poseStack,
                                         ItemDisplayContext transformType,
                                         int light, int overlay) {
            return false;
        }

        @NeedHumanReview
        @PureAiGenerated
        default void afterPartRender(T part,
                                     PoseStack poseStack,
                                     ItemDisplayContext transformType,
                                     int light, int overlay) {
        }

        @NeedHumanReview
        @PureAiGenerated
        default void beforePartStatus(T part,
                                      PoseStack poseStack,
                                      ItemDisplayContext transformType,
                                      int light, int overlay) {
        }

        @NeedHumanReview
        @PureAiGenerated
        default void afterPartStatus(T part,
                                     PoseStack poseStack,
                                     ItemDisplayContext transformType,
                                     int light, int overlay) {
        }

        @NeedHumanReview
        @PureAiGenerated
        default void beforePartGeometry(T part,
                                        PoseStack poseStack,
                                        ItemDisplayContext transformType,
                                        int light, int overlay) {
        }

        @NeedHumanReview
        @PureAiGenerated
        default void afterPartGeometry(T part,
                                       PoseStack poseStack,
                                       ItemDisplayContext transformType,
                                       int light, int overlay) {
        }
    }

    /**
     * 立方体级渲染回调（{@code BedrockCubeBox} / {@code BedrockCubePerFace}）。
     */
    @NeedHumanReview
    @PureAiGenerated
    public interface CubeRenderHook<T extends IBedrockCube> {
        @NeedHumanReview
        @PureAiGenerated
        default void beforeCubeRender(T cube,
                                      PoseStack.Pose pose,
                                      int light, int overlay) {
        }

        @NeedHumanReview
        @PureAiGenerated
        default void afterCubeRender(T cube,
                                     PoseStack.Pose pose,
                                     int light, int overlay) {
        }
    }

    /**
     * 多边形面渲染回调（{@code BedrockPolygon}）。
     */
    @NeedHumanReview
    @PureAiGenerated
    public interface PolygonRenderHook {
        @NeedHumanReview
        @PureAiGenerated
        default void beforePolygonRender(BedrockPolygon polygon,
                                         PoseStack.Pose pose,
                                         int light, int overlay) {
        }

        @NeedHumanReview
        @PureAiGenerated
        default void afterPolygonRender(BedrockPolygon polygon,
                                        PoseStack.Pose pose,
                                        int light, int overlay) {
        }
    }

    private record TypedHook<T>(Class<? extends T> type, Object hook) {
    }

    private static final List<TypedHook<ModelObject>> MODEL_HOOKS = new CopyOnWriteArrayList<>();
    private static final List<TypedHook<BedrockPart>> PART_HOOKS = new CopyOnWriteArrayList<>();
    private static final List<TypedHook<IBedrockCube>> CUBE_HOOKS = new CopyOnWriteArrayList<>();
    private static final List<PolygonRenderHook> POLYGON_HOOKS = new CopyOnWriteArrayList<>();
    private static final Set<Object> WARNED_HOOKS =
            Collections.synchronizedSet(Collections.newSetFromMap(new IdentityHashMap<>()));

    private ModelRenderHooks() {
    }

    @NeedHumanReview
    @PureAiGenerated
    @SuppressWarnings("unchecked")
    public static <T extends ModelObject> void registerModelHook(Class<T> type, ModelRenderHook<? super T> hook) {
        MODEL_HOOKS.add(new TypedHook<>((Class<? extends ModelObject>) type, hook));
    }

    @NeedHumanReview
    @PureAiGenerated
    @SuppressWarnings("unchecked")
    public static <T extends BedrockPart> void registerPartHook(Class<T> type, PartRenderHook<? super T> hook) {
        PART_HOOKS.add(new TypedHook<>((Class<? extends BedrockPart>) type, hook));
    }

    @NeedHumanReview
    @PureAiGenerated
    @SuppressWarnings("unchecked")
    public static <T extends IBedrockCube> void registerCubeHook(Class<T> type, CubeRenderHook<? super T> hook) {
        CUBE_HOOKS.add(new TypedHook<>((Class<? extends IBedrockCube>) type, hook));
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void registerPolygonHook(PolygonRenderHook hook) {
        POLYGON_HOOKS.add(hook);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean unregisterModelHook(ModelRenderHook<?> hook) {
        return MODEL_HOOKS.removeIf(entry -> entry.hook() == hook);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean unregisterPartHook(PartRenderHook<?> hook) {
        return PART_HOOKS.removeIf(entry -> entry.hook() == hook);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean unregisterCubeHook(CubeRenderHook<?> hook) {
        return CUBE_HOOKS.removeIf(entry -> entry.hook() == hook);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean unregisterPolygonHook(PolygonRenderHook hook) {
        return POLYGON_HOOKS.removeIf(entry -> entry == hook);
    }

    // --------Model dispatch--------

    @NeedHumanReview
    @PureAiGenerated
    @SuppressWarnings("unchecked")
    public static boolean dispatchModelRenderBefore(ModelObject model,
                                                    PoseStack poseStack,
                                                    ItemDisplayContext transformType,
                                                    int light, int overlay) {
        boolean cancel = false;
        for (TypedHook<ModelObject> entry : MODEL_HOOKS) {
            if (!entry.type().isInstance(model)) {
                continue;
            }
            ModelRenderHook<ModelObject> hook = (ModelRenderHook<ModelObject>) entry.hook();
            try {
                cancel |= hook.beforeModelRender(model, poseStack, transformType, light, overlay);
            } catch (RuntimeException error) {
                warnHook(hook, error);
            }
        }
        return cancel;
    }

    @NeedHumanReview
    @PureAiGenerated
    @SuppressWarnings("unchecked")
    public static void dispatchModelRenderAfter(ModelObject model,
                                                PoseStack poseStack,
                                                ItemDisplayContext transformType,
                                                int light, int overlay) {
        for (TypedHook<ModelObject> entry : MODEL_HOOKS) {
            if (!entry.type().isInstance(model)) {
                continue;
            }
            ModelRenderHook<ModelObject> hook = (ModelRenderHook<ModelObject>) entry.hook();
            try {
                hook.afterModelRender(model, poseStack, transformType, light, overlay);
            } catch (RuntimeException error) {
                warnHook(hook, error);
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @SuppressWarnings("unchecked")
    public static void dispatchFirstPersonRenderBefore(ModelObject model,
                                                       ItemStack itemStack,
                                                       PoseStack poseStack,
                                                       ItemDisplayContext transformType,
                                                       int light, int overlay) {
        for (TypedHook<ModelObject> entry : MODEL_HOOKS) {
            if (!entry.type().isInstance(model)) {
                continue;
            }
            ModelRenderHook<ModelObject> hook = (ModelRenderHook<ModelObject>) entry.hook();
            try {
                hook.beforeFirstPersonRender(model, itemStack, poseStack, transformType, light, overlay);
            } catch (RuntimeException error) {
                warnHook(hook, error);
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @SuppressWarnings("unchecked")
    public static void dispatchFirstPersonRenderAfter(ModelObject model,
                                                      ItemStack itemStack,
                                                      PoseStack poseStack,
                                                      ItemDisplayContext transformType,
                                                      int light, int overlay) {
        for (TypedHook<ModelObject> entry : MODEL_HOOKS) {
            if (!entry.type().isInstance(model)) {
                continue;
            }
            ModelRenderHook<ModelObject> hook = (ModelRenderHook<ModelObject>) entry.hook();
            try {
                hook.afterFirstPersonRender(model, itemStack, poseStack, transformType, light, overlay);
            } catch (RuntimeException error) {
                warnHook(hook, error);
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @SuppressWarnings("unchecked")
    public static void dispatchLodRenderBefore(ModelObject model,
                                               ItemStack itemStack,
                                               PoseStack poseStack,
                                               ItemDisplayContext transformType,
                                               int light, int overlay) {
        for (TypedHook<ModelObject> entry : MODEL_HOOKS) {
            if (!entry.type().isInstance(model)) {
                continue;
            }
            ModelRenderHook<ModelObject> hook = (ModelRenderHook<ModelObject>) entry.hook();
            try {
                hook.beforeLodRender(model, itemStack, poseStack, transformType, light, overlay);
            } catch (RuntimeException error) {
                warnHook(hook, error);
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @SuppressWarnings("unchecked")
    public static void dispatchLodRenderAfter(ModelObject model,
                                              ItemStack itemStack,
                                              PoseStack poseStack,
                                              ItemDisplayContext transformType,
                                              int light, int overlay) {
        for (TypedHook<ModelObject> entry : MODEL_HOOKS) {
            if (!entry.type().isInstance(model)) {
                continue;
            }
            ModelRenderHook<ModelObject> hook = (ModelRenderHook<ModelObject>) entry.hook();
            try {
                hook.afterLodRender(model, itemStack, poseStack, transformType, light, overlay);
            } catch (RuntimeException error) {
                warnHook(hook, error);
            }
        }
    }

    // --------Part dispatch--------

    @NeedHumanReview
    @PureAiGenerated
    @SuppressWarnings("unchecked")
    public static boolean dispatchPartRenderBefore(BedrockPart part,
                                                   PoseStack poseStack,
                                                   ItemDisplayContext transformType,
                                                   int light, int overlay) {
        boolean cancel = false;
        for (TypedHook<BedrockPart> entry : PART_HOOKS) {
            if (!entry.type().isInstance(part)) {
                continue;
            }
            PartRenderHook<BedrockPart> hook = (PartRenderHook<BedrockPart>) entry.hook();
            try {
                cancel |= hook.beforePartRender(part, poseStack, transformType, light, overlay);
            } catch (RuntimeException error) {
                warnHook(hook, error);
            }
        }
        return cancel;
    }

    @NeedHumanReview
    @PureAiGenerated
    @SuppressWarnings("unchecked")
    public static void dispatchPartRenderAfter(BedrockPart part,
                                               PoseStack poseStack,
                                               ItemDisplayContext transformType,
                                               int light, int overlay) {
        for (TypedHook<BedrockPart> entry : PART_HOOKS) {
            if (!entry.type().isInstance(part)) {
                continue;
            }
            PartRenderHook<BedrockPart> hook = (PartRenderHook<BedrockPart>) entry.hook();
            try {
                hook.afterPartRender(part, poseStack, transformType, light, overlay);
            } catch (RuntimeException error) {
                warnHook(hook, error);
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @SuppressWarnings("unchecked")
    public static void dispatchPartStatusBefore(BedrockPart part,
                                                PoseStack poseStack,
                                                ItemDisplayContext transformType,
                                                int light, int overlay) {
        for (TypedHook<BedrockPart> entry : PART_HOOKS) {
            if (!entry.type().isInstance(part)) {
                continue;
            }
            PartRenderHook<BedrockPart> hook = (PartRenderHook<BedrockPart>) entry.hook();
            try {
                hook.beforePartStatus(part, poseStack, transformType, light, overlay);
            } catch (RuntimeException error) {
                warnHook(hook, error);
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @SuppressWarnings("unchecked")
    public static void dispatchPartStatusAfter(BedrockPart part,
                                               PoseStack poseStack,
                                               ItemDisplayContext transformType,
                                               int light, int overlay) {
        for (TypedHook<BedrockPart> entry : PART_HOOKS) {
            if (!entry.type().isInstance(part)) {
                continue;
            }
            PartRenderHook<BedrockPart> hook = (PartRenderHook<BedrockPart>) entry.hook();
            try {
                hook.afterPartStatus(part, poseStack, transformType, light, overlay);
            } catch (RuntimeException error) {
                warnHook(hook, error);
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @SuppressWarnings("unchecked")
    public static void dispatchPartGeometryBefore(BedrockPart part,
                                                  PoseStack poseStack,
                                                  ItemDisplayContext transformType,
                                                  int light, int overlay) {
        for (TypedHook<BedrockPart> entry : PART_HOOKS) {
            if (!entry.type().isInstance(part)) {
                continue;
            }
            PartRenderHook<BedrockPart> hook = (PartRenderHook<BedrockPart>) entry.hook();
            try {
                hook.beforePartGeometry(part, poseStack, transformType, light, overlay);
            } catch (RuntimeException error) {
                warnHook(hook, error);
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @SuppressWarnings("unchecked")
    public static void dispatchPartGeometryAfter(BedrockPart part,
                                                 PoseStack poseStack,
                                                 ItemDisplayContext transformType,
                                                 int light, int overlay) {
        for (TypedHook<BedrockPart> entry : PART_HOOKS) {
            if (!entry.type().isInstance(part)) {
                continue;
            }
            PartRenderHook<BedrockPart> hook = (PartRenderHook<BedrockPart>) entry.hook();
            try {
                hook.afterPartGeometry(part, poseStack, transformType, light, overlay);
            } catch (RuntimeException error) {
                warnHook(hook, error);
            }
        }
    }

    // --------Cube / polygon dispatch--------

    @NeedHumanReview
    @PureAiGenerated
    @SuppressWarnings("unchecked")
    public static void dispatchCubeRenderBefore(IBedrockCube cube,
                                                PoseStack.Pose pose,
                                                int light, int overlay) {
        for (TypedHook<IBedrockCube> entry : CUBE_HOOKS) {
            if (!entry.type().isInstance(cube)) {
                continue;
            }
            CubeRenderHook<IBedrockCube> hook = (CubeRenderHook<IBedrockCube>) entry.hook();
            try {
                hook.beforeCubeRender(cube, pose, light, overlay);
            } catch (RuntimeException error) {
                warnHook(hook, error);
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @SuppressWarnings("unchecked")
    public static void dispatchCubeRenderAfter(IBedrockCube cube,
                                               PoseStack.Pose pose,
                                               int light, int overlay) {
        for (TypedHook<IBedrockCube> entry : CUBE_HOOKS) {
            if (!entry.type().isInstance(cube)) {
                continue;
            }
            CubeRenderHook<IBedrockCube> hook = (CubeRenderHook<IBedrockCube>) entry.hook();
            try {
                hook.afterCubeRender(cube, pose, light, overlay);
            } catch (RuntimeException error) {
                warnHook(hook, error);
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void dispatchPolygonRenderBefore(BedrockPolygon polygon,
                                                   PoseStack.Pose pose,
                                                   int light, int overlay) {
        for (PolygonRenderHook hook : POLYGON_HOOKS) {
            try {
                hook.beforePolygonRender(polygon, pose, light, overlay);
            } catch (RuntimeException error) {
                warnHook(hook, error);
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void dispatchPolygonRenderAfter(BedrockPolygon polygon,
                                                  PoseStack.Pose pose,
                                                  int light, int overlay) {
        for (PolygonRenderHook hook : POLYGON_HOOKS) {
            try {
                hook.afterPolygonRender(polygon, pose, light, overlay);
            } catch (RuntimeException error) {
                warnHook(hook, error);
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void warnHook(Object hook, RuntimeException error) {
        if (WARNED_HOOKS.add(hook)) {
            CgcmOverrider.LOGGER.warn("[cgcmoverrider] Model render hook {} failed: {}",
                    hook.getClass().getName(), error.toString());
        }
    }
}
