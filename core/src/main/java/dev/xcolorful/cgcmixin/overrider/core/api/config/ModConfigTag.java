package dev.xcolorful.cgcmixin.overrider.core.api.config;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;

@NeedHumanReview
@PureAiGenerated
public class ModConfigTag {

    // ServerConfig - Bullet Settings
    public static final String bulletSettings_path = "Bullet Settings";

    public static final String shouldDestroyBlock_path = "shouldDestroyBlock";
    public static final String shouldDestroyBlock_comment = "Bullets can destroy blocks if a block resistance table is configured";

    public static final String blockResistanceTable_path = "blockResistanceTable";
    public static final String blockResistanceTable_comment = "Global block resistance table for bullet (bullet: block_table)";

    // ServerConfig - Missile Settings
    public static final String missileSettings_path = "Missile Settings";

    public static final String jammingCheckDelay_path = "jammingCheckDelay";
    public static final String jammingCheckDelay_comment = "Checks missile jamming every X ticks";

    public static final String jammingEntities_path = "jammingEntities";
    public static final String jammingEntities_comment = "Missile jamming entities table";

    public static final String radarCheckDelay_path = "radarCheckDelay";
    public static final String radarCheckDelay_comment = "Checks missile active radar target every X ticks";

    // ServerConfig - Other Settings
    public static final String otherSettings_path = "Other Settings";

    public static final String rayTraceDistance_path = "rayTraceDistance";
    public static final String rayTraceDistance_comment = "Default max raytrace distance";

    public static final String defaultLaserState_path = "defaultLaserState";
    public static final String defaultLaserState_comment = "Enable laser by default";

    public static final String defaultFlashlightState_path = "defaultFlashlightState";
    public static final String defaultFlashlightState_comment = "Enable flashlight by default when the gun has no explicit Flashlight NBT value";

    public static final String defaultBlockAimWhileReloading_path = "defaultBlockAimWhileReloading";
    public static final String defaultBlockAimWhileReloading_comment = "Block aim while reloading by default";

    public static final String returnAmmoAllTypeCreativeAmmoBox_path = "returnAmmoAllTypeCreativeAmmoBox";
    public static final String returnAmmoAllTypeCreativeAmmoBox_comment = "Whether to return the original ammo when switching ammo types while the ammo source is the All Type Creative Ammo Box";

    public static final String enablePaintSystem_path = "enablePaintSystem";
    public static final String enablePaintSystem_comment = "Allow clients to apply MODULE paint updates (server-side validation toggle for F20 paint system)";

    public static final String enableSurfaceSystem_path = "enableSurfaceSystem";
    public static final String enableSurfaceSystem_comment = "Allow surface camera overrides and surface feed sync (server-side validation toggle for F21 surface system)";

    private ModConfigTag() {
    }
}
