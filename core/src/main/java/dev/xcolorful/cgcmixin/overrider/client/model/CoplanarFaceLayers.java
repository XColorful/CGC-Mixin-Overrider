package dev.xcolorful.cgcmixin.overrider.client.model;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * F26 共面分离几何算法（CGC 适配版，对应上游 {@code CoplanarFaceLayers}）：
 * 找出同一平面、朝向相同且重叠的立方体面，按体积从大到小为上层盒子的对应面分配抬升层数。
 * 仅抬升发生重叠的面，其余面保持原位。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"CGC 适配版：从上游 Arcana CoplanarFaceLayers 迁移，算法保持一致"})
public final class CoplanarFaceLayers {

    /**
     * 面索引 {@code axis * 2 + side}，side 0 为最小坐标面；位标记该面是否实际绘制。
     */
    public static final int ALL_FACES = 0b111111;

    /** 与上游一致的平面判定容差（模型像素）。 */
    private static final float PLANE_TOLERANCE = 1e-4f;
    /** 与上游一致的重叠判定容差：仅在边缘相接不算共面重叠。 */
    private static final float EDGE_TOLERANCE = 1e-3f;

    private CoplanarFaceLayers() {
    }

    /**
     * 在自身坐标空间中的轴对齐盒子；{@code toModel} 将其变换到模型空间。
     */
    @NeedHumanReview
    @PureAiGenerated
    public record Box(Matrix4f toModel, Vector3f min, Vector3f max, int faces) {
        public Box(Matrix4f toModel, Vector3f min, Vector3f max) {
            this(toModel, min, max, ALL_FACES);
        }
    }

    /**
     * 两个发生共面重叠的面，各自以盒子索引与面索引表示。
     */
    @NeedHumanReview
    @PureAiGenerated
    public record Conflict(int box, int face, int otherBox, int otherFace) {
    }

    private record Face(int box, int index, Vector3f normal, float distance, Vector3f[] corners) {
    }

    private record Plane(int x, int y, int z, long distance) {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static List<Conflict> conflicts(List<Box> boxes) {
        List<Conflict> conflicts = new ArrayList<>();
        Map<Plane, List<Face>> planes = new HashMap<>();
        for (int i = 0; i < boxes.size(); i++) {
            for (Face face : faces(i, boxes.get(i))) {
                long slot = Math.round(face.distance / PLANE_TOLERANCE);
                for (long d = slot - 1; d <= slot + 1; d++) {
                    for (Face other : planes.getOrDefault(plane(face.normal, d), List.of())) {
                        if (other.box != i && overlap(face, other)) {
                            conflicts.add(new Conflict(other.box, other.index, i, face.index));
                        }
                    }
                }
                planes.computeIfAbsent(plane(face.normal, slot), key -> new ArrayList<>()).add(face);
            }
        }
        return conflicts;
    }

    /**
     * 每个盒子每个面索引的抬升层数（0 表示不移动）。按体积排序让细节面浮在基础面之上，
     * 每个面位于其重叠的较大盒子面中的最高层之上；层数按平面分别计算。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static int[][] lifts(List<Box> boxes) {
        Integer[] order = new Integer[boxes.size()];
        Arrays.setAll(order, i -> i);
        Arrays.sort(order, Comparator.comparingDouble((Integer i) -> -volume(boxes.get(i))).thenComparingInt(i -> i));
        int[] rank = new int[boxes.size()];
        for (int position = 0; position < order.length; position++) {
            rank[order[position]] = position;
        }
        Map<Integer, List<Integer>> below = new HashMap<>();
        for (Conflict conflict : conflicts(boxes)) {
            boolean firstUpper = rank[conflict.box] > rank[conflict.otherBox];
            int upper = firstUpper ? conflict.box * 6 + conflict.face : conflict.otherBox * 6 + conflict.otherFace;
            int lower = firstUpper ? conflict.otherBox * 6 + conflict.otherFace : conflict.box * 6 + conflict.face;
            below.computeIfAbsent(upper, key -> new ArrayList<>()).add(lower);
        }
        int[][] lifts = new int[boxes.size()][6];
        for (int box : order) {
            for (int face = 0; face < 6; face++) {
                for (int lower : below.getOrDefault(box * 6 + face, List.of())) {
                    lifts[box][face] = Math.max(lifts[box][face], lifts[lower / 6][lower % 6] + 1);
                }
            }
        }
        return lifts;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static Plane plane(Vector3f normal, long distance) {
        return new Plane(Math.round(normal.x * 1e4f), Math.round(normal.y * 1e4f), Math.round(normal.z * 1e4f), distance);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static double volume(Box box) {
        Vector3f size = new Vector3f(box.max).sub(box.min);
        return (double) size.x * size.y * size.z;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static List<Face> faces(int index, Box box) {
        List<Face> faces = new ArrayList<>(6);
        float[] min = {box.min.x, box.min.y, box.min.z};
        float[] max = {box.max.x, box.max.y, box.max.z};
        for (int axis = 0; axis < 3; axis++) {
            int u = (axis + 1) % 3;
            int v = (axis + 2) % 3;
            for (int side = 0; side < 2; side++) {
                if ((box.faces >> (axis * 2 + side) & 1) == 0) {
                    continue;
                }
                Vector3f[] corners = new Vector3f[4];
                float[][] uv = {{min[u], min[v]}, {max[u], min[v]}, {max[u], max[v]}, {min[u], max[v]}};
                for (int c = 0; c < 4; c++) {
                    float[] point = new float[3];
                    point[axis] = side == 0 ? min[axis] : max[axis];
                    point[u] = uv[c][0];
                    point[v] = uv[c][1];
                    corners[c] = box.toModel.transformPosition(new Vector3f(point[0], point[1], point[2]));
                }
                Vector3f local = new Vector3f();
                local.setComponent(axis, side == 0 ? -1 : 1);
                Vector3f normal = box.toModel.transformDirection(local).normalize();
                faces.add(new Face(index, axis * 2 + side, normal, normal.dot(corners[0]), corners));
            }
        }
        return faces;
    }

    /** 对两个矩形按边方向做分离轴检测；仅在边缘接触不算重叠。 */
    @NeedHumanReview
    @PureAiGenerated
    private static boolean overlap(Face a, Face b) {
        for (Face face : new Face[]{a, b}) {
            for (int edge = 1; edge <= 3; edge += 2) {
                Vector3f axis = new Vector3f(face.corners[edge]).sub(face.corners[0]);
                if (axis.lengthSquared() == 0) {
                    return false;
                }
                axis.normalize();
                float[] first = project(a, axis);
                float[] second = project(b, axis);
                if (Math.min(first[1], second[1]) - Math.max(first[0], second[0]) <= EDGE_TOLERANCE) {
                    return false;
                }
            }
        }
        return true;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static float[] project(Face face, Vector3f axis) {
        float low = Float.POSITIVE_INFINITY;
        float high = Float.NEGATIVE_INFINITY;
        for (Vector3f corner : face.corners) {
            float value = axis.dot(corner);
            low = Math.min(low, value);
            high = Math.max(high, value);
        }
        return new float[]{low, high};
    }
}
