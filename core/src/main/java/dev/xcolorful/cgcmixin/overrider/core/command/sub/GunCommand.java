package dev.xcolorful.cgcmixin.overrider.core.command.sub;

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
import dev.xcolorful.cgcmixin.overrider.core.flashlight.FlashlightService;
import dev.xcolorful.cgcmixin.overrider.core.underbarrel.GunUnderBarrelResolver;
import dev.xcolorful.cgcmixin.overrider.core.underbarrel.GunUnderBarrelService;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.gun.IGunGetter;
import dev.xcolorful.customgun.core.resource.data.data.GunData;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.List;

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
                        .then(Commands.argument("ammoId", ResourceLocationArgument.id())
                                .executes(GunCommand::switchAmmo)))
                .then(Commands.literal("underbarrel")
                        .then(Commands.literal("on").executes(context -> setUnderBarrel(context, true)))
                        .then(Commands.literal("off").executes(context -> setUnderBarrel(context, false)))
                        .then(Commands.literal("toggle").executes(GunCommand::toggleUnderBarrel)))
                .then(Commands.literal("flashlight")
                        .then(Commands.literal("on").executes(context -> setFlashlight(context, true)))
                        .then(Commands.literal("off").executes(context -> setFlashlight(context, false)))
                        .then(Commands.literal("toggle").executes(GunCommand::toggleFlashlight)));
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int info(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        ItemStack mainHand = player.getMainHandItem();
        IGun iGun = IGunGetter.fromItemStack(mainHand);
        if (iGun == null) {
            OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.gun.no_gun");
            return 0;
        }
        GunData gunData = GunExtraAmmoResolver.getGunData(mainHand);
        ResourceLocation currentAmmoId = GunExtraAmmoResolver.getCurrentAmmoId(gunData, mainHand);
        List<ResourceLocation> availableAmmo = GunExtraAmmoResolver.getSelectableAmmoIds(mainHand);
        boolean usingUnderBarrel = GunUnderBarrelResolver.isUsingUnderBarrel(mainHand);
        String gunId = iGun.getGunLocation(mainHand).toString();
        boolean flashlight = GunExtrasNbt.getFlashlight(mainHand);
        boolean flashlightAttachment = FlashlightResolver.getFlashlight(mainHand) != null;
        String info = String.format("gun=%s usingUnderBarrel=%s ammo=%s mag=%d/%d barrel=%d available=%s flashlight=%s flashlightAttachment=%s",
                gunId,
                usingUnderBarrel,
                currentAmmoId == null ? "null" : currentAmmoId,
                iGun.getMagAmmoCount(mainHand),
                iGun.getMagAmmoLimit(mainHand),
                iGun.getBarrelAmmoCount(mainHand),
                availableAmmo,
                flashlight,
                flashlightAttachment);
        CgcmOverrider.LOGGER.info("[cgcmoverrider-debug] gun info player={} {}", player.getGameProfile().getName(), info);
        context.getSource().sendSuccess(() -> Component.translatable("message.cgcmoverrider.prefix")
                .append(Component.translatable("message.cgcmoverrider.gun.info", info)), false);
        return Command.SINGLE_SUCCESS;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int switchAmmo(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        ResourceLocation ammoId = ResourceLocationArgument.getId(context, "ammoId");
        boolean switched = GunAmmoSwitchService.switchAmmo(player, ammoId);
        if (switched) {
            OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.gun.switch_ammo.success", ammoId.toString());
            return Command.SINGLE_SUCCESS;
        }
        OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.gun.switch_ammo.rejected", ammoId.toString());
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
