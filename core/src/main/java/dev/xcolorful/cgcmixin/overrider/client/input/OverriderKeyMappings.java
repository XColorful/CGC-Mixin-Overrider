package dev.xcolorful.cgcmixin.overrider.client.input;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.CustomGunClient;
import dev.xcolorful.customgun.client.api.input.IKeyConflictContext;
import dev.xcolorful.customgun.client.api.input.IKeyMapping;
import dev.xcolorful.customgun.client.api.input.IKeyModifier;
import dev.xcolorful.customgun.client.util.ClientInputUtils;
import net.minecraft.client.KeyMapping;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

/**
 * Overrider 客户端按键定义（F03 切弹 K，F04 下挂切换 I），通过 CGC 的
 * {@link IKeyMapping.Creator} 创建并注册到原版/Forge 按键系统。
 */
@NeedHumanReview
@PureAiGenerated
public final class OverriderKeyMappings {

    public static final String CATEGORY_KEY = "key.cgcmoverrider";
    public static final String SWITCH_AMMO_KEY = "key.cgcmoverrider.switch_ammo";
    public static final String SWITCH_UNDER_BARREL_KEY = "key.cgcmoverrider.switch_under_barrel";
    public static final String TOGGLE_FLASHLIGHT_KEY = "key.cgcmoverrider.toggle_flashlight";

    private static @Nullable IKeyMapping switchAmmo;
    private static @Nullable IKeyMapping switchUnderBarrel;
    private static @Nullable IKeyMapping toggleFlashlight;
    private static boolean initialized;

    private OverriderKeyMappings() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void ensureInitialized() {
        if (initialized) {
            return;
        }
        IKeyMapping.Creator creator = CustomGunClient.getKeyMappingCreator();
        if (creator == null) {
            return;
        }
        switchAmmo = creator.create(SWITCH_AMMO_KEY,
                IKeyConflictContext.Type.IN_GAME,
                IKeyModifier.Type.NONE,
                ClientInputUtils.KeyType.keyboard(),
                ClientInputUtils.KeyCode._KEY_K(),
                CATEGORY_KEY);
        switchUnderBarrel = creator.create(SWITCH_UNDER_BARREL_KEY,
                IKeyConflictContext.Type.IN_GAME,
                IKeyModifier.Type.NONE,
                ClientInputUtils.KeyType.keyboard(),
                ClientInputUtils.KeyCode._KEY_I(),
                CATEGORY_KEY);
        toggleFlashlight = creator.create(TOGGLE_FLASHLIGHT_KEY,
                IKeyConflictContext.Type.IN_GAME,
                IKeyModifier.Type.NONE,
                ClientInputUtils.KeyType.keyboard(),
                ClientInputUtils.KeyCode._KEY_L(),
                CATEGORY_KEY);
        initialized = true;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable IKeyMapping getSwitchAmmo() {
        ensureInitialized();
        return switchAmmo;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable IKeyMapping getSwitchUnderBarrel() {
        ensureInitialized();
        return switchUnderBarrel;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable IKeyMapping getToggleFlashlight() {
        ensureInitialized();
        return toggleFlashlight;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void registerForge(Consumer<KeyMapping> register) {
        ensureInitialized();
        if (switchAmmo != null) {
            register.accept(switchAmmo.get());
        }
        if (switchUnderBarrel != null) {
            register.accept(switchUnderBarrel.get());
        }
        if (toggleFlashlight != null) {
            register.accept(toggleFlashlight.get());
        }
    }
}
