package dev.xcolorful.cgcmixin.overrider.client.hook;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.extras.HookData;
import dev.xcolorful.cgcmixin.overrider.core.hook.HookInstance;
import dev.xcolorful.cgcmixin.overrider.core.network.message.hook.C2SMessageReleaseHook;
import dev.xcolorful.customgun.client.api.event.IRenderLevelStageEvent;
import dev.xcolorful.customgun.client.api.event.RenderLevelStage;
import dev.xcolorful.cgcmixin.overrider.core.util.SendUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;

/**
 * 客户端钩爪状态与渲染（对应上游 {@code client/.../render/HookManager.kt} 的简化适配）：
 * <ul>
 *     <li>接收 {@link dev.xcolorful.cgcmixin.overrider.core.network.message.hook.S2CMessageHook} 维护本地连接列表；</li>
 *     <li>在 CGC {@code RENDER_LEVEL_STAGE_EVENT} 的 {@code AFTER_ENTITIES} 阶段渲染绳索
 *     （原版 {@link RenderType#leash()}）与线框钩头（原版 {@link RenderType#lines()}）；</li>
 *     <li>提供 {@link #requestRelease()} 供后续 F14/F15 按键或动作调用发送释放请求。</li>
 * </ul>
 * 未迁移上游第一人称枪口屏幕坐标（ScopeManager）与飞行中子弹绳索，起点使用实体
 * {@link Entity#getRopeHoldPosition(float)}，详见分支记录限制说明。
 */
@NeedHumanReview
@PureAiGenerated
public final class ClientHookManager {

    private static final float ROPE_WIDTH = 0.025f;
    private static final int ROPE_SEGMENTS = 24;
    private static final float HOOK_HEAD_HALF_SIZE = 0.12f;

    private static final List<ClientHookEntity> HOOK_ENTITIES = new ArrayList<>();
    private static final List<ClientHookBlock> HOOK_BLOCKS = new ArrayList<>();

    private ClientHookManager() {
    }

    @NeedHumanReview
    @PureAiGenerated
    private record ClientHookEntity(LivingEntity from, LivingEntity to, HookData data) {
    }

    @NeedHumanReview
    @PureAiGenerated
    private record ClientHookBlock(LivingEntity from, Vec3 to, HookData data) {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void processHook(HookInstance hook) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            reset();
            return;
        }
        switch (hook.type()) {
            case ATTACH_ENTITY -> {
                Entity from = level.getEntity(hook.fromEntityId());
                Entity to = level.getEntity(hook.toEntityId());
                if (from instanceof LivingEntity fromLiving && to instanceof LivingEntity toLiving) {
                    HOOK_ENTITIES.removeIf(existing -> existing.from() == fromLiving && existing.to() == toLiving);
                    HOOK_ENTITIES.add(new ClientHookEntity(fromLiving, toLiving, hook.data()));
                }
            }
            case DETACH_ENTITY -> HOOK_ENTITIES.removeIf(existing ->
                    existing.from().getId() == hook.fromEntityId() && existing.to().getId() == hook.toEntityId());
            case ATTACH_BLOCK -> {
                Entity from = level.getEntity(hook.fromEntityId());
                if (from instanceof LivingEntity fromLiving) {
                    HOOK_BLOCKS.removeIf(existing -> existing.from() == fromLiving
                            && existing.to().distanceToSqr(hook.toPos()) < 1.0E-6);
                    HOOK_BLOCKS.add(new ClientHookBlock(fromLiving, hook.toPos(), hook.data()));
                }
            }
            case DETACH_BLOCK -> HOOK_BLOCKS.removeIf(existing ->
                    existing.from().getId() == hook.fromEntityId()
                            && existing.to().distanceToSqr(hook.toPos()) < 1.0E-6);
        }
    }

    /**
     * 请求服务端释放本地玩家发出的全部钩爪（供后续 F14/F15 按键或技能动作调用）。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void requestRelease() {
        SendUtils.sendMessageToServer(new C2SMessageReleaseHook());
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void reset() {
        HOOK_ENTITIES.clear();
        HOOK_BLOCKS.clear();
    }

    /**
     * 在 {@code AFTER_ENTITIES} 阶段绘制所有钩爪绳索与钩头线框；客户端相机与维度切换后自动清理失效连接。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void render(IRenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStage.AFTER_ENTITIES) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        if (level == null || minecraft.player == null) {
            return;
        }
        HOOK_ENTITIES.removeIf(hook -> !isHookValid(level, hook.from(), hook.to()));
        HOOK_BLOCKS.removeIf(hook -> !isHookValid(level, hook.from(), null));
        if (HOOK_ENTITIES.isEmpty() && HOOK_BLOCKS.isEmpty()) {
            return;
        }

        PoseStack poseStack = new PoseStack();
        poseStack.mulPoseMatrix(event.getModelViewMatrix());
        Vec3 cameraPos = event.getCamera_getPosition();
        poseStack.translate(-cameraPos.x, -cameraPos.y, -cameraPos.z);

        MultiBufferSource.BufferSource bufferSource = minecraft.renderBuffers().bufferSource();
        VertexConsumer ropeConsumer = bufferSource.getBuffer(RenderType.leash());
        VertexConsumer lineConsumer = bufferSource.getBuffer(RenderType.lines());
        float partialTick = event.getPartialTick();

        for (ClientHookEntity hook : HOOK_ENTITIES) {
            Vec3 start = hook.from().getRopeHoldPosition(partialTick);
            Vec3 end = hook.to().getEyePosition(partialTick);
            int[] lights = sampleLights(level, start, end);
            renderRope(poseStack, ropeConsumer, start, end, lights[0], lights[1], lights[2], lights[3]);
            renderHookHead(poseStack, lineConsumer, end);
        }
        for (ClientHookBlock hook : HOOK_BLOCKS) {
            Vec3 start = hook.from().getRopeHoldPosition(partialTick);
            Vec3 end = hook.to();
            int[] lights = sampleLights(level, start, end);
            renderRope(poseStack, ropeConsumer, start, end, lights[0], lights[1], lights[2], lights[3]);
            renderHookHead(poseStack, lineConsumer, end);
        }

        bufferSource.endBatch(RenderType.leash());
        bufferSource.endBatch(RenderType.lines());
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean isHookValid(ClientLevel level, LivingEntity from, LivingEntity to) {
        if (from == null || from.level() != level || !from.isAlive()) {
            return false;
        }
        return to == null || (to.level() == level && to.isAlive());
    }

    /**
     * 采样起点/终点方块光与天空光，顺序为 {起点方块光, 终点方块光, 起点天空光, 终点天空光}。
     */
    @NeedHumanReview
    @PureAiGenerated
    private static int[] sampleLights(ClientLevel level, Vec3 start, Vec3 end) {
        BlockPos startPos = BlockPos.containing(start);
        BlockPos endPos = BlockPos.containing(end);
        return new int[]{
                level.getBrightness(LightLayer.BLOCK, startPos),
                level.getBrightness(LightLayer.BLOCK, endPos),
                level.getBrightness(LightLayer.SKY, startPos),
                level.getBrightness(LightLayer.SKY, endPos)
        };
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void renderRope(PoseStack poseStack, VertexConsumer consumer, Vec3 start, Vec3 end,
                                   int startBlockLight, int endBlockLight,
                                   int startSkyLight, int endSkyLight) {
        double dx = end.x - start.x;
        double dy = end.y - start.y;
        double dz = end.z - start.z;
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        float halfWidth = ROPE_WIDTH / 2.0f;
        float zOffset = horizontal > 1.0E-6 ? (float) (dz * halfWidth / horizontal) : 0.0f;
        float xOffset = horizontal > 1.0E-6 ? (float) (dx * halfWidth / horizontal) : halfWidth;
        poseStack.pushPose();
        poseStack.translate((float) start.x, (float) start.y, (float) start.z);
        Matrix4f matrix = poseStack.last().pose();
        for (int i = 0; i <= ROPE_SEGMENTS; i++) {
            addRopeVertexPair(consumer, matrix, dx, dy, dz, startBlockLight, endBlockLight,
                    startSkyLight, endSkyLight, ROPE_WIDTH, zOffset, xOffset, i, false);
        }
        for (int i = ROPE_SEGMENTS; i >= 0; i--) {
            addRopeVertexPair(consumer, matrix, dx, dy, dz, startBlockLight, endBlockLight,
                    startSkyLight, endSkyLight, 0.0f, zOffset, xOffset, i, true);
        }
        poseStack.popPose();
    }

    /**
     * 与上游钩爪绳索相同的双顶点条带几何：{@code thickness} 为第一顶点纵向偏移，第二顶点为
     * {@code ROPE_WIDTH - thickness}。
     */
    @NeedHumanReview
    @PureAiGenerated
    private static void addRopeVertexPair(VertexConsumer consumer, Matrix4f matrix,
                                          double dx, double dy, double dz,
                                          int startBlockLight, int endBlockLight,
                                          int startSkyLight, int endSkyLight,
                                          float thickness, float zOffset, float xOffset,
                                          int index, boolean reverse) {
        float t = (float) index / (float) ROPE_SEGMENTS;
        int blockLight = (int) Mth.lerp(t, (float) startBlockLight, (float) endBlockLight);
        int skyLight = (int) Mth.lerp(t, (float) startSkyLight, (float) endSkyLight);
        int packedLight = LightTexture.pack(blockLight, skyLight);
        float factor = index % 2 == (reverse ? 1 : 0) ? 0.7f : 1.0f;
        float red = 0.5f * factor;
        float green = 0.4f * factor;
        float blue = 0.3f * factor;
        float x = (float) (dx * t);
        float y = (float) (dy * t);
        float z = (float) (dz * t);
        consumer.vertex(matrix, x - zOffset, y + thickness, z + xOffset)
                .color(red, green, blue, 1.0f).uv2(packedLight).endVertex();
        consumer.vertex(matrix, x + zOffset, y + ROPE_WIDTH - thickness, z - xOffset)
                .color(red, green, blue, 1.0f).uv2(packedLight).endVertex();
    }

    /**
     * 以原版线框绘制小型钩头方块。
     */
    @NeedHumanReview
    @PureAiGenerated
    private static void renderHookHead(PoseStack poseStack, VertexConsumer consumer, Vec3 center) {
        poseStack.pushPose();
        poseStack.translate((float) center.x, (float) center.y, (float) center.z);
        Matrix4f matrix = poseStack.last().pose();
        float s = HOOK_HEAD_HALF_SIZE;
        float[][] corners = new float[][]{
                {-s, -s, -s}, {s, -s, -s}, {s, -s, s}, {-s, -s, s},
                {-s, s, -s}, {s, s, -s}, {s, s, s}, {-s, s, s}
        };
        int[][] edges = new int[][]{
                {0, 1}, {1, 2}, {2, 3}, {3, 0},
                {4, 5}, {5, 6}, {6, 7}, {7, 4},
                {0, 4}, {1, 5}, {2, 6}, {3, 7}
        };
        for (int[] edge : edges) {
            drawLine(consumer, matrix, corners[edge[0]], corners[edge[1]]);
        }
        poseStack.popPose();
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void drawLine(VertexConsumer consumer, Matrix4f matrix, float[] from, float[] to) {
        float dx = to[0] - from[0];
        float dy = to[1] - from[1];
        float dz = to[2] - from[2];
        double length = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (length < 1.0E-6) {
            return;
        }
        float nx = (float) (dx / length);
        float ny = (float) (dy / length);
        float nz = (float) (dz / length);
        consumer.vertex(matrix, from[0], from[1], from[2])
                .color(0.75f, 0.75f, 0.75f, 1.0f).normal(nx, ny, nz).endVertex();
        consumer.vertex(matrix, to[0], to[1], to[2])
                .color(0.75f, 0.75f, 0.75f, 1.0f).normal(nx, ny, nz).endVertex();
    }
}
