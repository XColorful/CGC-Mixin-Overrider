package dev.xcolorful.cgcmixin.overrider.core.feature;

import dev.xcolorful.cgcmixin.overrider.CgcmOverrider;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.extras.Extras;
import dev.xcolorful.cgcmixin.overrider.core.metadata.IndexMetadata;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.core.api.init.registry.IRegistrar;
import dev.xcolorful.customgun.core.api.init.registry.IRegistryObject;
import dev.xcolorful.customgun.core.api.item.attachment.AttachmentCategory;
import dev.xcolorful.customgun.core.api.item.gun.FireModeType;
import dev.xcolorful.customgun.core.api.minecraft.tab.AttachmentTab;
import dev.xcolorful.customgun.core.api.minecraft.tab.GunTab;
import dev.xcolorful.customgun.core.api.resource.ResourceApi;
import dev.xcolorful.customgun.core.init.registry.ModCreativeTabs;
import dev.xcolorful.customgun.core.resource.data.data.GunData;
import dev.xcolorful.customgun.core.resource.data.index.AttachmentIndex;
import dev.xcolorful.customgun.core.resource.data.index.GunIndex;
import dev.xcolorful.customgun.core.resource.instance.data.AttachmentIndexInstance;
import dev.xcolorful.customgun.core.resource.instance.data.GunIndexInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

/**
 * Overrider 新增的「杂项」（misc）与「模块」（module）创造模式物品页
 * （对应上游 {@code TACZExpandsCommon.generateMiscItems/generateModuleItems} 与两个 DeferredRegister 创造页）。
 * <p>
 * 使用 CGC 的 {@link IRegistrar} 创造页注册接口；注册名称为 {@code cgcmoverrider:misc} 与
 * {@code cgcmoverrider:module}。图标暂时使用原版物品（不使用上游美术资产）。
 */
@NeedHumanReview
@PureAiGenerated
public final class OverriderCreativeTabs {

    public static final IRegistrar<CreativeModeTab> TABS = CustomGun.getRegistrarFactory().createCreativeTabs(CgcmOverrider.MOD_ID);

    public static final IRegistryObject<CreativeModeTab> MISC_TAB = TABS.register("misc", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.cgcmoverrider.misc"))
            .withTabsBefore(ModCreativeTabs.GUN_MG_TAB.getRegistryName())
            .icon(() -> new ItemStack(Items.CHEST))
            .displayItems((parameters, output) -> output.acceptAll(buildMiscItems()))
            .withSearchBar()
            .build()
    );

    public static final IRegistryObject<CreativeModeTab> MODULE_TAB = TABS.register("module", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.cgcmoverrider.module"))
            .withTabsBefore(ModCreativeTabs.ATTACHMENT_LASER_TAB.getRegistryName())
            .icon(() -> new ItemStack(Items.REDSTONE))
            .displayItems((parameters, output) -> output.acceptAll(buildModuleItems()))
            .withSearchBar()
            .build()
    );

    private OverriderCreativeTabs() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void registerAll(Object eventBus) {
        TABS.registerAll(eventBus);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static List<ItemStack> buildMiscItems() {
        List<ItemStack> items = new ArrayList<>();
        ResourceApi.getAllGunIndexInstance().stream().sorted(GunTab.indexSort()).forEach(entry -> {
            GunIndexInstance gunIndexInstance = entry.getValue();
            GunIndex gunIndex = gunIndexInstance.getPojo();
            if (gunIndex.getHideInGame() || !Extras.getIndexExtras(gunIndex).misc()) {
                return;
            }
            GunData gunData = gunIndexInstance.getGunData();
            List<FireModeType> fireModeTypes = gunData.getFireModeTypes();
            if (fireModeTypes == null || fireModeTypes.isEmpty()) {
                return;
            }
            items.add(GunTab.buildGunItem(entry.getKey(), fireModeTypes.get(0), gunData.getDefaultMagSize()));
        });
        ResourceApi.getAllAttachmentIndexInstance().stream().sorted(AttachmentTab.indexSort()).forEach(entry -> {
            AttachmentIndexInstance attachmentIndexInstance = entry.getValue();
            AttachmentIndex attachmentIndex = attachmentIndexInstance.getPojo();
            if (attachmentIndex.getHideInGame() || !Extras.getIndexExtras(attachmentIndex).misc()) {
                return;
            }
            items.add(AttachmentTab.buildAttachmentItem(entry.getKey(), attachmentIndex.getAttachmentCategory()));
        });
        return items;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static List<ItemStack> buildModuleItems() {
        AttachmentCategory moduleCategory = IndexMetadata.getModuleCategory();
        if (moduleCategory == null) {
            return List.of();
        }
        List<ItemStack> items = new ArrayList<>();
        ResourceApi.getAllAttachmentIndexInstance().stream().sorted(AttachmentTab.indexSort()).forEach(entry -> {
            AttachmentIndex attachmentIndex = entry.getValue().getPojo();
            if (attachmentIndex.getHideInGame()
                    || attachmentIndex.getAttachmentCategory() != moduleCategory
                    || Extras.getIndexExtras(attachmentIndex).misc()) {
                return;
            }
            items.add(AttachmentTab.buildAttachmentItem(entry.getKey(), moduleCategory));
        });
        return items;
    }
}
