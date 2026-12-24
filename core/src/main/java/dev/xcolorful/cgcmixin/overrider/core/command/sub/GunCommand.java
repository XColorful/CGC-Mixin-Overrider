package dev.xcolorful.cgcmixin.overrider.core.command.sub;

import dev.xcolorful.customgun.core.api.minecraft.command.CommandArgument;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.xcolorful.cgcmixin.overrider.CgcmOverrider;
import dev.xcolorful.cgcmixin.overrider.core.ammo.GunAmmoSwitchService;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.command.OverriderCommands;
import dev.xcolorful.cgcmixin.overrider.core.flashlight.FlashlightResolver;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtraAmmoResolver;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtrasNbt;
import dev.xcolorful.cgcmixin.overrider.core.metadata.IndexMetadata;
import dev.xcolorful.cgcmixin.overrider.core.paint.PaintState;
import dev.xcolorful.cgcmixin.overrider.core.flashlight.FlashlightService;
import dev.xcolorful.cgcmixin.overrider.core.scope.ScopeExtrasResolver;
import dev.xcolorful.cgcmixin.overrider.core.underbarrel.GunUnderBarrelResolver;
import dev.xcolorful.cgcmixin.overrider.core.underbarrel.GunUnderBarrelService;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.attachment.AttachmentCategory;
import dev.xcolorful.customgun.core.api.item.gun.IGunGetter;
import dev.xcolorful.customgun.core.resource.data.data.GunData;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import org.jetbrains.annotations.Nullable;

/**
 * F03/F04 枪械调试指令：/cgcmoverrider gun info|switchammo ...
 */
@NeedHumanReview
@PureAiGenerated
public final class GunCommand {

    private GunCommand() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static LiteralArgumentBuilder<CommandSourceStack> get() {
        return Commands.literal("gun")
                .then(Commands.literal("info").executes(GunCommand::info))
                .then(Commands.literal("switchammo")
                        .then(Commands.argument("ammoLocation", CommandArgument._location())
                                .executes(GunCommand::switchAmmo)))
                .then(Commands.literal("underbarrel")
                        .then(Commands.literal("on").executes(context -> setUnderBarrel(context, true)))
                        .then(Commands.literal("off").executes(context -> setUnderBarrel(context, false)))
                        .then(Commands.literal("toggle").executes(GunCommand::toggleUnderBarrel)))
                .then(Commands.literal("flashlight")
                        .then(Commands.literal("on").executes(context -> setFlashlight(context, true)))
                        .then(Commands.literal("off").executes(context -> setFlashlight(context, false)))
                        .then(Commands.literal("toggle").executes(GunCommand::toggleFlashlight)))
                .then(Commands.literal("paint")
                        .then(Commands.literal("info").executes(GunCommand::paintInfo))
                        .then(Commands.literal("clear").executes(GunCommand::clearPaint)))
                .then(Commands.literal("scope")
                        .then(Commands.literal("nightvision")
                                .then(Commands.literal("on").executes(context -> setScopeOverride(context, ScopeOverride.NIGHT_VISION, true)))
                                .then(Commands.literal("off").executes(context -> setScopeOverride(context, ScopeOverride.NIGHT_VISION, false)))
                                .then(Commands.literal("clear").executes(context -> setScopeOverride(context, ScopeOverride.NIGHT_VISION, null))))
                        .then(Commands.literal("thermal")
                                .then(Commands.literal("on").executes(context -> setScopeOverride(context, ScopeOverride.THERMAL_IMAGING, true)))
                                .then(Commands.literal("off").executes(context -> setScopeOverride(context, ScopeOverride.THERMAL_IMAGING, false)))
                                .then(Commands.literal("clear").executes(context -> setScopeOverride(context, ScopeOverride.THERMAL_IMAGING, null))))
                        .then(Commands.literal("monochrome")
                                .then(Commands.literal("on").executes(context -> setScopeOverride(context, ScopeOverride.MONOCHROME, true)))
                                .then(Commands.literal("off").executes(context -> setScopeOverride(context, ScopeOverride.MONOCHROME, false)))
                                .then(Commands.literal("clear").executes(context -> setScopeOverride(context, ScopeOverride.MONOCHROME, null)))));
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int info(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        ItemStack mainHand = player.getMainHandItem();
        @Nullable IGun iGun = IGunGetter.fromItemStack(mainHand);
        if (iGun == null) {
            OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.gun.no_gun");
            return 0;
        }
        GunData gunData = GunExtraAmmoResolver.getGunData(mainHand);
        var currentAmmoLocation = GunExtraAmmoResolver.getCurrentAmmoLocation(gunData, mainHand);
        List<ResourceLocation> availableAmmo = GunExtraAmmoResolver.getSelectableAmmoLocations(mainHand);
        boolean usingUnderBarrel = GunUnderBarrelResolver.isUsingUnderBarrel(mainHand);
        String gunId = iGun.getGunLocation(mainHand).toString();
        boolean flashlight = GunExtrasNbt.getFlashlight(mainHand);
        boolean flashlightAttachment = FlashlightResolver.getFlashlight(mainHand) != null;
        boolean scopeAdvanced = ScopeExtrasResolver.isAdvancedRendering(mainHand);
        boolean nightVision = ScopeExtrasResolver.shouldUseNightVision(mainHand);
        boolean thermalImaging = ScopeExtrasResolver.shouldUseThermalImaging(mainHand);
        boolean monochrome = ScopeExtrasResolver.isMonochrome(mainHand);
        String paintInfo = describePaint(mainHand);
        String info = String.format("gun=%s uuid=%s usingUnderBarrel=%s ammo=%s mag=%d/%d barrel=%d available=%s flashlight=%s flashlightAttachment=%s scopeAdvanced=%s nightVision=%s thermalImaging=%s monochrome=%s paint=%s",
                gunId,
                GunExtrasNbt.getGunUuid(mainHand),
                usingUnderBarrel,
                currentAmmoLocation == null ? "null" : currentAmmoLocation,
                iGun.getMagAmmoCount(mainHand),
                iGun.getMagAmmoLimit(mainHand),
                iGun.getBarrelAmmoCount(mainHand),
                availableAmmo,
                flashlight,
                flashlightAttachment,
                scopeAdvanced,
                nightVision,
                thermalImaging,
                monochrome,
                paintInfo);
        CgcmOverrider.LOGGER.info("[cgcmoverrider-debug] gun info player={} {}", player.getGameProfile().getName(), info);
        context.getSource().sendSuccess(() -> Component.translatable("message.cgcmoverrider.prefix")
                .append(Component.translatable("message.cgcmoverrider.gun.info", info)), false);
        return Command.SINGLE_SUCCESS;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int switchAmmo(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        var ammoLocation = CommandArgument.getLocation(context, "ammoLocation");
        boolean switched = GunAmmoSwitchService.switchAmmo(player, ammoLocation);
        if (switched) {
            OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.gun.switch_ammo.success", ammoLocation.toString());
            return Command.SINGLE_SUCCESS;
        }
        OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.gun.switch_ammo.rejected", ammoLocation.toString());
        return 0;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int setUnderBarrel(CommandContext<CommandSourceStack> context, boolean using) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        boolean switched = GunUnderBarrelService.setUsingUnderBarrel(player, using);
        if (switched) {
            OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.gun.underbarrel.success", using);
            return Command.SINGLE_SUCCESS;
        }
        OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.gun.underbarrel.rejected");
        return 0;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int paintInfo(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        ItemStack mainHand = player.getMainHandItem();
        @Nullable IGun iGun = IGunGetter.fromItemStack(mainHand);
        if (iGun == null) {
            OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.gun.no_gun");
            return 0;
        }
        String info = describePaint(mainHand);
        CgcmOverrider.LOGGER.info("[cgcmoverrider-debug] gun paint info player={} gun={} {}",
                player.getGameProfile().getName(), iGun.getGunLocation(mainHand), info);
        OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.gun.paint.info", info);
        return Command.SINGLE_SUCCESS;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int clearPaint(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        ItemStack mainHand = player.getMainHandItem();
        @Nullable IGun iGun = IGunGetter.fromItemStack(mainHand);
        if (iGun == null) {
            OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.gun.no_gun");
            return 0;
        }
        AttachmentCategory module = IndexMetadata.getModuleCategory();
        if (module == null || iGun.getAttachment(mainHand, module).isEmpty()) {
            OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.gun.paint.no_module");
            return 0;
        }
        var tag = iGun.getAttachmentCustomDataTag(mainHand, module);
        if (tag == null) {
            OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.gun.paint.no_module");
            return 0;
        }
        PaintState.DEFAULT.write(tag);
        iGun.setAttachmentCustomDataTag(mainHand, module, tag);
        player.inventoryMenu.broadcastChanges();
        CgcmOverrider.LOGGER.info("[cgcmoverrider-debug] gun paint cleared player={} gun={} uuid={}",
                player.getGameProfile().getName(), iGun.getGunLocation(mainHand), GunExtrasNbt.getGunUuid(mainHand));
        OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.gun.paint.cleared");
        return Command.SINGLE_SUCCESS;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static String describePaint(ItemStack gunItem) {
        @Nullable IGun iGun = IGunGetter.fromItemStack(gunItem);
        AttachmentCategory module = IndexMetadata.getModuleCategory();
        if (iGun == null || module == null) {
            return "unavailable";
        }
        var tag = iGun.getAttachmentCustomDataTag(gunItem, module);
        PaintState state = PaintState.read(tag);
        return "default=" + state.isDefault()
                + " module=" + iGun.getAttachmentLocation(gunItem, module)
                + " q=" + java.util.Arrays.toString(state.values());
    }

    @NeedHumanReview
    @PureAiGenerated
    private enum ScopeOverride {
        NIGHT_VISION,
        THERMAL_IMAGING,
        MONOCHROME
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int setScopeOverride(CommandContext<CommandSourceStack> context,
                                        ScopeOverride kind,
                                        @Nullable Boolean value) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        ItemStack mainHand = player.getMainHandItem();
        @Nullable IGun iGun = IGunGetter.fromItemStack(mainHand);
        if (iGun == null) {
            OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.gun.no_gun");
            return 0;
        }
        switch (kind) {
            case NIGHT_VISION -> GunExtrasNbt.setOverrideNightVision(mainHand, value);
            case THERMAL_IMAGING -> GunExtrasNbt.setOverrideThermalImaging(mainHand, value);
            case MONOCHROME -> GunExtrasNbt.setOverrideMonochrome(mainHand, value);
        }
        player.inventoryMenu.broadcastChanges();
        String valueText = value == null ? "clear" : Boolean.toString(value);
        String kindText = kind.name().toLowerCase(java.util.Locale.ROOT);
        OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.gun.scope.success", kindText, valueText);
        CgcmOverrider.LOGGER.info("[cgcmoverrider-debug] gun scope override player={} gun={} key={} value={}",
                player.getGameProfile().getName(), iGun.getGunLocation(mainHand), kindText, valueText);
        return Command.SINGLE_SUCCESS;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int setFlashlight(CommandContext<CommandSourceStack> context, boolean enabled) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        boolean switched = FlashlightService.setFlashlight(player, enabled);
        if (switched) {
            OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.gun.flashlight.success", enabled);
            return Command.SINGLE_SUCCESS;
        }
        OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.gun.flashlight.rejected");
        return 0;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int toggleFlashlight(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        boolean target = !GunExtrasNbt.getFlashlight(player.getMainHandItem());
        boolean switched = FlashlightService.toggleFlashlight(player);
        if (switched) {
            OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.gun.flashlight.success", target);
            return Command.SINGLE_SUCCESS;
        }
        OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.gun.flashlight.rejected");
        return 0;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int toggleUnderBarrel(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        boolean target = !GunUnderBarrelResolver.isUsingUnderBarrel(player.getMainHandItem());
        boolean switched = GunUnderBarrelService.switchUnderBarrel(player);
        if (switched) {
            OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.gun.underbarrel.success", target);
            return Command.SINGLE_SUCCESS;
        }
        OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.gun.underbarrel.rejected");
        return 0;
    }
}
