package dev.xcolorful.cgcmixin.overrider.core.command.sub;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.command.OverriderCommands;
import dev.xcolorful.cgcmixin.overrider.core.util.OverriderVersion;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

@NeedHumanReview
@PureAiGenerated
public final class VersionCommand {

    private VersionCommand() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static LiteralArgumentBuilder<CommandSourceStack> get() {
        return Commands.literal("version")
                .executes(context -> {
                    OverriderCommands.reply(context.getSource(), "message.cgcmoverrider.version", OverriderVersion.getDisplayVersion());
                    return Command.SINGLE_SUCCESS;
                });
    }
}
