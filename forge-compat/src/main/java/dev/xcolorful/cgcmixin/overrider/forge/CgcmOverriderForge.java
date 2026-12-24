package dev.xcolorful.cgcmixin.overrider.forge;

import dev.xcolorful.cgcmixin.overrider.CgcmOverrider;
import dev.xcolorful.cgcmixin.overrider.core.compat.ModInfoProvider;
import dev.xcolorful.cgcmixin.overrider.core.compat.bukkit.BukkitHelper;
import dev.xcolorful.cgcmixin.overrider.core.display.CustomDisplayEntities;
import dev.xcolorful.cgcmixin.overrider.core.feature.OverriderCreativeTabs;
import dev.xcolorful.cgcmixin.overrider.core.network.NetworkHandler;
import dev.xcolorful.cgcmixin.overrider.forge.compat.ForgeCompatBootstrap;
import dev.xcolorful.cgcmixin.overrider.forge.compat.ForgeModInfoProvider;
import dev.xcolorful.cgcmixin.overrider.forge.compat.bukkit.ForgeBukkitPlatform;
import dev.xcolorful.cgcmixin.overrider.forgeclient.CgcmOverriderForgeClient;
import dev.xcolorful.customgun.core.api.common.McSide;
import dev.xcolorful.customgun.core.api.network.INetworkAdapter;
import dev.xcolorful.customgun.forge.CustomGunForge;
import dev.xcolorful.customgun.forge.network.ForgeNetworkAdapter;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(CgcmOverrider.MOD_ID)
public class CgcmOverriderForge {

    public static INetworkAdapter networkAdapter;

    public CgcmOverriderForge() {
        CgcmOverriderForge.networkAdapter = new ForgeNetworkAdapter(
                CustomGunForge.mcRegistry, CgcmOverrider.MOD_ID, NetworkHandler.protocol_version);
        Dist dist = CustomGunForge.getDist();
        McSide mcSide = dist.isClient() ? McSide.CLIENT : McSide.DEDICATED_SERVER;

        CgcmOverrider.init(mcSide, CgcmOverriderForge.networkAdapter);
        ForgeOverriderConfig.register(mcSide);
        CustomDisplayEntities.registerAll(FMLJavaModLoadingContext.get().getModEventBus());
        ModInfoProvider.setProvider(new ForgeModInfoProvider());
        OverriderCreativeTabs.registerAll(FMLJavaModLoadingContext.get().getModEventBus());
        BukkitHelper.init(new ForgeBukkitPlatform());
        ForgeCompatBootstrap.init();

        if (mcSide == McSide.CLIENT) {
            _CgcmOverriderForgeClient.init();
        }
    }

    private static class _CgcmOverriderForgeClient {
        public static void init() {
            CgcmOverriderForgeClient.init();
        }
    }
}
