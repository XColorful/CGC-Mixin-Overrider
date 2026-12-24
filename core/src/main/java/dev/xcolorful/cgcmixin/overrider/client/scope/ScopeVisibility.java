package dev.xcolorful.cgcmixin.overrider.client.scope;

import org.jetbrains.annotations.Nullable;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.api.entity.shooter.ILocalShooterGetter;
import dev.xcolorful.customgun.client.api.resource.ClientResourceApi;
import dev.xcolorful.customgun.client.resource.instance.data.ClientAttachmentIndexInstance;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.attachment.AttachmentCategory;
import dev.xcolorful.customgun.core.api.item.gun.IGunGetter;
import dev.xcolorful.customgun.core.api.resource.ResourceTag;
import dev.xcolorful.customgun.core.resource.data.data.attachment._ScopeData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;

/**
 * F23 瞄具镜片渲染门控（对应上游 {@code ScopeVisibility}）：
 * 仅在高级渲染启用、第一人称、未隐藏 GUI、非旁观/睡眠、相机为本地玩家、瞄准进度大于 0
 * 且主手枪械安装了启用 scope 的瞄具时生效。
 */
@NeedHumanReview
@PureAiGenerated
public final class ScopeVisibility {

    private ScopeVisibility() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean visible() {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        return player != null && visible(player, minecraft);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean gate(boolean advanced) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (!advanced || player == null || minecraft.level == null
                || !minecraft.options.getCameraType().isFirstPerson()
                || minecraft.options.hideGui
                || (minecraft.gameMode != null && minecraft.gameMode.getPlayerMode() == GameType.SPECTATOR)
                || player.isSpectator()
                || player.isSleeping()
                || minecraft.getCameraEntity() != player
                || !visible(player, minecraft)) {
            return false;
        }
        ItemStack stack = player.getMainHandItem();
        @Nullable IGun gun = IGunGetter.fromItemStack(stack);
        if (gun == null) {
            return false;
        }
        var location = gun.getAttachmentLocation(stack, AttachmentCategory.SCOPE);
        if (location.equals(ResourceTag.NULL_LOCATION)) {
            location = gun.getBuiltinAttachmentLocation(stack, AttachmentCategory.SCOPE);
        }
        if (location.equals(ResourceTag.NULL_LOCATION)) {
            return false;
        }
        ClientAttachmentIndexInstance instance = ClientResourceApi.getClientAttachmentIndexInstance(location);
        if (instance == null) {
            return false;
        }
        _ScopeData scopeData = instance.getAttachmentData().getScopeData();
        return scopeData != null && scopeData.getEnableScope();
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean visible(LocalPlayer player, Minecraft minecraft) {
        return ILocalShooterGetter.fromLocalPlayer(player)
                .cgc$getRenderAimingProgress(minecraft.getFrameTime()) > 0.0f;
    }
}
