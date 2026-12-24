package dev.xcolorful.cgcmixin.overrider.client.gui.tooltip;

import dev.xcolorful.cgcmixin.overrider.CgcmOverrider;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.extras.AttachmentExtraHolder;
import dev.xcolorful.cgcmixin.overrider.core.extras.ExtrasLookup;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtraAmmo;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtraAmmoResolver;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtrasNbt;
import dev.xcolorful.cgcmixin.overrider.core.extras.SwitchAmmoCondition;
import dev.xcolorful.customgun.client.api.gui.tooltip.BaseTooltipContext;
import dev.xcolorful.customgun.client.gui.tooltip.ammo.ClientAmmoTooltip;
import dev.xcolorful.customgun.client.gui.tooltip.attachment.ClientAttachmentTooltip;
import dev.xcolorful.customgun.client.gui.tooltip.gun.ClientGunTooltip;
import dev.xcolorful.customgun.core.api.item.IAmmo;
import dev.xcolorful.customgun.core.api.minecraft.Color64;
import dev.xcolorful.customgun.core.gui.tooltip.ammo.AmmoTooltip;
import dev.xcolorful.customgun.core.resource.data.data.GunData;
import dev.xcolorful.customgun.core.resource.data.data.gun._BulletData;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * F27 Tooltip 扩展内容生成与缓存：为 CGC 空实现的 Tooltip 部件提供自定义子弹数据、
 * 配件多弹种/切弹条件与弹药数量/特性文本，并按 Context 弱引用缓存拆分后的文本行。
 * <p>
 * 渲染位置由 {@code Client*Tooltip#renderText(int, int)} 末尾注入，高度由对应 Part 的
 * {@code measureHeight} 注入；F02 的 {@code tooltip_hide_flags} 仍由既有
 * {@code ClientGunTooltipContextMixin} 处理，未在此重复实现。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F27 Tooltip 扩展：文本内容与缓存集中在此，Mixin 只负责挂接与布局"})
public final class TooltipExtensionHelper {

    private static final int MAX_LINE_WIDTH = 190;
    private static final int LINE_HEIGHT = 10;
    private static final int LINE_SPACING = 2;
    private static final int GUN_COLOR = Color64.fromChatFormatting(ChatFormatting.GRAY).getRGB();
    private static final int ATTACHMENT_COLOR = Color64.fromChatFormatting(ChatFormatting.GRAY).getRGB();
    private static final int AMMO_COLOR = Color64.fromChatFormatting(ChatFormatting.GRAY).getRGB();

    private static final Map<Object, List<FormattedCharSequence>> LINES =
            Collections.synchronizedMap(new WeakHashMap<>());

    private TooltipExtensionHelper() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void buildGunBaseInfo(ClientGunTooltip.Context context, Font font) {
        try {
            List<FormattedCharSequence> lines = new ArrayList<>();
            ItemStack gunItem = context.gunTooltip.gunItem();
            GunData gunData = context.gunIndexInstance != null
                    ? context.gunIndexInstance.getGunData()
                    : GunExtraAmmoResolver.getGunData(gunItem);
            _BulletData bullet = GunExtraAmmoResolver.getCurrentBulletData(gunData, gunItem);
            if (bullet != null) {
                appendSplit(lines, Component.translatable("tooltip.cgcmoverrider.bullet.damage",
                        formatFloat(bullet.getDisplayDamage())), font);
                int overrideAmount = GunExtrasNbt.getOverrideBulletAmount(gunItem);
                int bulletAmount = overrideAmount > 0 ? overrideAmount : bullet.getBulletSplitAmount();
                appendSplit(lines, Component.translatable("tooltip.cgcmoverrider.bullet.amount",
                        bulletAmount), font);
                appendSplit(lines, Component.translatable("tooltip.cgcmoverrider.bullet.speed",
                        formatFloat(bullet.getBulletSpeed())), font);
                appendSplit(lines, Component.translatable("tooltip.cgcmoverrider.bullet.pierce",
                        bullet.getPierceCount()), font);
                if (bullet.isFireAspect()) {
                    appendSplit(lines, Component.translatable("tooltip.cgcmoverrider.bullet.fire_aspect",
                            bullet.getFireAspectSeconds()), font);
                }
            }
            put(context, lines);
        } catch (RuntimeException error) {
            CgcmOverrider.LOGGER.warn("[cgcmoverrider] Failed to build gun tooltip extension: {}",
                    error.getMessage());
            put(context, List.of());
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void buildAttachmentBaseInfo(ClientAttachmentTooltip.Context context, Font font) {
        try {
            List<FormattedCharSequence> lines = new ArrayList<>();
            AttachmentExtraHolder extras = ExtrasLookup.getAttachmentExtras(
                    context.attachmentTooltip.attachmentLocation());
            if (extras.ammoTypes() != null && !extras.ammoTypes().isEmpty()) {
                List<String> ammoIds = new ArrayList<>();
                for (GunExtraAmmo entry : extras.ammoTypes()) {
                    if (entry != null && entry.ammoId() != null) {
                        ammoIds.add(entry.ammoId().toString());
                    }
                }
                if (!ammoIds.isEmpty()) {
                    appendSplit(lines, Component.translatable("tooltip.cgcmoverrider.attachment.ammo_types",
                            String.join(", ", ammoIds)), font);
                }
            }
            SwitchAmmoCondition condition = extras.switchAmmoCondition();
            if (condition != null && condition != SwitchAmmoCondition.NONE) {
                appendSplit(lines, Component.translatable("tooltip.cgcmoverrider.attachment.switch_ammo_condition",
                        condition.name().toLowerCase(Locale.ROOT)), font);
            }
            put(context, lines);
        } catch (RuntimeException error) {
            CgcmOverrider.LOGGER.warn("[cgcmoverrider] Failed to build attachment tooltip extension: {}",
                    error.getMessage());
            put(context, List.of());
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void buildAmmoEnchantmentInfo(ClientAmmoTooltip.Context context, Font font) {
        try {
            List<FormattedCharSequence> lines = new ArrayList<>();
            AmmoTooltip ammoTooltip = context.ammoTooltip;
            IAmmo iAmmo = ammoTooltip.iAmmo();
            ItemStack ammoItem = ammoTooltip.ammoItem();
            appendSplit(lines, Component.translatable("tooltip.cgcmoverrider.ammo.count",
                    ammoTooltip.ammoCount()), font);
            if (ammoTooltip.ammoLevel() > 0) {
                appendSplit(lines, Component.translatable("tooltip.cgcmoverrider.ammo.level",
                        ammoTooltip.ammoLevel()), font);
            }
            int maxStack = iAmmo.getAmmoMaxStackSize(ammoItem);
            if (maxStack > 0) {
                appendSplit(lines, Component.translatable("tooltip.cgcmoverrider.ammo.max_stack",
                        maxStack), font);
            }
            if (iAmmo.hasInfiniteFeed(ammoItem)) {
                appendSplit(lines, Component.translatable("tooltip.cgcmoverrider.ammo.infinite_feed"), font);
            }
            if (iAmmo.isAlmightyAmmo(ammoItem)) {
                appendSplit(lines, Component.translatable("tooltip.cgcmoverrider.ammo.almighty"), font);
            }
            put(context, lines);
        } catch (RuntimeException error) {
            CgcmOverrider.LOGGER.warn("[cgcmoverrider] Failed to build ammo tooltip extension: {}",
                    error.getMessage());
            put(context, List.of());
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static int getHeight(Object context, BaseTooltipContext<?> tooltipContext) {
        List<FormattedCharSequence> lines = getLines(context);
        if (lines.isEmpty()) {
            return 0;
        }
        Font font = Minecraft.getInstance().font;
        for (FormattedCharSequence line : lines) {
            tooltipContext.widenMaxWidth(font.width(line));
        }
        return lines.size() * (LINE_HEIGHT + LINE_SPACING);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void renderGunBaseInfo(ClientGunTooltip.Context context, int startX, int startY) {
        render(context, context, startX, startY, GUN_COLOR);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void renderAttachmentBaseInfo(ClientAttachmentTooltip.Context context, int startX, int startY) {
        render(context, context, startX, startY, ATTACHMENT_COLOR);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void renderAmmoEnchantmentInfo(ClientAmmoTooltip.Context context, int startX, int startY) {
        render(context, context, startX, startY, AMMO_COLOR);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void render(Object context, BaseTooltipContext<?> tooltipContext,
                               int startX, int startY, int color) {
        List<FormattedCharSequence> lines = getLines(context);
        int currentY = startY;
        for (FormattedCharSequence line : lines) {
            currentY += LINE_SPACING;
            tooltipContext.drawText(line, startX, currentY, color);
            currentY += LINE_HEIGHT;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void clearCache() {
        LINES.clear();
    }

    @NeedHumanReview
    @PureAiGenerated
    private static List<FormattedCharSequence> getLines(Object context) {
        List<FormattedCharSequence> lines = LINES.get(context);
        return lines == null ? List.of() : lines;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void put(Object context, List<FormattedCharSequence> lines) {
        LINES.put(context, List.copyOf(lines));
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void appendSplit(List<FormattedCharSequence> lines, Component component, Font font) {
        List<FormattedCharSequence> split = font.split(component, MAX_LINE_WIDTH);
        if (!split.isEmpty()) {
            lines.addAll(split);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static String formatFloat(float value) {
        if (Math.abs(value - Math.rint(value)) < 0.0001f) {
            return String.valueOf((int) Math.rint(value));
        }
        return String.format(Locale.ROOT, "%.2f", value);
    }
}
