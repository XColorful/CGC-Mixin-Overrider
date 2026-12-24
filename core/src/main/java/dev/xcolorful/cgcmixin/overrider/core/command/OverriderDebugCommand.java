package dev.xcolorful.cgcmixin.overrider.core.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import dev.xcolorful.cgcmixin.overrider.CgcmOverrider;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.compat.bukkit.BukkitHelper;
import dev.xcolorful.cgcmixin.overrider.core.compat.mythicmobs.MythicMobsForge;
import dev.xcolorful.cgcmixin.overrider.core.compat.mythicmobs.MythicMobsHelper;
import dev.xcolorful.cgcmixin.overrider.core.compat.placeholderapi.PlaceholderAPIForge;
import dev.xcolorful.cgcmixin.overrider.core.compat.placeholderapi.PlaceholderAPIHelper;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

/**
 * 服务端调试指令：输出 Bukkit / MythicMobs / PlaceholderAPI 可选集成探测状态。
 */
@NeedHumanReview
@PureAiGenerated
public final class OverriderDebugCommand {

    private OverriderDebugCommand() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("cgcmoverrider")
                .then(Commands.literal("debug")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.literal("status")
                                .executes(OverriderDebugCommand::status))));
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int status(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        String message = "cgcmoverrider status"
                + " compat{bukkit=" + BukkitHelper.hasBukkit()
                + ", mythicMobs=" + MythicMobsHelper.hasMythicMobs()
                + ", mythicMobsUsable=" + MythicMobsForge.isUsable()
                + ", placeholderAPI=" + PlaceholderAPIHelper.hasPlaceholderAPI()
                + ", placeholderAPIUsable=" + PlaceholderAPIForge.isUsable() + "}";
        CgcmOverrider.LOGGER.info("[cgcmoverrider-debug] {}", message);
        source.sendSuccess(() -> Component.literal(message), false);
        return 1;
    }
}
