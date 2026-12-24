package dev.xcolorful.cgcmixin.overrider.client.gui;

import org.jetbrains.annotations.Nullable;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.xcolorful.cgcmixin.overrider.client.config.ClientConfig;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.extras.ExtrasLookup;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtraAmmoResolver;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtraHolder;
import dev.xcolorful.customgun.client.api.event.IRenderGuiEvent;
import dev.xcolorful.customgun.client.config.RenderConfig;
import dev.xcolorful.customgun.core.api.item.AmmoProperty;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.builder.AmmoBuilder;
import dev.xcolorful.customgun.core.api.item.gun.IGunGetter;
import dev.xcolorful.customgun.core.init.registry.ModItems;
import dev.xcolorful.customgun.core.resource.data.data.GunData;
import dev.xcolorful.customgun.core.resource.data.data.gun._HeatData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

/**
 * F24 枪械 HUD 扩展（对应上游 {@code MixinGunHudOverlay} 的附加弹药、淡出与过热条部分）。
 * <p>
 * CGC 1.20.1 只有 action bar 形式的 {@code DefaultGunHud}，没有实际的热量条渲染；
 * 本类通过 {@code RENDER_GUI_EVENT} 绘制当前弹种图标（支持 {@code hudAmmoFadeOut} 淡出）与过热条。
 * {@code show_hud=false} 通过 {@code DefaultGunHudMixin} 同时隐藏 CGC 默认 HUD；
 * {@code show_vanilla_damage_bar} 复用 F05 已实现的耐久条（{@code ItemDurabilityBarMixin}）。
 */
@NeedHumanReview
@PureAiGenerated
public final class CustomGunHudOverlay {

    private static final int AMMO_ICON_OFFSET_X = 117 + 6 + 16;
    private static final int AMMO_ICON_OFFSET_Y = 42;
    private static final int HEAT_BAR_WIDTH = 60;
    private static final int HEAT_BAR_HEIGHT = 4;

    private CustomGunHudOverlay() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void render(IRenderGuiEvent event, int screenWidth, int screenHeight) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || player.isSpectator()) {
            return;
        }
        if (!isGunHudEnabled()) {
            return;
        }
        ItemStack stack = player.getMainHandItem();
        @Nullable IGun iGun = IGunGetter.fromItemStack(stack);
        if (iGun == null) {
            return;
        }
        GunExtraHolder extras = ExtrasLookup.getGunExtras(stack);
        if (!extras.showHud()) {
            return;
        }
        GuiGraphics graphics = event.getGuiGraphics();
        GunData gunData = GunExtraAmmoResolver.getGunData(stack);
        renderAmmoIcon(graphics, screenWidth, screenHeight, iGun, gunData, stack);
        renderOverheatBar(graphics, screenWidth, screenHeight, iGun, gunData, stack, extras);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean isGunHudEnabled() {
        try {
            return RenderConfig.ENABLE_GUN_HUD == null || RenderConfig.ENABLE_GUN_HUD.get();
        } catch (RuntimeException error) {
            return true;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void renderAmmoIcon(GuiGraphics graphics, int screenWidth, int screenHeight,
                                       IGun iGun, GunData gunData, ItemStack stack) {
        var ammoLocation = GunExtraAmmoResolver.getCurrentAmmoLocation(gunData, stack);
        if (ammoLocation == null) {
            return;
        }
        var gunLocation = iGun.getGunLocation(stack);
        float alpha = GunContextManager.getAmmoDisplayAlpha(
                gunLocation == null ? null : gunLocation.toString(), ammoLocation.toString());
        if (alpha <= 0.0f) {
            return;
        }
        ItemStack ammoItem;
        try {
            ammoItem = AmmoBuilder.create(ModItems.AMMO.get())
                    .setProperty(AmmoProperty.AMMO_LOCATION, ResourceLocation.class, ammoLocation)
                    .build();
        } catch (RuntimeException error) {
            return;
        }
        if (ammoItem.isEmpty()) {
            return;
        }
        int x = screenWidth - AMMO_ICON_OFFSET_X;
        int y = screenHeight - AMMO_ICON_OFFSET_Y;
        try {
            RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, alpha);
            graphics.renderItem(ammoItem, x, y);
        } finally {
            RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void renderOverheatBar(GuiGraphics graphics, int screenWidth, int screenHeight,
                                          IGun iGun, GunData gunData, ItemStack stack, GunExtraHolder extras) {
        if (gunData == null) {
            return;
        }
        _HeatData heatData = gunData.getHeatData();
        if (heatData == null) {
            return;
        }
        boolean show = extras.showOverheatBar() != null
                ? extras.showOverheatBar() : ClientConfig.getShowOverheatBarByDefault();
        if (!show) {
            return;
        }
        float maxHeat = heatData.getMaxHeat();
        if (!Float.isFinite(maxHeat) || maxHeat <= 0.0f) {
            return;
        }
        float heat = iGun.getHeatCount(stack);
        float ratio = Mth.clamp(heat / maxHeat, 0.0f, 1.0f);
        int x = screenWidth - AMMO_ICON_OFFSET_X;
        int y = screenHeight - AMMO_ICON_OFFSET_Y - 14;
        int right = x + HEAT_BAR_WIDTH;
        int bottom = y + HEAT_BAR_HEIGHT;
        graphics.fill(x - 1, y - 1, right + 1, bottom + 1, 0x80000000);
        if (ratio > 0.0f) {
            int fillWidth = Math.max(1, Math.round(HEAT_BAR_WIDTH * ratio));
            int color = 0xFF000000 | Mth.hsvToRgb((1.0f - ratio) / 3.0f, 1.0f, 1.0f);
            graphics.fill(x, y, x + fillWidth, bottom, color);
        }
    }
}
