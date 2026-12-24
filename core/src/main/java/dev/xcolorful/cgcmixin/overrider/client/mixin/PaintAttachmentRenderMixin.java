package dev.xcolorful.cgcmixin.overrider.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.xcolorful.cgcmixin.overrider.client.render.paint.PaintResolver;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.renderer.model.AttachmentRender;
import dev.xcolorful.customgun.client.resource.assets.display.AttachmentDisplay;
import dev.xcolorful.customgun.client.resource.assets.display._LodDisplay;
import dev.xcolorful.customgun.core.api.item.IAttachment;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayDeque;

/**
 * F20 配件涂装贴图解析：在 {@code AttachmentRender.renderAttachment} 中把贴图读取重定向到
 * {@link PaintResolver#resolveAttachment}，覆盖普通与 LOD 贴图路径。
 * <p>
 * 仅处理 CGC 已安装配件的常规渲染路径（含枪模上的配件与展示框）；独立配件物品渲染
 * {@code AttachmentItemRenderer} 无枪械上下文，保持原贴图。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F20 涂装系统：AttachmentRender 普通/LOD 贴图重定向并维护当前渲染上下文栈"})
@Mixin(value = AttachmentRender.class, remap = false)
public abstract class PaintAttachmentRenderMixin {

    @NeedHumanReview
    @PureAiGenerated
    private record Context(ItemStack gun, ResourceLocation attachmentLocation) {
    }

    @Unique
    private static final ThreadLocal<ArrayDeque<Context>> CGCMOVERRIDER$PAINT_CONTEXT =
            ThreadLocal.withInitial(ArrayDeque::new);

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "renderAttachment", at = @At("HEAD"), remap = false)
    private static void cgcmoverrider$pushPaintContext(PoseStack poseStack,
                                                       ItemDisplayContext transformType,
                                                       int light, int overlay,
                                                       ItemStack gunItem,
                                                       IAttachment iAttachment,
                                                       ItemStack attachmentItem,
                                                       CallbackInfo ci) {
        ResourceLocation location = iAttachment == null ? null : iAttachment.getAttachmentLocation(attachmentItem);
        CGCMOVERRIDER$PAINT_CONTEXT.get().push(new Context(gunItem, location));
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "renderAttachment", at = @At("RETURN"), remap = false)
    private static void cgcmoverrider$popPaintContext(PoseStack poseStack,
                                                      ItemDisplayContext transformType,
                                                      int light, int overlay,
                                                      ItemStack gunItem,
                                                      IAttachment iAttachment,
                                                      ItemStack attachmentItem,
                                                      CallbackInfo ci) {
        ArrayDeque<Context> stack = CGCMOVERRIDER$PAINT_CONTEXT.get();
        if (!stack.isEmpty()) {
            stack.pop();
        }
        if (stack.isEmpty()) {
            CGCMOVERRIDER$PAINT_CONTEXT.remove();
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @Redirect(method = "renderAttachment",
            at = @At(value = "INVOKE",
                    target = "Ldev/xcolorful/customgun/client/resource/assets/display/AttachmentDisplay;getTextureLocation()Lnet/minecraft/resources/ResourceLocation;"),
            remap = false)
    private static ResourceLocation cgcmoverrider$paintAttachmentTexture(AttachmentDisplay display) {
        ResourceLocation original = display.getTextureLocation();
        Context context = CGCMOVERRIDER$PAINT_CONTEXT.get().peek();
        if (context == null) {
            return original;
        }
        return PaintResolver.resolveAttachment(context.gun(), context.attachmentLocation(), original, false);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Redirect(method = "renderAttachment",
            at = @At(value = "INVOKE",
                    target = "Ldev/xcolorful/customgun/client/resource/assets/display/_LodDisplay;getTextureLocation()Lnet/minecraft/resources/ResourceLocation;"),
            remap = false)
    private static ResourceLocation cgcmoverrider$paintAttachmentLodTexture(_LodDisplay display) {
        ResourceLocation original = display.getTextureLocation();
        Context context = CGCMOVERRIDER$PAINT_CONTEXT.get().peek();
        if (context == null) {
            return original;
        }
        return PaintResolver.resolveAttachment(context.gun(), context.attachmentLocation(), original, true);
    }
}
