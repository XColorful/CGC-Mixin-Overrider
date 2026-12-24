package dev.xcolorful.cgcmixin.overrider.client.init;

import dev.xcolorful.cgcmixin.overrider.client.init.registry.ClientInputCategory;
import dev.xcolorful.cgcmixin.overrider.client.input.gun.SwitchAmmoKey;
import dev.xcolorful.cgcmixin.overrider.client.input.gun.SwitchUnderBarrelKey;
import dev.xcolorful.cgcmixin.overrider.client.input.gun.ToggleFlashlightKey;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.client.KeyMapping;
import org.jetbrains.annotations.ApiStatus;

import java.util.function.Consumer;

@NeedHumanReview
@PureAiGenerated
public class ClientKeyMappingRegistry {

    private static final ClientKeyMappingRegistry INSTANCE = new ClientKeyMappingRegistry();

    public static ClientKeyMappingRegistry get() {
        return INSTANCE;
    }

    private ClientKeyMappingRegistry() {
    }

    public void registerKeyMappings(Consumer<KeyMapping> register) {
        register.accept(SwitchAmmoKey.get().getKeyMapping().get());
        register.accept(SwitchUnderBarrelKey.get().getKeyMapping().get());
        register.accept(ToggleFlashlightKey.get().getKeyMapping().get());
    }

    @ApiStatus.AvailableSince("1.21.10")
    public void registerInputCategories(Consumer<String> register) { // Consumer<KeyMapping.Category> register
        register.accept(ClientInputCategory.PLAYER);
    }
}
