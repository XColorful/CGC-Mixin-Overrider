package dev.xcolorful.cgcmixin.overrider.client.init;

import com.mojang.brigadier.CommandDispatcher;
import dev.xcolorful.cgcmixin.overrider.client.command.SurfaceCommand;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.commands.CommandSourceStack;

@NeedHumanReview
@PureAiGenerated
public final class ClientCommandRegistry {

    private static final ClientCommandRegistry INSTANCE = new ClientCommandRegistry();

    public static ClientCommandRegistry get() {
        return INSTANCE;
    }

    private ClientCommandRegistry() {
    }

    public void registerClientCommands(CommandDispatcher<CommandSourceStack> dispatcher) {
        SurfaceCommand.register(dispatcher);
    }
}
