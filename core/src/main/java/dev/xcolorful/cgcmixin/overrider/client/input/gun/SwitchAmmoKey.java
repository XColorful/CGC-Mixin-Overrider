package dev.xcolorful.cgcmixin.overrider.client.input.gun;

import dev.xcolorful.cgcmixin.overrider.CgcmOverrider;
import dev.xcolorful.cgcmixin.overrider.client.api.minecraft.input.CustomInputKey;
import dev.xcolorful.cgcmixin.overrider.client.init.registry.ClientInputCategory;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.api.event.IInputKeyEvent;
import dev.xcolorful.customgun.client.api.event.IMouseButtonEvent;
import dev.xcolorful.customgun.client.api.input.IInputKeyManager;
import dev.xcolorful.customgun.client.api.input.IKeyConflictContext;
import dev.xcolorful.customgun.client.api.input.IKeyMapping;
import dev.xcolorful.customgun.client.api.input.IKeyModifier;
import dev.xcolorful.customgun.client.api.input.InputAction;
import dev.xcolorful.customgun.client.input.InputKey;
import dev.xcolorful.customgun.client.util.ClientInputUtils;
import dev.xcolorful.cgcmixin.overrider.client.gui.SelectAmmoScreen;
import dev.xcolorful.cgcmixin.overrider.client.input.ClientGunSwitchState;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtraAmmoResolver;
import dev.xcolorful.cgcmixin.overrider.core.network.message.gun.C2SMessageSwitchUnderBarrel;
import dev.xcolorful.cgcmixin.overrider.core.network.message.gun.C2SMessageToggleFlashlight;
import dev.xcolorful.cgcmixin.overrider.core.underbarrel.GunUnderBarrelResolver;
import dev.xcolorful.cgcmixin.overrider.core.util.SendUtils;
import dev.xcolorful.customgun.core.api.item.gun.IGunGetter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.List;

@NeedHumanReview
@PureAiGenerated
public final class SwitchAmmoKey extends InputKey {

    @NeedHumanReview
    @PureAiGenerated
    private static final class Holder {
        private static final SwitchAmmoKey INSTANCE = new SwitchAmmoKey();
    }

    public static SwitchAmmoKey get() {
        return Holder.INSTANCE;
    }

    private SwitchAmmoKey() {
        super(CustomInputKey.SWITCH_AMMO);
    }

    @Override
    protected IKeyMapping createKeyMapping(IKeyMapping.Creator creator) {
        return creator.create(this.key.getCategoryLang().getString(),
                IKeyConflictContext.Type.IN_GAME,
                IKeyModifier.Type.NONE,
                ClientInputUtils.KeyType.keyboard(),
                ClientInputUtils.KeyCode._KEY_K(),
                ClientInputCategory.PLAYER);
    }

    public static final String _MANAGER_NAME = String.format("%s:%s", CgcmOverrider.MOD_ID, SwitchAmmoKey.class.getSimpleName());

    @Override
    public String getManagerName() {
        return _MANAGER_NAME;
    }

    @Override
    public boolean registerEventHandler() {
        return true;
    }

    @Override
    public boolean unregisterEventHandler() {
        return true;
    }

    @Override
    public void onKeyInput(IInputKeyManager inputKeyManager, IInputKeyEvent event) {
        InputAction action;
        try {
            action = InputAction.of(event.getAction());
        } catch (IllegalArgumentException ignored) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (action == InputAction.RELEASE) {
            if (mc.screen instanceof SelectAmmoScreen selectAmmoScreen) {
                selectAmmoScreen.confirmSelection();
            }
            return;
        }
        if (action != InputAction.PRESS || !ClientInputUtils.isGameplayFocused()) {
            return;
        }
        LocalPlayer player = mc.player;
        if (player == null || player.isSpectator()) {
            return;
        }
        ItemStack gunItem = player.getMainHandItem();
        List<ResourceLocation> selectableAmmo = GunExtraAmmoResolver.getSelectableAmmoLocations(gunItem);
        if (selectableAmmo.size() > 1 && !ClientGunSwitchState.isLocked()) {
            mc.setScreen(new SelectAmmoScreen(selectableAmmo));
        }
    }

    @Override
    public void onMouseInput(IInputKeyManager inputKeyManager, IMouseButtonEvent event) {
    }
}
