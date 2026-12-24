package dev.xcolorful.cgcmixin.overrider.core.paint;

import dev.xcolorful.customgun.core.util.InventoryUtils;
import dev.xcolorful.cgcmixin.overrider.CgcmOverrider;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.config.ServerConfig;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtrasNbt;
import dev.xcolorful.cgcmixin.overrider.core.metadata.IndexMetadata;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.attachment.AttachmentCategory;
import dev.xcolorful.customgun.core.api.item.gun.IGunGetter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * F20 服务端涂装更新校验与应用（对应上游 {@code PaintUpdateHandler}）。
 * <p>
 * CGC 中配件标签位于枪械根标签的 {@code Attachment_MODULE} 复合标签；校验槽位、枪械 UUID、
 * MODULE 配件位置与标签存在后写入 {@code Extras.Paint}，并通过
 * {@link IGun#setAttachmentCustomDataTag} 持久化。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F20 涂装系统：服务端涂装更新校验与写入，含服务端配置开关与调试日志"})
public final class PaintUpdateHandler {

    private PaintUpdateHandler() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean apply(@Nullable ServerPlayer player, @Nullable PaintUpdate update) {
        if (player == null || update == null) {
            return false;
        }
        String playerName = player.getGameProfile().getName();
        if (!ServerConfig.getEnablePaintSystem()) {
            CgcmOverrider.LOGGER.info("[cgcmoverrider-debug] paint update rejected reason=disabled player={} slot={}",
                    playerName, update.slot());
            return false;
        }
        if (InventoryUtils.getSelectedSlot(player.getInventory()) != update.slot()) {
            CgcmOverrider.LOGGER.info("[cgcmoverrider-debug] paint update rejected reason=slot player={} target={} selected={}",
                    playerName, update.slot(), InventoryUtils.getSelectedSlot(player.getInventory()));
            return false;
        }
        ItemStack gun = player.getInventory().getItem(update.slot());
        @Nullable IGun accessor = IGunGetter.fromItemStack(gun);
        if (accessor == null) {
            CgcmOverrider.LOGGER.info("[cgcmoverrider-debug] paint update rejected reason=not_gun player={} slot={}",
                    playerName, update.slot());
            return false;
        }
        String actualUuid = GunExtrasNbt.getGunUuid(gun);
        if (actualUuid == null || !update.gunUuid().equals(actualUuid)) {
            CgcmOverrider.LOGGER.info("[cgcmoverrider-debug] paint update rejected reason=uuid player={} expected={} actual={}",
                    playerName, update.gunUuid(), actualUuid);
            return false;
        }
        AttachmentCategory module = IndexMetadata.getModuleCategory();
        if (module == null) {
            CgcmOverrider.LOGGER.warn("[cgcmoverrider-debug] paint update rejected reason=missing_module_category player={}",
                    playerName);
            return false;
        }
        ItemStack attachment = accessor.getAttachment(gun, module);
        if (attachment.isEmpty()
                || !update.moduleLocation().equals(accessor.getAttachmentLocation(gun, module))) {
            CgcmOverrider.LOGGER.info("[cgcmoverrider-debug] paint update rejected reason=module player={} expected={} actual={}",
                    playerName, update.moduleLocation(), accessor.getAttachmentLocation(gun, module));
            return false;
        }
        CompoundTag tag = accessor.getAttachmentCustomDataTag(gun, module);
        if (tag == null) {
            CgcmOverrider.LOGGER.info("[cgcmoverrider-debug] paint update rejected reason=missing_tag player={} module={}",
                    playerName, update.moduleLocation());
            return false;
        }
        boolean removeDefaultTag = update.state().isDefault()
                && tag.contains("Extras", Tag.TAG_COMPOUND)
                && tag.getCompound("Extras").contains("Paint");
        if (!removeDefaultTag && PaintState.read(tag).equals(update.state())) {
            return true;
        }
        update.state().write(tag);
        accessor.setAttachmentCustomDataTag(gun, module, tag);
        player.getInventory().setChanged();
        player.containerMenu.broadcastChanges();
        CgcmOverrider.LOGGER.info("[cgcmoverrider-debug] paint update applied player={} slot={} uuid={} module={} default={}",
                playerName, update.slot(), update.gunUuid(), update.moduleLocation(), update.state().isDefault());
        return true;
    }
}
