package dev.xcolorful.cgcmixin.overrider.client.gui;

import org.jetbrains.annotations.Nullable;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.xcolorful.cgcmixin.overrider.core.ammo.GunAmmoInventory;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtraAmmoResolver;
import dev.xcolorful.cgcmixin.overrider.core.network.message.gun.C2SMessageSwitchAmmo;
import dev.xcolorful.customgun.core.api.item.AmmoProperty;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.builder.AmmoBuilder;
import dev.xcolorful.customgun.core.api.item.gun.BoltType;
import dev.xcolorful.customgun.core.api.item.gun.IGunGetter;
import dev.xcolorful.customgun.core.api.resource.ResourceApi;
import dev.xcolorful.customgun.core.api.resource.ResourceTag;
import dev.xcolorful.customgun.core.init.registry.ModItems;
import dev.xcolorful.customgun.core.resource.data.data.GunData;
import dev.xcolorful.customgun.core.resource.instance.data.AmmoIndexInstance;
import dev.xcolorful.cgcmixin.overrider.core.util.SendUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

/**
 * F03 选弹环形界面（对应上游 {@code SelectAmmoScreen}）。
 * <p>
 * 环形扇区展示可切换弹种、图标、库存数量与悬停名称；鼠标左键松开或松开切弹键确认并发送
 * {@link C2SMessageSwitchAmmo}。界面截图/布局尚未运行时验证。
 */
@NeedHumanReview
@PureAiGenerated
public final class SelectAmmoScreen extends Screen {

    private static final int RADIUS = 80;
    private static final int INNER_RADIUS = RADIUS - 32;
    private static final int OUTER_RADIUS = RADIUS + 32;
    private static final int SEGMENTS_PER_SLOT = 20;

    private final List<ResourceLocation> ammoLocations = new ArrayList<>();
    private int selectedIndex = -1;
    private boolean confirmed;

    public SelectAmmoScreen(List<ResourceLocation> ammoLocations) {
        super(Component.translatable("screen.cgcmoverrider.select_ammo"));
        this.ammoLocations.addAll(ammoLocations);
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        this.selectedIndex = -1;
        if (this.ammoLocations.isEmpty()) {
            return;
        }
        int centerX = this.width / 2;
        int centerY = this.height / 2;
        double angleStep = 2.0 * Math.PI / this.ammoLocations.size();

        LocalPlayer player = Minecraft.getInstance().player;
        ItemStack mainHand = player == null ? ItemStack.EMPTY : player.getMainHandItem();
        @Nullable IGun iGun = IGunGetter.fromItemStack(mainHand);
        GunData gunData = GunExtraAmmoResolver.getGunData(mainHand);
        var currentAmmoLocation = GunExtraAmmoResolver.getCurrentAmmoLocation(gunData, mainHand);
        int currentAmmoAmount = 0;
        if (iGun != null && gunData != null) {
            currentAmmoAmount = iGun.getMagAmmoCount(mainHand)
                    + (gunData.getBoltType() != BoltType.OPEN_BOLT ? iGun.getBarrelAmmoCount(mainHand) : 0);
        }

        for (int i = 0; i < this.ammoLocations.size(); i++) {
            var ammoLocation = this.ammoLocations.get(i);
            double startAngle = angleStep * i - Math.PI / 2.0 - angleStep / 2.0;
            double endAngle = startAngle + angleStep;
            boolean isSelected = isMouseOverSlot(mouseX, mouseY, centerX, centerY, startAngle, endAngle);
            if (isSelected) {
                this.selectedIndex = i;
            }
            int color = isSelected ? 0xA040A0FF : 0x40FFFFFF;
            drawSector(graphics.pose().last().pose(), centerX, centerY, startAngle, endAngle, color);

            double itemAngle = (startAngle + endAngle) / 2.0;
            int x = (int) (centerX + RADIUS * Math.cos(itemAngle));
            int y = (int) (centerY + RADIUS * Math.sin(itemAngle));
            ItemStack ammoItem = AmmoBuilder.create(ModItems.AMMO.get())
                    .setProperty(AmmoProperty.AMMO_LOCATION, ResourceLocation.class, ammoLocation)
                    .build();
            graphics.pose().pushPose();
            graphics.pose().translate(x, y, 0.0);
            graphics.pose().scale(2.0f, 2.0f, 1.0f);
            graphics.renderItem(ammoItem, -8, -8);
            graphics.pose().popPose();

            int amount;
            if (player != null && player.isCreative()) {
                amount = 9999;
            } else {
                int stock = player == null ? 0 : GunAmmoInventory.countAmmo(player, ammoLocation).amount();
                if (stock >= 9999) {
                    amount = 9999;
                } else {
                    amount = (ammoLocation.equals(currentAmmoLocation) ? currentAmmoAmount : 0) + stock;
                }
            }
            String amountText = String.valueOf(amount);
            int textWidth = this.font.width(amountText);
            int amountColor = amount <= 0 ? 0xFFFF0000 : 0xFFFFFFFF;
            graphics.drawString(this.font, amountText, x - textWidth / 2, y + 12, amountColor, true);

            if (isSelected) {
                String name = getAmmoDisplayName(ammoItem, ammoLocation);
                int nameWidth = this.font.width(name);
                graphics.drawString(this.font, name, this.width / 2 - nameWidth / 2,
                        this.height - 56, amountColor, true);
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static String getAmmoDisplayName(ItemStack ammoItem, ResourceLocation ammoLocation) {
        AmmoIndexInstance indexInstance = ResourceApi.getAmmoIndexInstance(ammoLocation);
        String raw;
        if (indexInstance != null) {
            raw = Component.translatable(indexInstance.getPojo().getNameLang()).getString();
        } else {
            raw = ammoItem.getHoverName().getString();
        }
        return ChatFormatting.stripFormatting(raw);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean isMouseOverSlot(int mouseX, int mouseY, int centerX, int centerY,
                                           double startAngle, double endAngle) {
        double dx = mouseX - centerX;
        double dy = mouseY - centerY;
        double dist = Math.sqrt(dx * dx + dy * dy);
        if (dist < INNER_RADIUS || dist > OUTER_RADIUS) {
            return false;
        }
        double angle = Math.atan2(dy, dx);
        if (angle < -Math.PI / 2.0) {
            angle += 2.0 * Math.PI;
        }
        double start = startAngle;
        double end = endAngle;
        if (start < -Math.PI / 2.0) {
            start += 2.0 * Math.PI;
        }
        if (end < -Math.PI / 2.0) {
            end += 2.0 * Math.PI;
        }
        if (end < start) {
            return angle >= start || angle <= end;
        }
        return angle >= start && angle <= end;
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0) {
            this.confirmSelection();
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @NeedHumanReview
    @PureAiGenerated
    public void confirmSelection() {
        if (this.confirmed) {
            return;
        }
        this.confirmed = true;
        if (this.selectedIndex >= 0 && this.selectedIndex < this.ammoLocations.size()) {
            var target = this.ammoLocations.get(this.selectedIndex);
            if (target != null && !target.equals(ResourceTag.NULL_LOCATION)) {
                SendUtils.sendMessageToServer(new C2SMessageSwitchAmmo(target));
            }
        }
        this.onClose();
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public boolean isPauseScreen() {
        return false;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void drawSector(org.joml.Matrix4f matrix, int centerX, int centerY,
                                   double startRad, double endRad, int color) {
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder buffer = tesselator.getBuilder();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        buffer.begin(VertexFormat.Mode.TRIANGLE_STRIP, DefaultVertexFormat.POSITION_COLOR);
        int a = (color >> 24) & 0xFF;
        int r = (color >> 16) & 0xFF;
        int g = (color >> 8) & 0xFF;
        int b = color & 0xFF;
        for (int i = 0; i <= SEGMENTS_PER_SLOT; i++) {
            double angle = startRad + (endRad - startRad) * i / SEGMENTS_PER_SLOT;
            float cos = (float) Math.cos(angle);
            float sin = (float) Math.sin(angle);
            float x1 = centerX + OUTER_RADIUS * cos;
            float y1 = centerY + OUTER_RADIUS * sin;
            float x2 = centerX + INNER_RADIUS * cos;
            float y2 = centerY + INNER_RADIUS * sin;
            buffer.vertex(matrix, x1, y1, 0.0f).color(r, g, b, a).endVertex();
            buffer.vertex(matrix, x2, y2, 0.0f).color(r, g, b, a).endVertex();
        }
        tesselator.end();
        RenderSystem.disableBlend();
    }
}
