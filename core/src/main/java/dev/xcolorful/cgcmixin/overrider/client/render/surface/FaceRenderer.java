package dev.xcolorful.cgcmixin.overrider.client.render.surface;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.model.bedrock.BedrockPolygon;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import org.joml.Vector4f;

/**
 * F21 动态面渲染：将绑定到模型面的顶点改写到 Feed 纹理，其余顶点交回宿主模型原路径。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F21 屏幕画面系统：动态面顶点改写、UV 旋转/镜像与可见性追踪"})
public final class FaceRenderer {

    private static final MultiBufferSource.BufferSource BUFFERS =
            MultiBufferSource.immediate(new BufferBuilder(4096));

    private FaceRenderer() {
    }

    /**
     * @return true 表示已由屏幕面替换提交；false 表示应继续使用宿主模型的原始顶点提交。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static boolean drawVertex(SurfaceFace face,
                                     BedrockPolygon polygon,
                                     PoseStack.Pose pose,
                                     float x,
                                     float y,
                                     float z,
                                     float alpha,
                                     float u,
                                     float v,
                                     int overlay,
                                     float normalX,
                                     float normalY,
                                     float normalZ) {
        if (face == null || SurfaceRenderer.secondaryPass()) {
            return false;
        }
        SurfaceFeed feed = SurfaceEngine.feed(face.feed);
        if (feed == null || !SurfaceBoneAnchor.displays(feed)) {
            return false;
        }
        if (feed.seenFrame() != SurfaceEngine.frame() && visible(polygon, pose)) {
            feed.markSeen(SurfaceEngine.frame());
        }
        if (feed.target() == null) {
            return false;
        }
        float mappedU = (u - face.minU) * face.scaleU;
        float mappedV = (v - face.minV) * face.scaleV;
        if (face.mirror) {
            mappedU = 1.0f - mappedU;
        }
        for (int turn = 0; turn < face.quarterTurns; turn++) {
            float previousU = mappedU;
            mappedU = mappedV;
            mappedV = 1.0f - previousU;
        }
        // 帧缓冲纹理原点在左下角，和普通贴图方向相反。
        BUFFERS.getBuffer(feed.renderType()).vertex(
                x, y, z,
                1.0f, 1.0f, 1.0f, alpha,
                mappedU, 1.0f - mappedV,
                overlay, LightTexture.FULL_BRIGHT,
                normalX, normalY, normalZ);
        return true;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void flush() {
        BUFFERS.endBatch();
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean visible(BedrockPolygon polygon, PoseStack.Pose pose) {
        int left = 0;
        int right = 0;
        int up = 0;
        int down = 0;
        int behind = 0;
        float minX = Float.POSITIVE_INFINITY;
        float minY = Float.POSITIVE_INFINITY;
        float maxX = Float.NEGATIVE_INFINITY;
        float maxY = Float.NEGATIVE_INFINITY;
        for (var vertex : polygon.vertices) {
            var position = new Vector4f(vertex.x() / 16.0f, vertex.y() / 16.0f, vertex.z() / 16.0f, 1.0f)
                    .mul(pose.pose())
                    .mul(RenderSystem.getModelViewMatrix())
                    .mul(RenderSystem.getProjectionMatrix());
            if (position.w <= 0) {
                behind++;
            }
            if (position.x < -position.w) {
                left++;
            }
            if (position.x > position.w) {
                right++;
            }
            if (position.y < -position.w) {
                down++;
            }
            if (position.y > position.w) {
                up++;
            }
            if (position.w > 0) {
                minX = Math.min(minX, position.x / position.w);
                maxX = Math.max(maxX, position.x / position.w);
                minY = Math.min(minY, position.y / position.w);
                maxY = Math.max(maxY, position.y / position.w);
            }
        }
        int count = polygon.vertices.length;
        var target = Minecraft.getInstance().getMainRenderTarget();
        return behind < count && left < count && right < count && up < count && down < count
                && (behind > 0 || (maxX - minX) * target.width / 2 >= 16
                || (maxY - minY) * target.height / 2 >= 16);
    }
}
