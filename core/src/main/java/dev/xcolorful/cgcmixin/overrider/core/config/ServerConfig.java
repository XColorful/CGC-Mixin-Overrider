package dev.xcolorful.cgcmixin.overrider.core.config;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.config.ModConfigTag;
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
        builder.startBuild(ModConfigTag.bulletSettings_path);

        builder.addComment(ModConfigTag.shouldDestroyBlock_comment);
        SHOULD_DESTROY_BLOCK = builder.addConfig(ModConfigTag.shouldDestroyBlock_path, true);

        builder.addComment(ModConfigTag.blockResistanceTable_comment);
        BLOCK_RESISTANCE_TABLE = builder.addConfig(ModConfigTag.blockResistanceTable_path, Collections.emptyList());

        builder.finishBuild();

        builder.startBuild(ModConfigTag.missileSettings_path);

        builder.addComment(ModConfigTag.jammingCheckDelay_comment);
        JAMMING_CHECK_DELAY = builder.addConfig(ModConfigTag.jammingCheckDelay_path, 20, 0, Integer.MAX_VALUE);

        builder.addComment(ModConfigTag.jammingEntities_comment);
        JAMMING_ENTITIES = builder.addConfig(ModConfigTag.jammingEntities_path, Collections.emptyList());

        builder.addComment(ModConfigTag.radarCheckDelay_comment);
        RADAR_CHECK_DELAY = builder.addConfig(ModConfigTag.radarCheckDelay_path, 5, 0, Integer.MAX_VALUE);

        builder.finishBuild();

        builder.startBuild(ModConfigTag.otherSettings_path);

        builder.addComment(ModConfigTag.rayTraceDistance_comment);
        RAY_TRACE_DISTANCE = builder.addConfig(ModConfigTag.rayTraceDistance_path, 128);

        builder.addComment(ModConfigTag.defaultLaserState_comment);
        DEFAULT_LASER_STATE = builder.addConfig(ModConfigTag.defaultLaserState_path, false);

        builder.addComment(ModConfigTag.defaultFlashlightState_comment);
        DEFAULT_FLASHLIGHT_STATE = builder.addConfig(ModConfigTag.defaultFlashlightState_path, false);

        builder.addComment(ModConfigTag.defaultBlockAimWhileReloading_comment);
        DEFAULT_BLOCK_AIM_WHILE_RELOADING = builder.addConfig(ModConfigTag.defaultBlockAimWhileReloading_path, false);

        builder.addComment(ModConfigTag.returnAmmoAllTypeCreativeAmmoBox_comment);
        RETURN_AMMO_ALL_TYPE_CREATIVE_AMMO_BOX = builder.addConfig(ModConfigTag.returnAmmoAllTypeCreativeAmmoBox_path, false);

        builder.addComment(ModConfigTag.enablePaintSystem_comment);
        ENABLE_PAINT_SYSTEM = builder.addConfig(ModConfigTag.enablePaintSystem_path, true);

        builder.addComment(ModConfigTag.enableSurfaceSystem_comment);
        ENABLE_SURFACE_SYSTEM = builder.addConfig(ModConfigTag.enableSurfaceSystem_path, true);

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
