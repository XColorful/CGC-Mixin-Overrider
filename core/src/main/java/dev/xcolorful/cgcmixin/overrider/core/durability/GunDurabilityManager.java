package dev.xcolorful.cgcmixin.overrider.core.durability;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.event.OverriderEventBus;
import dev.xcolorful.cgcmixin.overrider.core.extras.ExtrasLookup;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtraHolder;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtrasNbt;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 枪械耐久核心逻辑（对应上游 {@code GunDurabilityManager} 与 {@code MixinAbstractGunItem} 耐久条）。
 * <p>
 * 耐久伤害保存在枪械物品 NBT {@code Extras.DurabilityDamage}（{@link GunExtrasNbt#DURABILITY_DAMAGE}），
 * 配置读取自 F01 已解析的 {@code extras.durability} / {@code damage_probability} /
 * {@code remove_on_damaged} / {@code remove_delay} / {@code show_vanilla_damage_bar}。
 * 使用 {@link OverriderEventBus} 发布 {@link GunDurabilityEvent} 供后续技能系统（F12/F14）订阅。
 */
@NeedHumanReview
@PureAiGenerated
public final class GunDurabilityManager {

    private static final List<PendingRemoval> PENDING_REMOVALS = new ArrayList<>();

    private GunDurabilityManager() {
    }

    /**
     * 枪械未损坏判定（上游 {@code GunDurabilityManager.isNotBroken}）：未配置耐久上限或未达上限时可用。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static boolean isNotBroken(ItemStack gunItem) {
        GunExtraHolder extras = ExtrasLookup.getGunExtras(gunItem);
        if (extras.durability() <= 0) {
            return true;
        }
        return GunExtrasNbt.getDurabilityDamage(gunItem) < extras.durability();
    }

    /**
     * 扣除枪械耐久（对应上游 {@code GunDurabilityManager.damage}）。
     *
     * @return 本次扣减是否使枪械从可用变为损坏（用于护盾 {@code ON_SHIELD_BREAK} 等判定）
     */
    @NeedHumanReview
    @PureAiGenerated
    public static boolean damage(ItemStack gunItem, int damage, @Nullable LivingEntity entity) {
        if (gunItem.isEmpty() || damage <= 0) {
            return false;
        }
        GunExtraHolder extras = ExtrasLookup.getGunExtras(gunItem);
        int maxDurability = extras.durability();
        if (maxDurability <= 0) {
            return false;
        }
        int previousDamage = GunExtrasNbt.getDurabilityDamage(gunItem);
        int newDamage = previousDamage + damage;
        GunExtrasNbt.setDurabilityDamage(gunItem, newDamage);
        boolean broke = previousDamage < maxDurability && newDamage >= maxDurability;
        OverriderEventBus.post(new GunDurabilityEvent(DurabilityTriggerType.ON_GUN_DAMAGED,
                gunItem, entity, previousDamage, newDamage, maxDurability));
        if (broke) {
            OverriderEventBus.post(new GunDurabilityEvent(DurabilityTriggerType.ON_GUN_BROKEN,
                    gunItem, entity, previousDamage, newDamage, maxDurability));
        }
        return broke;
    }

    /**
     * 按 {@code damage_probability} 掷骰并扣除 1 点开火耐久（对应上游 {@code postShootOnce}）。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static boolean damageByShot(ItemStack gunItem, @Nullable LivingEntity shooter) {
        GunExtraHolder extras = ExtrasLookup.getGunExtras(gunItem);
        if (extras.durability() <= 0) {
            return false;
        }
        if (ThreadLocalRandom.current().nextDouble() >= extras.damageProbability()) {
            return false;
        }
        boolean broke = damage(gunItem, 1, shooter);
        if (shooter instanceof ServerPlayer player) {
            player.inventoryMenu.broadcastChanges();
        }
        return broke;
    }

    /**
     * 检查主手枪械是否已损坏且配置了 {@code remove_on_damaged}，是则按 {@code remove_delay} 登记延迟移除任务。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void updateRemove(ServerPlayer player) {
        ItemStack gunItem = player.getMainHandItem();
        if (gunItem.isEmpty() || isNotBroken(gunItem)) {
            return;
        }
        GunExtraHolder extras = ExtrasLookup.getGunExtras(gunItem);
        if (!extras.removeOnDamaged()) {
            return;
        }
        if (hasPending(player, gunItem)) {
            return;
        }
        PENDING_REMOVALS.add(new PendingRemoval(player, gunItem, Math.max(0, extras.removeDelay())));
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void onPlayerTick(ServerPlayer player) {
        updateRemove(player);
    }

    /**
     * 服务端 tick 推进延迟移除任务（对应上游 {@code ServerTickEvent.END} 递减 {@code SCHEDULED_TASKS}）。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void onServerTick() {
        if (PENDING_REMOVALS.isEmpty()) {
            return;
        }
        Iterator<PendingRemoval> iterator = PENDING_REMOVALS.iterator();
        while (iterator.hasNext()) {
            PendingRemoval task = iterator.next();
            task.remainingTicks--;
            if (task.remainingTicks > 0) {
                continue;
            }
            iterator.remove();
            if (task.gunItem.isEmpty()) {
                continue;
            }
            GunExtraHolder extras = ExtrasLookup.getGunExtras(task.gunItem);
            int maxDurability = extras.durability();
            int durabilityDamage = GunExtrasNbt.getDurabilityDamage(task.gunItem);
            task.gunItem.shrink(1);
            OverriderEventBus.post(new GunDurabilityEvent(DurabilityTriggerType.ON_GUN_REMOVED,
                    task.gunItem, task.player, durabilityDamage, durabilityDamage, maxDurability));
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void onPlayerLoggedOut(ServerPlayer player) {
        PENDING_REMOVALS.removeIf(task -> task.player.getUUID().equals(player.getUUID()));
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void clearPending() {
        PENDING_REMOVALS.clear();
    }

    /**
     * 原版耐久条可见性（对应上游 {@code isBarVisible}）：仅当 {@code show_vanilla_damage_bar} 开启且已受损。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static boolean isBarVisible(ItemStack gunItem) {
        GunExtraHolder extras = ExtrasLookup.getGunExtras(gunItem);
        return extras.showVanillaDamageBar()
                && extras.durability() > 0
                && GunExtrasNbt.getDurabilityDamage(gunItem) > 0;
    }

    /**
     * 原版耐久条宽度（对应上游 {@code getBarWidth}）。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static int getBarWidth(ItemStack gunItem) {
        GunExtraHolder extras = ExtrasLookup.getGunExtras(gunItem);
        int maxDurability = extras.durability();
        if (maxDurability <= 0) {
            return 13;
        }
        return Math.round(13.0f - (float) GunExtrasNbt.getDurabilityDamage(gunItem) * 13.0f / (float) maxDurability);
    }

    /**
     * 原版耐久条颜色（对应上游 {@code getBarColor}，按剩余耐久从红到绿）。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static int getBarColor(ItemStack gunItem) {
        GunExtraHolder extras = ExtrasLookup.getGunExtras(gunItem);
        int maxDurability = extras.durability();
        if (maxDurability <= 0) {
            return Mth.hsvToRgb(1.0f / 3.0f, 1.0f, 1.0f);
        }
        float remainingRatio = Math.max(0.0f,
                ((float) maxDurability - (float) GunExtrasNbt.getDurabilityDamage(gunItem)) / (float) maxDurability);
        return Mth.hsvToRgb(remainingRatio / 3.0f, 1.0f, 1.0f);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean hasPending(ServerPlayer player, ItemStack gunItem) {
        for (PendingRemoval task : PENDING_REMOVALS) {
            if (task.player.getUUID().equals(player.getUUID()) && task.gunItem == gunItem) {
                return true;
            }
        }
        return false;
    }

    /**
     * 单把枪械的延迟移除任务；{@code remainingTicks} 在 {@link #onServerTick()} 中逐 tick 递减。
     */
    @NeedHumanReview
    @PureAiGenerated
    private static final class PendingRemoval {
        private final ServerPlayer player;
        private final ItemStack gunItem;
        private int remainingTicks;

        private PendingRemoval(ServerPlayer player, ItemStack gunItem, int remainingTicks) {
            this.player = player;
            this.gunItem = gunItem;
            this.remainingTicks = remainingTicks;
        }
    }
}
