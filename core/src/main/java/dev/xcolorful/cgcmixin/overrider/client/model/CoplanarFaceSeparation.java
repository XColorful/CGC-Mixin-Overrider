package dev.xcolorful.cgcmixin.overrider.client.model;

import dev.xcolorful.cgcmixin.overrider.CgcmOverrider;
import dev.xcolorful.cgcmixin.overrider.client.config.ClientConfig;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.resource.assets.model.BedrockModel;
import dev.xcolorful.customgun.client.resource.assets.model.bedrock._GeometryModel;
import dev.xcolorful.customgun.client.resource.assets.model.bedrock.geometry._Bone;
import dev.xcolorful.customgun.client.resource.assets.model.bedrock.geometry.bone._Cube;
import dev.xcolorful.customgun.client.resource.assets.model.bedrock.geometry.bone.cube._Uv;
import dev.xcolorful.customgun.client.resource.assets.model.bedrock.geometry.bone.cube.uv._FaceUv;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * F26 共面分离（CGC 适配版，对应上游 {@code CoplanarFaceSeparation}）：
 * 在 CGC 把共享 {@link BedrockModel} POJO 交给模型加载器前，对配置命名空间匹配的模型做一次面偏移。
 * <ul>
 *     <li>复用 F30 的 {@code coplanarFaceSeparation} 与 {@code coplanarFaceSeparationNamespaces} 配置；</li>
 *     <li>按每个盒子的体积分层，只向冲突面的外侧抬升对应面，避免 z-fighting；</li>
 *     <li>盒状 UV（整像素布局）在抬升跨过整数像素时跳过，避免贴图重映射；</li>
 *     <li>以弱引用记录已处理 POJO，资源重载/退出世界时清空标记。</li>
 * </ul>
 * 未做运行时验证。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"CGC 适配版：从上游 Arcana CoplanarFaceSeparation 迁移到 CGC BedrockModel / _Cube 结构"})
public final class CoplanarFaceSeparation {

    private static final Map<BedrockModel, Boolean> SEPARATED =
            Collections.synchronizedMap(new WeakHashMap<>());

    private static final Direction[] FACE_ORDER = {
            Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH
    };

    private CoplanarFaceSeparation() {
    }

    /**
     * 对通过 {@code ClientResourceApi.getBedrockModel} 取得的模型按命名空间与深度配置做一次共面分离。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void separateOnce(@Nullable ResourceLocation modelLocation, @Nullable BedrockModel pojo) {
        if (modelLocation == null || pojo == null) {
            return;
        }
        float step = (float) ClientConfig.getCoplanarFaceSeparation();
        if (step <= 0.0f) {
            return;
        }
        if (!isNamespaceEnabled(modelLocation)) {
            return;
        }

        synchronized (pojo) {
            if (SEPARATED.putIfAbsent(pojo, Boolean.TRUE) != null) {
                return;
            }
            try {
                separate(pojo, step);
            } catch (RuntimeException error) {
                SEPARATED.remove(pojo);
                CgcmOverrider.LOGGER.warn("[cgcmoverrider] Failed to separate coplanar faces for model {}: {}",
                        modelLocation, error.getMessage());
            }
        }
    }

    /**
     * 清空已处理标记；在客户端资源重载与退出世界时调用，使重载后的模型重新计算。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void clearCache() {
        SEPARATED.clear();
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean isNamespaceEnabled(ResourceLocation modelLocation) {
        String namespace = modelLocation.getNamespace();
        for (String allowed : ClientConfig.getCoplanarFaceSeparationNamespaces()) {
            if (namespace.equals(allowed)) {
                return true;
            }
        }
        return false;
    }

    @NeedHumanReview
    @PureAiGenerated
    static void separate(BedrockModel pojo, float step) {
        List<_GeometryModel> geometryModels = pojo.getGeometryModels();
        if (geometryModels == null || geometryModels.isEmpty()) {
            return;
        }
        // CGC 当前只加载第一个 geometryModel（见 _ModelLoader.loadNewModel），与其保持一致
        _GeometryModel geometryModel = geometryModels.get(0);
        if (geometryModel == null || geometryModel.getBones() == null) {
            return;
        }
        List<_Cube> cubes = new ArrayList<>();
        List<CoplanarFaceLayers.Box> boxes = new ArrayList<>();
        collect(geometryModel.getBones(), cubes, boxes);
        if (boxes.isEmpty()) {
            return;
        }
        int[][] lifts = CoplanarFaceLayers.lifts(boxes);
        for (int i = 0; i < lifts.length; i++) {
            for (int face = 0; face < 6; face++) {
                if (lifts[i][face] > 0) {
                    extend(cubes.get(i), face / 2, face % 2, lifts[i][face] * step);
                }
            }
        }
    }

    /**
     * 沿冲突面的自身轴向外移动该面，相邻面随之外扩，立方体保持闭合。
     * 坐标采用 CGC 的本地坐标系（Y 与 Bedrock 相反，最小 Y 面即 Bedrock 的顶面）。
     */
    @NeedHumanReview
    @PureAiGenerated
    static void extend(_Cube cube, int axis, int side, float amount) {
        float[] origin = cube.getOrigin();
        float[] size = cube.getSize();
        if (origin == null || size == null) {
            return;
        }
        float width = size[axis];
        // 盒状 UV 按整像素布局；抬升跨过整数会重映射贴图，此时跳过该面
        _Uv uv = cube.getUv();
        boolean boxUv = uv != null && uv.getUv() != null;
        if (boxUv && (int) (width + amount) != (int) width) {
            return;
        }
        size[axis] = width + amount;
        if (axis == 1 ? side == 1 : side == 0) {
            origin[axis] = origin[axis] - amount;
        }
    }

    /**
     * 按 CGC {@code _ModelLoader} 的坐标转换将 Box 转到模型空间：Y 绕 24 翻转，旋转按 Z、Y、X 顺序施加。
     */
    @NeedHumanReview
    @PureAiGenerated
    static void collect(List<_Bone> bones, List<_Cube> cubes, List<CoplanarFaceLayers.Box> boxes) {
        Map<String, _Bone> byName = new HashMap<>();
        for (_Bone bone : bones) {
            if (bone != null && bone.getName() != null) {
                byName.putIfAbsent(bone.getName(), bone);
            }
        }
        Map<_Bone, Matrix4f> matrices = new IdentityHashMap<>();
        // 同一个 cube 列表可能被多个骨骼复用；每个 cube 只分离一次
        Set<_Cube> seen = Collections.newSetFromMap(new IdentityHashMap<>());
        for (_Bone bone : bones) {
            if (bone == null || bone.getCubes() == null) {
                continue;
            }
            Matrix4f boneMatrix = matrix(bone, byName, matrices);
            float[] bonePivot = bone.getPivot();
            if (bonePivot == null) {
                bonePivot = new float[]{0.0f, 0.0f, 0.0f};
            }
            for (_Cube cube : bone.getCubes()) {
                if (cube == null || !seen.add(cube)) {
                    continue;
                }
                float[] origin = cube.getOrigin();
                float[] size = cube.getSize();
                if (origin == null || size == null) {
                    continue;
                }
                Matrix4f toModel = boneMatrix;
                float[] base = bonePivot;
                float[] rotation = cube.getRotation();
                if (rotation != null) {
                    float[] cubePivot = cube.getPivot();
                    if (cubePivot == null) {
                        continue;
                    }
                    toModel = new Matrix4f(boneMatrix)
                            .translate(cubePivot[0] - bonePivot[0], bonePivot[1] - cubePivot[1],
                                    cubePivot[2] - bonePivot[2]);
                    rotate(toModel, rotation);
                    base = cubePivot;
                }
                float inflate = cube.getInflate();
                Vector3f min = new Vector3f(origin[0] - base[0],
                        base[1] - origin[1] - size[1], origin[2] - base[2]).sub(inflate, inflate, inflate);
                Vector3f max = new Vector3f(min).add(size[0], size[1], size[2])
                        .add(2 * inflate, 2 * inflate, 2 * inflate);
                cubes.add(cube);
                boxes.add(new CoplanarFaceLayers.Box(toModel, min, max, faces(cube.getUv())));
            }
        }
    }

    /** 逐面 UV 立方体可能省略某些面；CGC 此时用 EMPTY 表示不绘制。 */
    @NeedHumanReview
    @PureAiGenerated
    private static int faces(@Nullable _Uv uv) {
        if (uv == null || uv.getUv() != null) {
            return CoplanarFaceLayers.ALL_FACES;
        }
        int mask = 0;
        for (int bit = 0; bit < FACE_ORDER.length; bit++) {
            if (uv.getFaceUv(FACE_ORDER[bit]) != _FaceUv.EMPTY) {
                mask |= 1 << bit;
            }
        }
        return mask;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static Matrix4f matrix(_Bone bone, Map<String, _Bone> byName, Map<_Bone, Matrix4f> matrices) {
        Matrix4f cached = matrices.get(bone);
        if (cached != null) {
            return cached;
        }
        _Bone parent = bone.getParent() == null ? null : byName.get(bone.getParent());
        float[] pivot = bone.getPivot();
        if (pivot == null) {
            pivot = new float[]{0.0f, 0.0f, 0.0f};
        }
        Matrix4f matrix;
        if (parent == null) {
            matrix = new Matrix4f().translate(pivot[0], 24.0f - pivot[1], pivot[2]);
        } else {
            float[] parentPivot = parent.getPivot();
            if (parentPivot == null) {
                parentPivot = new float[]{0.0f, 0.0f, 0.0f};
            }
            matrix = new Matrix4f(matrix(parent, byName, matrices)).translate(
                    pivot[0] - parentPivot[0],
                    parentPivot[1] - pivot[1],
                    pivot[2] - parentPivot[2]);
        }
        if (bone.getRotation() != null) {
            rotate(matrix, bone.getRotation());
        }
        matrices.put(bone, matrix);
        return matrix;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void rotate(Matrix4f matrix, float[] degrees) {
        matrix.rotateZ((float) Math.toRadians(degrees[2]))
                .rotateY((float) Math.toRadians(degrees[1]))
                .rotateX((float) Math.toRadians(degrees[0]));
    }
}
