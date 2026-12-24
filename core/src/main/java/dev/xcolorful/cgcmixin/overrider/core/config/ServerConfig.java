package dev.xcolorful.cgcmixin.overrider.core.config;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.config.IModConfigSpec;
import dev.xcolorful.customgun.core.api.config.IModConfigSpecBuilder;

import java.util.Collections;
import java.util.List;

/**
 * 服务端配置定义，复用 CGC 的配置构建器接口，由平台层在模组构造阶段注册。
 * <p>
 * 部分配置项对应尚未实现的功能（F08/F09/F11/F15/F20 等），当前仅提供配置读取入口，
 * 具体消费随对应功能接入。
 */
@NeedHumanReview
@PureAiGenerated
public final class ServerConfig {

    public static IModConfigSpec<Boolean> SHOULD_DESTROY_BLOCK;
    public static IModConfigSpec<List<String>> BLOCK_RESISTANCE_TABLE;
    public static IModConfigSpec<Integer> JAMMING_CHECK_DELAY;
    public static IModConfigSpec<List<String>> JAMMING_ENTITIES;
    public static IModConfigSpec<Integer> RADAR_CHECK_DELAY;
    public static IModConfigSpec<Integer> RAY_TRACE_DISTANCE;
    public static IModConfigSpec<Boolean> DEFAULT_LASER_STATE;
    public static IModConfigSpec<Boolean> DEFAULT_FLASHLIGHT_STATE;
    public static IModConfigSpec<Boolean> DEFAULT_BLOCK_AIM_WHILE_RELOADING;
    public static IModConfigSpec<Boolean> RETURN_AMMO_ALL_TYPE_CREATIVE_AMMO_BOX;
    public static IModConfigSpec<Boolean> ENABLE_PAINT_SYSTEM;
    public static IModConfigSpec<Boolean> ENABLE_SURFACE_SYSTEM;

    private ServerConfig() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void init(IModConfigSpecBuilder builder) {
        builder.startBuild("Bullet Settings");

        builder.addComment("Bullets can destroy blocks if a block resistance table is configured");
        SHOULD_DESTROY_BLOCK = builder.addConfig("shouldDestroyBlock", true);

        builder.addComment("Global block resistance table for bullet (bullet: block_table)");
        BLOCK_RESISTANCE_TABLE = builder.addConfig("blockResistanceTable", Collections.emptyList());

        builder.finishBuild();

        builder.startBuild("Missile Settings");

        builder.addComment("Checks missile jamming every X ticks");
        JAMMING_CHECK_DELAY = builder.addConfig("jammingCheckDelay", 20, 0, Integer.MAX_VALUE);

        builder.addComment("Missile jamming entities table");
        JAMMING_ENTITIES = builder.addConfig("jammingEntities", Collections.emptyList());

        builder.addComment("Checks missile active radar target every X ticks");
        RADAR_CHECK_DELAY = builder.addConfig("radarCheckDelay", 5, 0, Integer.MAX_VALUE);

        builder.finishBuild();

        builder.startBuild("Other Settings");

        builder.addComment("Default max raytrace distance");
        RAY_TRACE_DISTANCE = builder.addConfig("rayTraceDistance", 128);

        builder.addComment("Enable laser by default");
        DEFAULT_LASER_STATE = builder.addConfig("defaultLaserState", false);

        builder.addComment("Enable flashlight by default when the gun has no explicit Flashlight NBT value");
        DEFAULT_FLASHLIGHT_STATE = builder.addConfig("defaultFlashlightState", false);

        builder.addComment("Block aim while reloading by default");
        DEFAULT_BLOCK_AIM_WHILE_RELOADING = builder.addConfig("defaultBlockAimWhileReloading", false);

        builder.addComment("Whether to return the original ammo when switching ammo types while the ammo source is the All Type Creative Ammo Box");
        RETURN_AMMO_ALL_TYPE_CREATIVE_AMMO_BOX = builder.addConfig("returnAmmoAllTypeCreativeAmmoBox", false);

        builder.addComment("Allow clients to apply MODULE paint updates (server-side validation toggle for F20 paint system)");
        ENABLE_PAINT_SYSTEM = builder.addConfig("enablePaintSystem", true);

        builder.addComment("Allow surface camera overrides and surface feed sync (server-side validation toggle for F21 surface system)");
        ENABLE_SURFACE_SYSTEM = builder.addConfig("enableSurfaceSystem", true);

        builder.finishBuild();
    }

    /**
     * 读取 shouldDestroyBlock，配置尚未加载时回退到默认值 true。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static boolean getShouldDestroyBlock() {
        if (SHOULD_DESTROY_BLOCK == null) {
            return true;
        }
        try {
            return SHOULD_DESTROY_BLOCK.get();
        } catch (IllegalStateException notLoaded) {
            return true;
        }
    }

    /**
     * 读取 blockResistanceTable，配置尚未加载时回退到空列表。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static List<String> getBlockResistanceTable() {
        if (BLOCK_RESISTANCE_TABLE == null) {
            return Collections.emptyList();
        }
        try {
            List<String> value = BLOCK_RESISTANCE_TABLE.get();
            return value == null ? Collections.emptyList() : value;
        } catch (IllegalStateException notLoaded) {
            return Collections.emptyList();
        }
    }


    /**
     * 读取 jammingCheckDelay，配置尚未加载时回退到默认值 20。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static int getJammingCheckDelay() {
        if (JAMMING_CHECK_DELAY == null) {
            return 20;
        }
        try {
            return JAMMING_CHECK_DELAY.get();
        } catch (IllegalStateException notLoaded) {
            return 20;
        }
    }

    /**
     * 读取 jammingEntities，配置尚未加载时回退到空列表。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static List<String> getJammingEntities() {
        if (JAMMING_ENTITIES == null) {
            return Collections.emptyList();
        }
        try {
            List<String> value = JAMMING_ENTITIES.get();
            return value == null ? Collections.emptyList() : value;
        } catch (IllegalStateException notLoaded) {
            return Collections.emptyList();
        }
    }

    /**
     * 读取 radarCheckDelay，配置尚未加载时回退到默认值 5。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static int getRadarCheckDelay() {
        if (RADAR_CHECK_DELAY == null) {
            return 5;
        }
        try {
            return RADAR_CHECK_DELAY.get();
        } catch (IllegalStateException notLoaded) {
            return 5;
        }
    }

    /**
     * 读取 rayTraceDistance，配置尚未加载时回退到默认值 128。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static double getRayTraceDistance() {
        if (RAY_TRACE_DISTANCE == null) {
            return 128.0;
        }
        try {
            return RAY_TRACE_DISTANCE.get();
        } catch (IllegalStateException notLoaded) {
            return 128.0;
        }
    }

    /**
     * 读取 defaultFlashlightState，配置尚未加载时回退到默认值 false。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static boolean getDefaultFlashlightState() {
        if (DEFAULT_FLASHLIGHT_STATE == null) {
            return false;
        }
        try {
            return DEFAULT_FLASHLIGHT_STATE.get();
        } catch (IllegalStateException notLoaded) {
            return false;
        }
    }

    /**
     * 读取 defaultBlockAimWhileReloading，配置尚未加载时回退到默认值 false。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static boolean getDefaultBlockAimWhileReloading() {
        if (DEFAULT_BLOCK_AIM_WHILE_RELOADING == null) {
            return false;
        }
        try {
            return DEFAULT_BLOCK_AIM_WHILE_RELOADING.get();
        } catch (IllegalStateException notLoaded) {
            return false;
        }
    }

    /**
     * 读取 returnAmmoAllTypeCreativeAmmoBox，配置尚未加载时回退到默认值 false。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static boolean getReturnAmmoAllTypeCreativeAmmoBox() {
        if (RETURN_AMMO_ALL_TYPE_CREATIVE_AMMO_BOX == null) {
            return false;
        }
        try {
            return RETURN_AMMO_ALL_TYPE_CREATIVE_AMMO_BOX.get();
        } catch (IllegalStateException notLoaded) {
            return false;
        }
    }

    /**
     * 读取 enablePaintSystem，配置尚未加载时回退到默认值 true。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static boolean getEnablePaintSystem() {
        if (ENABLE_PAINT_SYSTEM == null) {
            return true;
        }
        try {
            return ENABLE_PAINT_SYSTEM.get();
        } catch (IllegalStateException notLoaded) {
            return true;
        }
    }

    /**
     * 读取 enableSurfaceSystem，配置尚未加载时回退到默认值 true。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static boolean getEnableSurfaceSystem() {
        if (ENABLE_SURFACE_SYSTEM == null) {
            return true;
        }
        try {
            return ENABLE_SURFACE_SYSTEM.get();
        } catch (IllegalStateException notLoaded) {
            return true;
        }
    }
}
