package dev.xcolorful.cgcmixin.overrider.core.paint;

import dev.xcolorful.cgcmixin.overrider.CgcmOverrider;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtrasNbt;
import dev.xcolorful.customgun.core.api.item.gun.IGunGetter;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * F20 枪械 UUID 维护（对应上游 {@code GunExtras.checkUUID} / {@code getUUID}）。
 * <p>
 * 涂装更新以枪械实例 UUID 绑定目标，首次登录/主手 tick 时为缺少 UUID 的枪械写入
 * {@code Extras.GunUUID}（同时兼容读取旧键 {@code Gun_UUID}）。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F20 涂装系统：枪械实例 UUID 生成与读取，用于服务端涂装目标校验"})
public final class PaintUuidService {

    private PaintUuidService() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean ensureGunUuid(ItemStack gunItem) {
        if (gunItem == null || gunItem.isEmpty() || IGunGetter.fromItemStack(gunItem) == null) {
            return false;
        }
        String existing = GunExtrasNbt.getGunUuid(gunItem);
        if (existing != null && !existing.isEmpty()) {
            if (!GunExtrasNbt.hasGunUuidKey(gunItem)) {
                // 旧键 Gun_UUID 迁移到上游实际使用的 GunUUID 键，避免重复生成。
                GunExtrasNbt.removeGunKey(gunItem, "Gun_UUID");
                GunExtrasNbt.setGunUuid(gunItem, existing);
                CgcmOverrider.LOGGER.info("[cgcmoverrider-debug] paint uuid migrated value={}", existing);
                return true;
            }
            return false;
        }
        String generated = UUID.randomUUID().toString();
        GunExtrasNbt.setGunUuid(gunItem, generated);
        CgcmOverrider.LOGGER.info("[cgcmoverrider-debug] paint uuid assigned value={}", generated);
        return true;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable String getGunUuid(ItemStack gunItem) {
        return GunExtrasNbt.getGunUuid(gunItem);
    }
}
