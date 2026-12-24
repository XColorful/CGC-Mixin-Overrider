package dev.xcolorful.cgcmixin.overrider.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.xcolorful.cgcmixin.overrider.client.config.ClientConfig;
import dev.xcolorful.cgcmixin.overrider.client.render.hook.ModelRenderHooks;
import dev.xcolorful.cgcmixin.overrider.client.render.surface.SurfaceBoneAnchor;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.api.event.IRenderHandEvent;
import dev.xcolorful.customgun.client.api.resource.ClientResourceApi;
import dev.xcolorful.customgun.client.model.GunModelObject;
import dev.xcolorful.customgun.client.renderer.item.GunItemRenderer;
import dev.xcolorful.customgun.client.resource.instance.assets.GunDisplayInstance;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * F26/F21 第一人称枪模渲染钩子：在 CGC {@code GunItemRenderer.renderFirstPerson} 前后通知
 * {@link ModelRenderHooks} 回调，并在动画状态机更新后捕获屏幕骨骼相机锚点；
 * 第一人称手臂本身仍由 CGC {@code HandRender} 处理。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = GunItemRenderer.class, remap = false)
public abstract class GunFirstPersonRenderMixin {

    @Unique
    private static final ThreadLocal<Deque<Boolean>> CGCMOVERRIDER$DRAW_STACK =
            ThreadLocal.withInitial(ArrayDeque::new);

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "renderFirstPerson", at = @At("HEAD"), remap = false)
    private void cgcmoverrider$beforeFirstPersonRender(PoseStack poseStack,
                                                       IRenderHandEvent event,
                                                       ItemDisplayContext ctx,
                                                       int light, float partialTick,
                                                       LocalPlayer player, ItemStack gunItem,
                                                       CallbackInfo ci) {
        CGCMOVERRIDER$DRAW_STACK.get().push(SurfaceBoneAnchor.beginDraw(gunItem, ctx, true));
        if (!ClientConfig.getEnableRenderFunc()) {
            return;
        }
        GunModelObject model = resolveModel(gunItem);
        if (model != null) {
            ModelRenderHooks.dispatchFirstPersonRenderBefore(model, gunItem, poseStack, ctx,
                    light, OverlayTexture.NO_OVERLAY);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "renderFirstPerson",
            at = @At(value = "INVOKE",
                    target = "Ldev/xcolorful/customgun/client/animation/statemachine/LuaAnimStateMachine;update()V",
                    shift = At.Shift.AFTER),
            remap = false)
    private void cgcmoverrider$captureSurfaceBone(PoseStack poseStack,
                                                  IRenderHandEvent event,
                                                  ItemDisplayContext ctx,
                                                  int light, float partialTick,
                                                  LocalPlayer player, ItemStack gunItem,
                                                  CallbackInfo ci) {
        GunDisplayInstance display = ClientResourceApi.getGunDisplayInstance(gunItem);
        GunModelObject model = display == null ? null : display.getGunModel();
        if (model != null) {
            SurfaceBoneAnchor.capture(gunItem, player, partialTick, ctx, model);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "renderFirstPerson", at = @At("RETURN"), remap = false)
    private void cgcmoverrider$afterFirstPersonRender(PoseStack poseStack,
                                                      IRenderHandEvent event,
                                                      ItemDisplayContext ctx,
                                                      int light, float partialTick,
                                                      LocalPlayer player, ItemStack gunItem,
                                                      CallbackInfo ci) {
        Deque<Boolean> stack = CGCMOVERRIDER$DRAW_STACK.get();
        if (!stack.isEmpty()) {
            SurfaceBoneAnchor.endDraw(stack.pop());
        }
        if (!ClientConfig.getEnableRenderFunc()) {
            return;
        }
        GunModelObject model = resolveModel(gunItem);
        if (model != null) {
            ModelRenderHooks.dispatchFirstPersonRenderAfter(model, gunItem, poseStack, ctx,
                    light, OverlayTexture.NO_OVERLAY);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static GunModelObject resolveModel(ItemStack gunItem) {
        GunDisplayInstance displayInstance = ClientResourceApi.getGunDisplayInstance(gunItem);
        return displayInstance == null ? null : displayInstance.getGunModel();
    }
}
