package dev.xcolorful.cgcmixin.overrider.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.xcolorful.cgcmixin.overrider.client.render.paint.PaintResolver;
import dev.xcolorful.cgcmixin.overrider.client.texture.TextureOverrideResolver;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.api.event.IRenderHandEvent;
import dev.xcolorful.customgun.client.renderer.item.GunItemRenderer;
import dev.xcolorful.customgun.client.api.resource.ClientResourceApi;
import dev.xcolorful.customgun.client.resource.assets.display.GunDisplay;
import dev.xcolorful.customgun.client.resource.assets.display._LodDisplay;
import dev.xcolorful.customgun.client.resource.instance.assets.GunDisplayInstance;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * F25 静态贴图覆盖渲染接入：将枪械 {@code Extras.OverrideTexture} 解析结果应用到
 * {@code GunItemRenderer} 的贴图返回、第一人称与物品渲染路径（对应上游 {@code PaintResolver.staticOverride}）。
 * <p>
 * 仅处理静态 `OverrideTexture`；涂装系统与附件/模型部件级覆盖属于 F23/F26。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = GunItemRenderer.class, remap = false)
public abstract class GunItemRendererMixin {

    @Unique
    private static ThreadLocal<@Nullable ItemStack> CGCMOVERRIDER$CURRENT_ITEM = new ThreadLocal<>();

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "getTextureLocation", at = @At("RETURN"), cancellable = true, remap = false)
    private void cgcmoverrider$overrideTextureLocation(ItemStack gunItem,
                                                       CallbackInfoReturnable<ResourceLocation> cir) {
        ResourceLocation original = cir.getReturnValue();
        GunDisplayInstance display = ClientResourceApi.getGunDisplayInstance(gunItem);
        ResourceLocation resolved = display == null
                ? TextureOverrideResolver.resolveStaticOverride(gunItem)
                : PaintResolver.resolve(gunItem, display, original, false);
        if (resolved != null) {
            cir.setReturnValue(resolved);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "renderFirstPerson", at = @At("HEAD"), remap = false)
    private void cgcmoverrider$captureFirstPersonItem(PoseStack poseStack, IRenderHandEvent event,
                                                      ItemDisplayContext ctx, int light, float partialTick,
                                                      LocalPlayer player, ItemStack gunItem, CallbackInfo ci) {
        CGCMOVERRIDER$CURRENT_ITEM.set(gunItem);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "renderFirstPerson", at = @At("RETURN"), remap = false)
    private void cgcmoverrider$clearFirstPersonItem(PoseStack poseStack, IRenderHandEvent event,
                                                    ItemDisplayContext ctx, int light, float partialTick,
                                                    LocalPlayer player, ItemStack gunItem, CallbackInfo ci) {
        CGCMOVERRIDER$CURRENT_ITEM.remove();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Redirect(method = "renderFirstPerson",
            at = @At(value = "INVOKE",
                    target = "Ldev/xcolorful/customgun/client/resource/assets/display/GunDisplay;getTextureLocation()Lnet/minecraft/resources/ResourceLocation;"),
            remap = false)
    private ResourceLocation cgcmoverrider$overrideFirstPersonTexture(GunDisplay instance) {
        ItemStack stack = CGCMOVERRIDER$CURRENT_ITEM.get();
        ResourceLocation original = instance.getTextureLocation();
        GunDisplayInstance display = stack == null ? null : ClientResourceApi.getGunDisplayInstance(stack);
        return display == null
                ? TextureOverrideResolver.resolve(stack, original)
                : PaintResolver.resolve(stack, display, original, false);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "renderByItem", at = @At("HEAD"), remap = false)
    private void cgcmoverrider$captureItem(ItemStack gunItem, ItemDisplayContext transformType,
                                           PoseStack poseStack, MultiBufferSource bufferSource,
                                           int light, int overlay, CallbackInfo ci) {
        CGCMOVERRIDER$CURRENT_ITEM.set(gunItem);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "renderByItem", at = @At("RETURN"), remap = false)
    private void cgcmoverrider$clearItem(ItemStack gunItem, ItemDisplayContext transformType,
                                         PoseStack poseStack, MultiBufferSource bufferSource,
                                         int light, int overlay, CallbackInfo ci) {
        CGCMOVERRIDER$CURRENT_ITEM.remove();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Redirect(method = "renderByItem",
            at = @At(value = "INVOKE",
                    target = "Ldev/xcolorful/customgun/client/resource/assets/display/GunDisplay;getTextureLocation()Lnet/minecraft/resources/ResourceLocation;"),
            remap = false)
    private ResourceLocation cgcmoverrider$overrideItemTexture(GunDisplay instance) {
        ItemStack stack = CGCMOVERRIDER$CURRENT_ITEM.get();
        ResourceLocation original = instance.getTextureLocation();
        GunDisplayInstance display = stack == null ? null : ClientResourceApi.getGunDisplayInstance(stack);
        return display == null
                ? TextureOverrideResolver.resolve(stack, original)
                : PaintResolver.resolve(stack, display, original, false);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Redirect(method = "renderByItem",
            at = @At(value = "INVOKE",
                    target = "Ldev/xcolorful/customgun/client/resource/assets/display/_LodDisplay;getTextureLocation()Lnet/minecraft/resources/ResourceLocation;"),
            remap = false)
    private ResourceLocation cgcmoverrider$overrideLodItemTexture(_LodDisplay instance) {
        ItemStack stack = CGCMOVERRIDER$CURRENT_ITEM.get();
        ResourceLocation original = instance.getTextureLocation();
        GunDisplayInstance display = stack == null ? null : ClientResourceApi.getGunDisplayInstance(stack);
        return display == null
                ? TextureOverrideResolver.resolve(stack, original)
                : PaintResolver.resolve(stack, display, original, true);
    }
}
