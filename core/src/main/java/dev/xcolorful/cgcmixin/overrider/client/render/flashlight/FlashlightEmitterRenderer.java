package dev.xcolorful.cgcmixin.overrider.client.render.flashlight;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.init.registry.ClientRenderRegistry;
import dev.xcolorful.customgun.client.model.bedrock.BedrockPart;
import dev.xcolorful.customgun.client.util.ClientRenderHelper;
import dev.xcolorful.customgun.client.util.ClientRenderUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

import java.util.List;

/**
 * F22 手电筒发光体与体积光近似渲染（对应上游 {@code FlashlightEmitterRenderer}）。
 * <p>
 * 因本分支不新增 shader/贴图资源，降级为在附件模型 {@code flashlight} 定位节点处，
 * 使用 CGC 既有 {@code LaserBeamRenderState.getLaserBeam()} 加色混合管线绘制
 * 暖白色灯头光晕与分段半透明锥体（视觉长度上限 32 格、随距离衰减），并通过
 * {@link FlashlightViews} 做视锥裁剪。上游依赖深度 FBO + 后处理 shader 的受遮挡体积光
 * 与真实场景照明未实现，详见分支记录。
 */
@NeedHumanReview
@PureAiGenerated
public final class FlashlightEmitterRenderer {

    private static final int SEGMENTS = 16;
    private static final float MAX_VISUAL_LENGTH = 32.0f;
    private static final float[] RING_T = {0.12f, 0.35f, 0.65f, 1.0f};
    private static final int LIGHTMAP = ClientRenderUtils.LightTexture_.pack(15, 15);

    private FlashlightEmitterRenderer() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void render(PoseStack poseStack,
                              ItemDisplayContext transformType,
                              FlashlightData data,
                              List<BedrockPart> path) {
        if (path == null || path.isEmpty()) {
            return;
        }
        BedrockPart last = path.get(path.size() - 1);
        if (!last.visible) {
            return;
        }
        if (ClientRenderHelper.FirstPersonArmHelper.getFirstPersonArmCollector() == null) {
            return;
        }
        MultiBufferSource.BufferSource bufferSource = ClientRenderHelper.GL.getModelBufferSource();
        if (bufferSource == null) {
            return;
        }
        float range = Math.min(Math.max(data.range(), 0.5f), MAX_VISUAL_LENGTH);
        float angle = Math.min(Math.max(data.angle(), 0.5f), 80.0f);
        float intensity = Math.max(0.0f, Math.min(2.75f, data.luminance()));

        VertexConsumer consumer = bufferSource.getBuffer(ClientRenderRegistry.LaserBeamRenderState.getLaserBeam());
        poseStack.pushPose();
        try {
            for (BedrockPart part : path) {
                part.translate_rotate_scale(poseStack);
            }
            Matrix4f localPose = poseStack.last().pose();

            if (!isConeVisible(localPose, range, angle)) {
                return;
            }

            float baseAlpha = Math.min(1.0f, 0.06f * intensity);
            drawLamp(consumer, localPose, Math.min(1.0f, 0.45f * intensity));
            drawCone(consumer, localPose, range, angle, baseAlpha);

            if (!transformType.firstPerson()) {
                submitGlare(localPose, range, angle, intensity);
            }
        } finally {
            poseStack.popPose();
        }
    }

    /**
     * 将局部空间的光锥顶点/方向经当前视图矩阵逆变换回世界空间，与当前视锥求交。
     */
    @NeedHumanReview
    @PureAiGenerated
    private static boolean isConeVisible(Matrix4f localPose, float range, float angle) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.gameRenderer == null) {
            return false;
        }
        Matrix4f viewMatrix = new Matrix4f(RenderSystem.getModelViewMatrix());
        if (Math.abs(viewMatrix.determinant()) < 1.0E-9f) {
            return true;
        }
        Matrix4f inverseView = new Matrix4f(viewMatrix).invert();
        Vec3 cameraPos = minecraft.gameRenderer.getMainCamera().getPosition();
        Vector4f origin = new Vector4f(0.0f, 0.0f, 0.0f, 1.0f).mul(localPose).mul(inverseView);
        Vector4f target = new Vector4f(0.0f, 0.0f, -1.0f, 1.0f).mul(localPose).mul(inverseView);
        Vec3 worldOrigin = new Vec3(origin.x + cameraPos.x, origin.y + cameraPos.y, origin.z + cameraPos.z);
        Vec3 worldTarget = new Vec3(target.x + cameraPos.x, target.y + cameraPos.y, target.z + cameraPos.z);
        Vec3 delta = worldTarget.subtract(worldOrigin);
        if (delta.lengthSqr() < 1.0E-9) {
            return true;
        }
        Vector3f direction = new Vector3f((float) delta.x, (float) delta.y, (float) delta.z).normalize();
        FlashlightViews views = FlashlightViews.captureCurrent();
        return views == null || views.affects(worldOrigin, direction, range, angle);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void drawLamp(VertexConsumer consumer, Matrix4f pose, float alpha) {
        if (alpha <= 0.0f) {
            return;
        }
        int alphaInt = (int) (Math.min(1.0f, alpha) * 255.0f);
        float size = 0.035f;
        int r = 255;
        int g = 248;
        int b = 235;
        // 三个正交小面片叠成灯头光点
        quad(consumer, pose,
                -size, -size, 0.0f, size, -size, 0.0f,
                size, size, 0.0f, -size, size, 0.0f,
                r, g, b, alphaInt);
        quad(consumer, pose,
                -size, 0.0f, -size, size, 0.0f, -size,
                size, 0.0f, size, -size, 0.0f, size,
                r, g, b, alphaInt);
        quad(consumer, pose,
                0.0f, -size, -size, 0.0f, size, -size,
                0.0f, size, size, 0.0f, -size, size,
                r, g, b, alphaInt);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void quad(VertexConsumer consumer, Matrix4f pose,
                             float ax, float ay, float az,
                             float bx, float by, float bz,
                             float cx, float cy, float cz,
                             float dx, float dy, float dz,
                             int r, int g, int b, int alpha) {
        vertex(consumer, pose, ax, ay, az, r, g, b, alpha, 0.0f, 0.0f);
        vertex(consumer, pose, bx, by, bz, r, g, b, alpha, 1.0f, 0.0f);
        vertex(consumer, pose, cx, cy, cz, r, g, b, alpha, 1.0f, 1.0f);
        vertex(consumer, pose, dx, dy, dz, r, g, b, alpha, 0.0f, 1.0f);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void drawCone(VertexConsumer consumer, Matrix4f pose,
                                 float length, float angleDegrees, float baseAlpha) {
        if (baseAlpha <= 0.0f) {
            return;
        }
        float endRadius = (float) (Math.tan(Math.toRadians(angleDegrees)) * length);
        int sides = SEGMENTS + 1;
        float[][] xs = new float[RING_T.length][sides];
        float[][] ys = new float[RING_T.length][sides];
        for (int ring = 0; ring < RING_T.length; ring++) {
            float t = RING_T[ring];
            float z = -length * t;
            float radius = endRadius * t;
            for (int i = 0; i < sides; i++) {
                double a = Math.PI * 2.0 * (i % SEGMENTS) / SEGMENTS;
                xs[ring][i] = (float) (Math.cos(a) * radius);
                ys[ring][i] = (float) (Math.sin(a) * radius);
                // z 通过顶点参数传入时单独存储：使用局部临时数组
            }
        }
        // 顶点扇与相邻环面
        for (int ring = 0; ring < RING_T.length; ring++) {
            float t = RING_T[ring];
            float z = -length * t;
            int alpha = clampAlpha(baseAlpha * (1.0f - t) * 1.2f);
            if (alpha <= 0) {
                continue;
            }
            if (ring == 0) {
                int apexAlpha = clampAlpha(baseAlpha * 1.4f);
                for (int i = 0; i < SEGMENTS; i++) {
                    vertex(consumer, pose, 0.0f, 0.0f, 0.0f, 255, 248, 235, apexAlpha, 0.5f, 0.5f);
                    vertex(consumer, pose, 0.0f, 0.0f, 0.0f, 255, 248, 235, apexAlpha, 0.5f, 0.5f);
                    vertex(consumer, pose, xs[ring][i + 1], ys[ring][i + 1], z, 255, 248, 235, alpha, 0.5f, 0.5f);
                    vertex(consumer, pose, xs[ring][i], ys[ring][i], z, 255, 248, 235, alpha, 0.5f, 0.5f);
                }
                continue;
            }
            int previousAlpha = clampAlpha(baseAlpha * (1.0f - RING_T[ring - 1]) * 1.2f);
            float previousZ = -length * RING_T[ring - 1];
            for (int i = 0; i < SEGMENTS; i++) {
                vertex(consumer, pose, xs[ring - 1][i], ys[ring - 1][i], previousZ,
                        255, 248, 235, previousAlpha, 0.5f, 0.5f);
                vertex(consumer, pose, xs[ring - 1][i + 1], ys[ring - 1][i + 1], previousZ,
                        255, 248, 235, previousAlpha, 0.5f, 0.5f);
                vertex(consumer, pose, xs[ring][i + 1], ys[ring][i + 1], z,
                        255, 248, 235, alpha, 0.5f, 0.5f);
                vertex(consumer, pose, xs[ring][i], ys[ring][i], z,
                        255, 248, 235, alpha, 0.5f, 0.5f);
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int clampAlpha(float alpha) {
        return Math.max(0, Math.min(255, (int) (alpha * 255.0f)));
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void vertex(VertexConsumer consumer, Matrix4f pose,
                               float x, float y, float z,
                               int r, int g, int b, int a,
                               float u, float v) {
        consumer.vertex(pose, x, y, z)
                .color(r, g, b, a)
                .uv(u, v)
                .uv2(LIGHTMAP)
                .normal(0.0f, 1.0f, 0.0f)
                .endVertex();
    }

    /**
     * 第三人称/其他视角下把灯头投影到屏幕，排队给 {@link FlashlightGlareOverlay} 绘制。
     */
    @NeedHumanReview
    @PureAiGenerated
    private static void submitGlare(Matrix4f localPose, float range, float angle, float intensity) {
        Matrix4f view = new Matrix4f(RenderSystem.getModelViewMatrix()).mul(localPose);
        Vector3f center = view.transformPosition(new Vector3f());
        float distance = center.length();
        if (!Float.isFinite(distance) || distance < 0.02f || distance > 64.0f) {
            return;
        }
        Vector3f forward = view.transformDirection(new Vector3f(0.0f, 0.0f, -1.0f));
        float squaredLength = forward.lengthSquared();
        if (!Float.isFinite(squaredLength) || squaredLength < 1.0E-12f) {
            return;
        }
        forward.mul(1.0f / (float) Math.sqrt(squaredLength));
        float facing = -forward.dot(center) / distance;
        float fade = Math.max(0.0f, Math.min(1.0f, (facing - 0.05f) / 0.55f));
        fade = fade * fade * (3.0f - 2.0f * fade);
        if (fade < 0.005f) {
            return;
        }
        float direct = Math.max(0.0f, Math.min(1.0f, (facing - 0.82f) / 0.17f));
        direct = direct * direct * (3.0f - 2.0f * direct);
        float rangeFade = Math.max(0.0f, Math.min(1.0f, (64.0f - distance) / 40.0f));
        if (direct <= 0.01f || rangeFade <= 0.0f) {
            return;
        }
        float size = Math.min(2.0f, 0.65f + distance * 0.09f);
        float alpha = Math.min(1.0f, 0.5f * Math.min(1.0f, intensity / 2.75f) * direct * rangeFade * 1.4f);
        FlashlightGlareOverlay.submit(center, new Matrix4f(RenderSystem.getProjectionMatrix()), size, alpha);
    }
}
