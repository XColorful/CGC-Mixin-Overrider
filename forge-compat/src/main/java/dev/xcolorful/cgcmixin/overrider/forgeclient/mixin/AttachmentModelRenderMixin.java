package dev.xcolorful.cgcmixin.overrider.forgeclient.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.xcolorful.cgcmixin.overrider.client.scope.ScopeLensComposition;
import dev.xcolorful.cgcmixin.overrider.client.scope.ScopeManager;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.model.AttachmentModelObject;
import dev.xcolorful.customgun.client.model._AttachmentModelRender;
import dev.xcolorful.customgun.client.model.bedrock.BedrockPart;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/**
 * F23 瞄具渲染状态接入：在 CGC {@code _AttachmentModelRender} 渲染附件模型时记录
 * 当前瞄具模型/定位组路径，并在目镜与准心负责方法前后维护
 * {@link ScopeLensComposition} 的合成/准心绘制状态。
 * <p>
 * 仅做状态跟踪，不改变 CGC 原有模板渲染流程；所有方法均为 CGC 自有方法名，使用 {@code remap = false}。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = _AttachmentModelRender.class, remap = false)
public abstract class AttachmentModelRenderMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "render", at = @At("HEAD"), remap = false)
    private static void cgcmoverrider$beforeAttachmentModelRender(AttachmentModelObject _this,
                                                                  PoseStack matrixStack,
                                                                  ItemDisplayContext transformType,
                                                                  RenderType renderType,
                                                                  int light, int overlay,
                                                                  ItemStack gunItem,
                                                                  ItemStack attachmentItem,
                                                                  CallbackInfo ci) {
        ScopeManager.onAttachmentRender(_this, gunItem, attachmentItem, transformType);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "renderOcularAndDivision", at = @At("HEAD"), remap = false)
    private static void cgcmoverrider$beforeOcularAndDivision(AttachmentModelObject _this,
                                                              PoseStack matrixStack,
                                                              ItemDisplayContext transformType,
                                                              RenderType renderType,
                                                              int light, int overlay,
                                                              boolean selective,
                                                              CallbackInfo ci) {
        ScopeLensComposition.beginComposition();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "renderOcularAndDivision", at = @At("RETURN"), remap = false)
    private static void cgcmoverrider$afterOcularAndDivision(AttachmentModelObject _this,
                                                             PoseStack matrixStack,
                                                             ItemDisplayContext transformType,
                                                             RenderType renderType,
                                                             int light, int overlay,
                                                             boolean selective,
                                                             CallbackInfo ci) {
        ScopeLensComposition.endComposition();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "renderDivisionOnly", at = @At("HEAD"), remap = false)
    private static void cgcmoverrider$beforeDivisionOnly(AttachmentModelObject _this,
                                                         PoseStack matrixStack,
                                                         ItemDisplayContext transformType,
                                                         RenderType renderType,
                                                         int light, int overlay,
                                                         CallbackInfo ci) {
        ScopeLensComposition.beginComposition();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "renderDivisionOnly", at = @At("RETURN"), remap = false)
    private static void cgcmoverrider$afterDivisionOnly(AttachmentModelObject _this,
                                                        PoseStack matrixStack,
                                                        ItemDisplayContext transformType,
                                                        RenderType renderType,
                                                        int light, int overlay,
                                                        CallbackInfo ci) {
        ScopeLensComposition.endComposition();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "renderDivision", at = @At("HEAD"), remap = false)
    private static void cgcmoverrider$beforeDivision(AttachmentModelObject _this,
                                                     PoseStack matrixStack,
                                                     ItemDisplayContext transformType,
                                                     RenderType renderType,
                                                     int light, int overlay,
                                                     List<BedrockPart> divisionNodePath,
                                                     CallbackInfo ci) {
        ScopeLensComposition.beginDivisionDraw();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "renderDivision", at = @At("RETURN"), remap = false)
    private static void cgcmoverrider$afterDivision(AttachmentModelObject _this,
                                                    PoseStack matrixStack,
                                                    ItemDisplayContext transformType,
                                                    RenderType renderType,
                                                    int light, int overlay,
                                                    List<BedrockPart> divisionNodePath,
                                                    CallbackInfo ci) {
        ScopeLensComposition.endDivisionDraw();
    }
}
