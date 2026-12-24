package dev.xcolorful.cgcmixin.overrider.forge.compat;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.compat.bukkit.BukkitForge;
import dev.xcolorful.cgcmixin.overrider.core.compat.mythicmobs.MythicMobsForge;
import dev.xcolorful.cgcmixin.overrider.core.compat.placeholderapi.PlaceholderAPIForge;
import dev.xcolorful.cgcmixin.overrider.forge.compat.bukkit.ForgeBukkitBridge;
import dev.xcolorful.cgcmixin.overrider.forge.compat.mythicmobs.ForgeMythicMobsBackend;
import dev.xcolorful.cgcmixin.overrider.forge.compat.placeholderapi.ForgePlaceholderAPIBackend;

@NeedHumanReview
@PureAiGenerated
public final class ForgeCompatBootstrap {

    private ForgeCompatBootstrap() {
    }

    public static void init() {
        BukkitForge.setBridge(new ForgeBukkitBridge());
        MythicMobsForge.setBackend(new ForgeMythicMobsBackend());
        PlaceholderAPIForge.setBackend(new ForgePlaceholderAPIBackend());
    }
}
