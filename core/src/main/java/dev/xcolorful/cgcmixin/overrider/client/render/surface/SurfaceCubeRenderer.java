package dev.xcolorful.cgcmixin.overrider.client.render.surface;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.model.bedrock.BedrockPolygon;
import dev.xcolorful.customgun.client.model.bedrock.BedrockVertex;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

import java.util.Map;

/**
 * F21 立方体编译替换：逐多边形/顶点复刻 CGC {@code compile} 流程，命中绑定的面时经
 * {@link FaceRenderer} 输出屏幕纹理，其余顶点保持原样。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F21 屏幕画面系统：立方体顶点循环替换与面刷新"})
public final class SurfaceCubeRenderer {

    private SurfaceCubeRenderer() {
    }

    /**
     * @return true 表示已完整替代原 {@code compile} 流程（调用方应 cancel）。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static boolean compile(BedrockPolygon[] polygons,
                                  Map<BedrockPolygon, SurfaceFace> faces,
                                  PoseStack.Pose pose,
                                  VertexConsumer consumer,
                                  int light,
                                  int overlay,
                                  float red,
                                  float green,
                                  float blue,
                                  float alpha) {
        if (faces == null || polygons == null || SurfaceRenderer.secondaryPass()) {
            return false;
        }
        Matrix4f matrix4f = pose.pose();
        Matrix3f matrix3f = pose.normal();
        for (BedrockPolygon polygon : polygons) {
            if (polygon == null) {
                continue;
            }
            Vector3f vector3f = new Vector3f(polygon.normal);
            vector3f.mul(matrix3f);
            float nx = vector3f.x();
            float ny = vector3f.y();
            float nz = vector3f.z();
            SurfaceFace face = faces.get(polygon);
            for (BedrockVertex vertex : polygon.vertices) {
                float x = vertex.x() / 16.0f;
                float y = vertex.y() / 16.0f;
                float z = vertex.z() / 16.0f;
                Vector4f vector4f = new Vector4f(x, y, z, 1.0f);
                vector4f.mul(matrix4f);
                if (face != null && FaceRenderer.drawVertex(face, polygon, pose,
                        vector4f.x(), vector4f.y(), vector4f.z(), alpha,
                        vertex.u(), vertex.v(), overlay, nx, ny, nz)) {
                    continue;
                }
                consumer.vertex(vector4f.x(), vector4f.y(), vector4f.z(),
                        red, green, blue, alpha, vertex.u(), vertex.v(),
                        overlay, light, nx, ny, nz);
            }
        }
        FaceRenderer.flush();
        return true;
    }
}
