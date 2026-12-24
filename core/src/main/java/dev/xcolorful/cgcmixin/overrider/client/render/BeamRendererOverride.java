package dev.xcolorful.cgcmixin.overrider.client.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.xcolorful.cgcmixin.overrider.client.config.ClientConfig;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.compat.iris.IrisCompat;
import dev.xcolorful.customgun.client.config.RenderConfig;
import dev.xcolorful.customgun.client.init.registry.ClientRenderRegistry;
import dev.xcolorful.customgun.client.model.bedrock.BedrockPart;
import dev.xcolorful.customgun.client.renderer.model.BeamRender;
import dev.xcolorful.customgun.client.resource.assets.display._LaserDisplay;
import dev.xcolorful.customgun.client.util.ClientRenderHelper;
import dev.xcolorful.customgun.client.util.ClientRenderUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector4f;

import java.awt.Color;
import java.util.List;

/**
 * F26 高级光束渲染覆盖（CGC 适配版，对应上游 {@code BeamRendererOverride}）：
 * 在 {@code enableAdvancedBeamRendering} 开启时替代 CGC {@code BeamRender.render}。
 * <ul>
 *     <li>保留 CGC 的光束四边形、颜色、宽度/长度与淡出语义；</li>
 *     <li>第一人称沿枪口路径做方块视觉射线检测，把光束截断到命中点并绘制光点；</li>
 *     <li>受 {@code enableRenderFunc} 与 {@code enableAdvancedBeamRendering} 双重门控；</li>
 *     <li>世界变换使用当前 {@code RenderSystem.getModelViewMatrix()} 的逆与相机位置，
 *         与上游基于事件缓存的矩阵实现不同，需实机验证。</li>
 * </ul>
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F26 高级光束覆盖：CGC BeamRender 适配版，含第一人称命中截断与光点"})
public final class BeamRendererOverride {

    public static boolean hasLaser = false;
    public static boolean lastHasLaser = false;

    private static final _LaserDisplay DEFAULT_LASER_DISPLAY = createDefaultDisplay();

    private BeamRendererOverride() {
    }

    @NeedHumanReview
    @PureAiGenerated
    private static _LaserDisplay createDefaultDisplay() {
        _LaserDisplay display = new _LaserDisplay().applyBackCompatibility();
        display.setDefaultColor(Color.WHITE);
        display.validate();
        return display;
    }

    /**
     * 尝试接管一次光束渲染。
     *
     * @return {@code true} 表示已处理（或按 CGC 既有条件应跳过），调用方应取消原方法。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static boolean render(PoseStack poseStack,
                                 ItemDisplayContext transformType,
                                 @NotNull List<BedrockPart> path,
                                 @Nullable ItemStack pojoItem) {
        if (!ClientConfig.getEnableRenderFunc() || !ClientConfig.getEnableAdvancedBeamRendering()) {
            return false;
        }
        if (pojoItem == null) {
            return true;
        }
        if (IrisCompat.isRenderShadow()) {
            return true;
        }
        if (!transformType.firstPerson()
                && transformType != ItemDisplayContext.THIRD_PERSON_RIGHT_HAND
                && transformType != ItemDisplayContext.THIRD_PERSON_LEFT_HAND) {
            return true;
        }
        if (ClientRenderHelper.FirstPersonArmHelper.getFirstPersonArmCollector() == null) {
            return true;
        }

        hasLaser = true;

        MultiBufferSource.BufferSource bufferSource = ClientRenderHelper.GL.getModelBufferSource();
        VertexConsumer builder = bufferSource.getBuffer(ClientRenderRegistry.LaserBeamRenderState.getLaserBeam());

        poseStack.pushPose();
        try {
            for (int i = 0; i < path.size(); i++) {
                path.get(i).translate_rotate_scale(poseStack);
            }

            _LaserDisplay[] laserDisplay = new _LaserDisplay[1];
            Integer[] color = new Integer[1];
            BeamRender._getLaser(pojoItem,
                    display -> laserDisplay[0] = display,
                    laserColor -> color[0] = laserColor);
            _LaserDisplay display = laserDisplay[0] != null ? laserDisplay[0] : DEFAULT_LASER_DISPLAY;
            int finalColor = color[0] != null ? color[0] : display.getDefaultColor().getRGB();
            int r = (finalColor >> 16) & 0xFF;
            int g = (finalColor >> 8) & 0xFF;
            int b = finalColor & 0xFF;

            float maxLength = transformType.firstPerson()
                    ? display.getLaserLength() : display.getThirdPersonLaserLength();
            float width = transformType.firstPerson()
                    ? display.getLaserWidth() : display.getThirdPersonLaserWidth();

            Float actualLength = transformType.firstPerson()
                    ? getHitDistance(maxLength, poseStack) : null;
            float z = actualLength == null ? -maxLength : -actualLength;

            renderBeam(builder, poseStack.last(), z, width, r, g, b, RenderConfig.ENABLE_LASER_FADE_OUT.get());

            if (actualLength != null) {
                float dotZ = -Math.max(0.0f, actualLength - 0.01f);
                renderLaserDot(builder, poseStack.last(), dotZ, width, r, g, b);
            }
        } finally {
            poseStack.popPose();
        }
        return true;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void renderBeam(VertexConsumer consumer,
                                   PoseStack.Pose pose,
                                   float z, float width,
                                   int r, int g, int b,
                                   boolean fadeOut) {
        float halfWidth = width / 2.0f;
        int endAlpha = fadeOut ? 0 : 255;
        int light = ClientRenderUtils.LightTexture_.pack(15, 15);

        consumer.vertex(pose.pose(), -halfWidth, -halfWidth, 0).color(r, g, b, 255).uv(0, 0).uv2(light)
                .normal(0.0F, 1.0F, 0.0F).endVertex();
        consumer.vertex(pose.pose(), -halfWidth, halfWidth, 0).color(r, g, b, 255).uv(0, 1).uv2(light)
                .normal(0.0F, 1.0F, 0.0F).endVertex();
        consumer.vertex(pose.pose(), -halfWidth, halfWidth, z).color(r, g, b, endAlpha).uv(1, 1).uv2(light)
                .normal(0.0F, 1.0F, 0.0F).endVertex();
        consumer.vertex(pose.pose(), -halfWidth, -halfWidth, z).color(r, g, b, endAlpha).uv(1, 0).uv2(light)
                .normal(0.0F, 1.0F, 0.0F).endVertex();

        consumer.vertex(pose.pose(), -halfWidth, halfWidth, 0).color(r, g, b, 255).uv(0, 0).uv2(light)
                .normal(0.0F, 1.0F, 0.0F).endVertex();
        consumer.vertex(pose.pose(), halfWidth, halfWidth, 0).color(r, g, b, 255).uv(0, 1).uv2(light)
                .normal(0.0F, 1.0F, 0.0F).endVertex();
        consumer.vertex(pose.pose(), halfWidth, halfWidth, z).color(r, g, b, endAlpha).uv(1, 1).uv2(light)
                .normal(0.0F, 1.0F, 0.0F).endVertex();
        consumer.vertex(pose.pose(), -halfWidth, halfWidth, z).color(r, g, b, endAlpha).uv(1, 0).uv2(light)
                .normal(0.0F, 1.0F, 0.0F).endVertex();

        consumer.vertex(pose.pose(), halfWidth, halfWidth, 0).color(r, g, b, 255).uv(0, 0).uv2(light)
                .normal(0.0F, 1.0F, 0.0F).endVertex();
        consumer.vertex(pose.pose(), halfWidth, -halfWidth, 0).color(r, g, b, 255).uv(0, 1).uv2(light)
                .normal(0.0F, 1.0F, 0.0F).endVertex();
        consumer.vertex(pose.pose(), halfWidth, -halfWidth, z).color(r, g, b, endAlpha).uv(1, 1).uv2(light)
                .normal(0.0F, 1.0F, 0.0F).endVertex();
        consumer.vertex(pose.pose(), halfWidth, halfWidth, z).color(r, g, b, endAlpha).uv(1, 0).uv2(light)
                .normal(0.0F, 1.0F, 0.0F).endVertex();

        consumer.vertex(pose.pose(), halfWidth, -halfWidth, 0).color(r, g, b, 255).uv(0, 1).uv2(light)
                .normal(0.0F, 1.0F, 0.0F).endVertex();
        consumer.vertex(pose.pose(), -halfWidth, -halfWidth, 0).color(r, g, b, 255).uv(0, 1).uv2(light)
                .normal(0.0F, 1.0F, 0.0F).endVertex();
        consumer.vertex(pose.pose(), -halfWidth, -halfWidth, z).color(r, g, b, endAlpha).uv(1, 1).uv2(light)
                .normal(0.0F, 1.0F, 0.0F).endVertex();
        consumer.vertex(pose.pose(), halfWidth, -halfWidth, z).color(r, g, b, endAlpha).uv(1, 0).uv2(light)
                .normal(0.0F, 1.0F, 0.0F).endVertex();
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void renderLaserDot(VertexConsumer consumer,
                                       PoseStack.Pose pose,
                                       float z, float width,
                                       int r, int g, int b) {
        float dotSize = width * 2.5f;
        int light = ClientRenderUtils.LightTexture_.pack(15, 15);
        renderQuad(consumer, pose, z, dotSize, r, g, b, 200, light);
        renderQuad(consumer, pose, z + 0.005f, dotSize * 0.4f, r, g, b, 255, light);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void renderQuad(VertexConsumer consumer,
                                   PoseStack.Pose pose,
                                   float z, float size,
                                   int r, int g, int b, int alpha,
                                   int light) {
        float half = size / 2.0f;
        consumer.vertex(pose.pose(), -half, -half, z).color(r, g, b, alpha).uv(0, 0).uv2(light)
                .normal(0.0F, 1.0F, 0.0F).endVertex();
        consumer.vertex(pose.pose(), -half, half, z).color(r, g, b, alpha).uv(0, 1).uv2(light)
                .normal(0.0F, 1.0F, 0.0F).endVertex();
        consumer.vertex(pose.pose(), half, half, z).color(r, g, b, alpha).uv(1, 1).uv2(light)
                .normal(0.0F, 1.0F, 0.0F).endVertex();
        consumer.vertex(pose.pose(), half, -half, z).color(r, g, b, alpha).uv(1, 0).uv2(light)
                .normal(0.0F, 1.0F, 0.0F).endVertex();
    }

    /**
     * 第一人称射线检测：把手部视图空间的枪口位置与方向经 view 矩阵逆变换回世界空间。
     */
    @NeedHumanReview
    @PureAiGenerated
    private static @Nullable Float getHitDistance(float maxDistance, PoseStack poseStack) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.player == null) {
            return null;
        }
        Matrix4f viewMatrix = new Matrix4f(RenderSystem.getModelViewMatrix());
        if (Math.abs(viewMatrix.determinant()) < 1.0E-9f) {
            return null;
        }
        Matrix4f inverseView = new Matrix4f(viewMatrix).invert();
        Vec3 cameraPos = minecraft.gameRenderer.getMainCamera().getPosition();

        Vector4f origin = new Vector4f(0, 0, 0, 1)
                .mul(poseStack.last().pose())
                .mul(inverseView);
        Vector4f target = new Vector4f(0, 0, -1, 1)
                .mul(poseStack.last().pose())
                .mul(inverseView);

        Vec3 startPos = new Vec3(origin.x + cameraPos.x, origin.y + cameraPos.y, origin.z + cameraPos.z);
        Vec3 targetWorldPos = new Vec3(target.x + cameraPos.x, target.y + cameraPos.y, target.z + cameraPos.z);
        Vec3 direction = targetWorldPos.subtract(startPos);
        if (direction.lengthSqr() < 1.0E-9) {
            return null;
        }
        Vec3 endPos = startPos.add(direction.normalize().scale(maxDistance));

        BlockHitResult hit = minecraft.level.clip(new ClipContext(
                startPos,
                endPos,
                ClipContext.Block.VISUAL,
                ClipContext.Fluid.NONE,
                minecraft.player
        ));
        if (hit.getType() == HitResult.Type.MISS) {
            return null;
        }
        return (float) hit.getLocation().distanceTo(startPos);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void reset() {
        lastHasLaser = hasLaser;
        hasLaser = false;
    }
}
