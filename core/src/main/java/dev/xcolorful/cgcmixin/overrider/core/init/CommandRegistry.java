package dev.xcolorful.cgcmixin.overrider.core.init;

import com.mojang.brigadier.CommandDispatcher;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.command.OverriderCommands;
import net.minecraft.commands.CommandSourceStack;

@NeedHumanReview
@PureAiGenerated
public final class CommandRegistry {

    private static final CommandRegistry INSTANCE = new CommandRegistry();

    public static CommandRegistry get() {
        return INSTANCE;
    }

    private CommandRegistry() {
    }

    public void registerServerCommands(CommandDispatcher<CommandSourceStack> dispatcher) {
        OverriderCommands.register(dispatcher);
    }
}
