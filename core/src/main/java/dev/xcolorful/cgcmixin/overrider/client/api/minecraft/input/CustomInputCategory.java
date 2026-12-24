package dev.xcolorful.cgcmixin.overrider.client.api.minecraft.input;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.api.minecraft.input.CustomInputCategoryTag;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.client.api.minecraft.input.ICustomInputCategory;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

@NeedHumanReview
@PureAiGenerated
public enum CustomInputCategory implements ICustomInputCategory {

    PLAYER(CustomInputCategoryTag.PLAYER);

    public final String tagName;
    public final String categoryName;
    public final String registryName;
    public final ResourceLocation registryLocation;
    public final Component categoryLang;

    CustomInputCategory(String name) {
        this(CustomInputCategoryTag.PREFIX, name);
    }

    CustomInputCategory(String prefix, String name) {
        this.tagName = name;
        this.categoryName = name;
        this.registryLocation = CustomGun.getMcRegistry().createResourceLocation(
                String.format("%s:%s", dev.xcolorful.cgcmixin.overrider.CgcmOverrider.MOD_ID, prefix + name));
        this.registryName = registryLocation.toString();
        this.categoryLang = Component.translatable(this.registryLocation.getPath());
    }

    @Override
    public String getTagName() {
        return this.tagName;
    }

    @Override
    public String getCategoryName() {
        return this.categoryName;
    }

    @Override
    public String getRegistryName() {
        return this.registryName;
    }

    @Override
    public ResourceLocation getRegistryLocation() {
        return this.registryLocation;
    }

    @Override
    public Component getCategoryLang() {
        return this.categoryLang;
    }

    private static final Map<String, ICustomInputCategory> CATEGORIES = new HashMap<>();

    @ApiStatus.Internal
    public static void registerInputCategory(ICustomInputCategory category) {
        CATEGORIES.put(category.getTagName(), category);
        CATEGORIES.put(category.getCategoryName(), category);
        CATEGORIES.put(category.getRegistryName(), category);
    }

    static {
        for (CustomInputCategory category : values()) {
            registerInputCategory(category);
        }
    }

    public static @Nullable ICustomInputCategory fromString(String name) {
        return name != null ? CATEGORIES.get(name) : null;
    }

    @Override
    public String toString() {
        return this.categoryName;
    }
}
