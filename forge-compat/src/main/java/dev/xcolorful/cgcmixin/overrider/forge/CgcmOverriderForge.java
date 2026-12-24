package dev.xcolorful.cgcmixin.overrider.forge;

import dev.xcolorful.cgcmixin.overrider.CgcmOverrider;
import dev.xcolorful.cgcmixin.overrider.core.compat.ModInfoProvider;
import dev.xcolorful.cgcmixin.overrider.core.compat.bukkit.BukkitHelper;
import dev.xcolorful.cgcmixin.overrider.core.display.CustomDisplayEntities;
import dev.xcolorful.cgcmixin.overrider.core.feature.OverriderCreativeTabs;
import dev.xcolorful.cgcmixin.overrider.forge.compat.bukkit.ForgeBukkitPlatform;
import dev.xcolorful.cgcmixin.overrider.forgeclient.CgcmOverriderForgeClient;
import dev.xcolorful.customgun.core.api.common.McSide;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLLoader;

@Mod(CgcmOverrider.MOD_ID)
public class CgcmOverriderForge {

    public CgcmOverriderForge() {
        Dist dist = FMLLoader.getDist();
        McSide mcSide = dist.isClient() ? McSide.CLIENT : McSide.DEDICATED_SERVER;

        CgcmOverrider.init();
        ForgeOverriderConfig.register(mcSide);
        CustomDisplayEntities.registerAll(FMLJavaModLoadingContext.get().getModEventBus());
        ModInfoProvider.setProvider(new ForgeModInfoProvider());
        OverriderCreativeTabs.registerAll(FMLJavaModLoadingContext.get().getModEventBus());
        BukkitHelper.init(new ForgeBukkitPlatform());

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
