package dev.xcolorful.cgcmixin.overrider.client.scope;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.api.event.IRenderLevelStageEvent;
import dev.xcolorful.customgun.client.api.event.RenderLevelStage;
import dev.xcolorful.customgun.client.model.AttachmentModelObject;
import dev.xcolorful.customgun.client.model.bedrock.BedrockPart;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

import java.util.List;

/**
 * F23 客户端瞄具状态（对应上游 {@code ScopeManager} 的状态缓存部分）：
 * 记录最近一次渲染的瞄具模型、第一定位组路径与当前帧投影/视图/相机矩阵，
 * 供 F24 HUD 与后续归零/落点预测等扩展使用；上游的落点预测与锁定目标偏移未迁移。
 */
@NeedHumanReview
@PureAiGenerated
public final class ScopeManager {

    public static @Nullable AttachmentModelObject lastScopeModel;
    public static @Nullable List<BedrockPart> lastScopeViewPath;
    public static ItemStack lastGunItem = ItemStack.EMPTY;
    public static ItemStack lastAttachmentItem = ItemStack.EMPTY;
    public static @Nullable ItemDisplayContext lastTransformType;
    public static Matrix4f lastProjectionMatrix = new Matrix4f();
    public static Matrix4f lastViewMatrix = new Matrix4f();
    public static Vec3 lastCameraPos = Vec3.ZERO;
    public static int time;

    private ScopeManager() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void onClientTick() {
        time++;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void onAttachmentRender(@Nullable AttachmentModelObject model,
                                          @Nullable ItemStack gunItem,
                                          @Nullable ItemStack attachmentItem,
                                          @Nullable ItemDisplayContext transformType) {
        if (model == null || (!model.getEnableScope() && !model.getEnableSight())) {
            return;
        }
        lastScopeModel = model;
        lastScopeViewPath = model.getScopeViewPath(0);
        lastGunItem = gunItem == null ? ItemStack.EMPTY : gunItem;
        lastAttachmentItem = attachmentItem == null ? ItemStack.EMPTY : attachmentItem;
        lastTransformType = transformType;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void onRenderLevelStage(IRenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStage.AFTER_ENTITIES) {
            return;
        }
        lastProjectionMatrix = new Matrix4f(RenderSystem.getProjectionMatrix());
        lastViewMatrix = new Matrix4f(event.getModelViewMatrix());
        lastCameraPos = event.getCamera_getPosition();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void reset() {
        lastScopeModel = null;
        lastScopeViewPath = null;
        lastGunItem = ItemStack.EMPTY;
        lastAttachmentItem = ItemStack.EMPTY;
        lastTransformType = null;
        lastProjectionMatrix = new Matrix4f();
        lastViewMatrix = new Matrix4f();
        lastCameraPos = Vec3.ZERO;
        time = 0;
    }
}
